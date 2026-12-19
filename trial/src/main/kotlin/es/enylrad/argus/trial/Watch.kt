package es.enylrad.argus.trial

import android.content.Context
import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.hardware.camera2.CaptureResult
import android.hardware.camera2.TotalCaptureResult
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.mediapipe.framework.MediaPipeException
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.math.roundToInt

const val NANOS_PER_MILLI = 1_000_000L
private const val NANOS_PER_SECOND = 1_000_000_000L
private const val RGBA_BYTES = 4

/** The images kept at once: one being analyzed, one being sent and two that the screen may be drawing. */
private const val IMAGES_IN_MEMORY = 4

/** What was seen in one image. [image] is there only when it is what the screen shows. */
class Seen(val taken: Long, val face: Face?, val width: Int, val height: Int, val image: Bitmap?)

/** The camera, the analysis and their measures, with one [Setup] at a time. */
class Watch(private val context: Context, private val camera: FaceCamera) {
    private val analysisThread = Executors.newSingleThreadExecutor()
    private val analysis = analysisThread.asCoroutineDispatcher()

    private val lens = Lens(context)
    private var finder: FaceFinder? = null
    private var video: VideoSender? = null
    private val memory = arrayOfNulls<Bitmap>(IMAGES_IN_MEMORY)
    private var nextInMemory = 0
    private var lastTaken = 0L

    /** The last image analyzed, for the screen. */
    var seen: Seen? by mutableStateOf(null)
        private set

    /** How far the face is. The table keeps the one MediaPipe gives, without correcting it. */
    val centimeters: Int? get() = seen?.face?.let { (it.distanceInCentimeters * lens.correction).roundToInt() }

    var setup: Setup? by mutableStateOf(null)
        private set

    /** Where the measures go. Without it, the camera works and nothing is written. */
    @Volatile
    var records: Records? = null

    /** The number of the repetition, and what the person was told to do: they go beside each measure. */
    @Volatile
    var pass = 0

    @Volatile
    var cue = ""

    private val measuring: Array<Any?> get() = arrayOf(setup?.label, pass, cue)

    suspend fun start(newSetup: Setup, screen: SurfaceTexture?) {
        stop()
        setup = newSetup
        withContext(analysis) {
            lastTaken = 0
            if (newSetup.analyzes) finder = finderFor(newSetup)
            if (newSetup.sendsVideo) {
                video = VideoSender(
                    onSent = { records?.sent?.row(*measuring, *it.toTypedArray()) },
                    onFailure = { note("video: $it") },
                )
            }
        }
        camera.start(newSetup, screen.takeIf { newSetup.shows }, analysisThread, ::analyze, ::onCapture)
    }

    suspend fun stop() {
        camera.stop()
        withContext(analysis) {
            finder?.close()
            finder = null
            video?.close()
            video = null
            memory.fill(null)
        }
        seen = null
        setup = null
    }

    fun note(text: String) {
        records?.notes?.row(SystemClock.elapsedRealtimeNanos(), text.replace(',', ';').replace('\n', ' '))
    }

    fun onPhone(reading: Array<Any?>) {
        records?.phone?.row(*measuring, *reading)
    }

    fun onFrame(drawn: Long, image: Long, lines: Long) {
        records?.frames?.row(*measuring, drawn, image, lines)
    }

    /** Null where the processor does not work, as the GPU of the emulator: the block goes on with the rest. */
    private fun finderFor(setup: Setup): FaceFinder? = try {
        FaceFinder(context, setup)
    } catch (e: MediaPipeException) {
        note("${setup.label} does not work: $e")
        null
    }

    private fun onCapture(capture: TotalCaptureResult) {
        records?.captures?.row(
            *measuring,
            capture[CaptureResult.SENSOR_TIMESTAMP],
            capture[CaptureResult.SENSOR_EXPOSURE_TIME],
            capture[CaptureResult.SENSOR_SENSITIVITY],
        )
    }

    private fun analyze(proxy: ImageProxy) = proxy.use(::measure)

    private fun measure(proxy: ImageProxy) {
        val arrived = SystemClock.elapsedRealtimeNanos()
        val taken = proxy.imageInfo.timestamp
        val current = setup ?: return
        val finder = finder ?: return
        if (current.imagesPerSecond?.let { isTooSoon(taken, it) } == true) return
        lastTaken = taken
        val image = copy(proxy)
        val copied = SystemClock.elapsedRealtimeNanos()
        val face = finder.find(image, taken)
        val found = SystemClock.elapsedRealtimeNanos()
        seen = Seen(
            taken = taken,
            face = face,
            width = image.width,
            height = image.height,
            image = image.takeIf { current.drawing == Drawing.OverAnalyzedImage },
        )
        video?.offer(image, taken)
        records?.images?.row(
            *measuring, taken, arrived, copied, found, if (face == null) 0 else 1, face?.closedLeft, face?.closedRight,
            face?.ratioLeft, face?.ratioRight, face?.jawOpen, face?.yaw, face?.pitch, face?.roll,
            face?.distanceInCentimeters,
        )
    }

    /** The camera does not give them at exact intervals, so half of one is let pass. */
    private fun isTooSoon(taken: Long, imagesPerSecond: Int): Boolean {
        val interval = NANOS_PER_SECOND / imagesPerSecond
        return taken - lastTaken < interval * 3 / 4
    }

    private fun copy(proxy: ImageProxy): Bitmap {
        val pixels = proxy.planes.first()
        if (pixels.rowStride != proxy.width * RGBA_BYTES) return proxy.toBitmap()
        val slot = nextInMemory
        nextInMemory = (slot + 1) % IMAGES_IN_MEMORY
        val image = memory[slot]?.takeIf { it.width == proxy.width && it.height == proxy.height }
            ?: Bitmap.createBitmap(proxy.width, proxy.height, Bitmap.Config.ARGB_8888).also { memory[slot] = it }
        pixels.buffer.rewind()
        image.copyPixelsFromBuffer(pixels.buffer)
        return image
    }
}
