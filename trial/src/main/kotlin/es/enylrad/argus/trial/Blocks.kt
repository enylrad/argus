package es.enylrad.argus.trial

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.os.PowerManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val WarmUp = 5.seconds
private val SpeedRun = 25.seconds
private val HeatRun = 15.minutes
private val ComparisonRun = 7.minutes
private val LongestRest = 5.minutes
private val GuideEvery = 3.seconds
private const val PASSES = 2
private const val SLOW_RHYTHM = 15
private const val HTTP = 80
private const val MILLIS_PER_SECOND = 1_000
private const val ROUND_TRIPS = 200
private const val SMALL_MESSAGE = 100
private const val MESSAGE_LIKE_AN_IMAGE = 40_000

enum class Block { Look, Speed, Eyes, Heat, ScreenOff, Link, Video }

/** What keeps the camera on while the screen is off. */
enum class Help { None, Service, ServiceAndAwake }

/** What a block is started with, from its button or from the computer. */
class Request(
    val block: Block,
    val processor: Processor = Processor.Cpu,
    val resolution: Resolution = Resolution.Low,
    /** Where a block that was interrupted goes on from. */
    val from: Int = 0,
    val help: Help = Help.None,
    /** An address of the local network, to see that Android does refuse something. */
    val neighbor: String? = null,
)

/** The measures of the trial, each one a script that the voice and the screen guide. */
class Blocks(
    private val context: Context,
    private val scope: CoroutineScope,
    private val watch: Watch,
    private val sensors: PhoneSensors,
    private val voice: Voice,
) {
    private var job: Job? = null
    private var running: Block? by mutableStateOf(null)
    private var tap: CompletableDeferred<Unit>? = null

    /** Where the camera is shown. It is there only while the app is on the screen. */
    var screen: SurfaceTexture? = null

    var status by mutableStateOf("")
        private set

    /** Only where it helps: writing it would add work to the blocks that measure the speed and the battery. */
    val showsDistance: Boolean get() = running == Block.Look || running == Block.Eyes

    fun start(request: Request) {
        val previous = job
        job = scope.launch {
            previous?.cancelAndJoin()
            running = request.block
            try {
                if (request.block == Block.Look) look(request) else record(request)
            } finally {
                withContext(NonCancellable) { watch.stop() }
                running = null
            }
        }
    }

    fun stop() {
        job?.cancel()
    }

    fun onTap() {
        tap?.complete(Unit)
    }

    /** Out of the screen the camera goes off, except in the block that measures exactly that. */
    fun onHidden() {
        watch.note("hidden")
        if (running != Block.ScreenOff) stop()
    }

    /** Coming back, the camera is on again, unless a block is still at work. */
    fun onShown() {
        watch.note("shown")
        if (job?.isActive != true) start(Request(Block.Look))
    }

    private suspend fun look(request: Request) {
        status = context.getString(R.string.ready)
        watch.start(Setup(request.processor, request.resolution), screen)
        awaitCancellation()
    }

    private suspend fun record(request: Request) = coroutineScope {
        val startedAt = System.currentTimeMillis() / MILLIS_PER_SECOND
        val records = Records(File(context.getExternalFilesDir(null), "${request.block.name}-$startedAt"))
        watch.records = records
        val phone = launch {
            while (true) {
                watch.onPhone(sensors.read())
                records.flush()
                delay(1.seconds)
            }
        }
        try {
            when (request.block) {
                Block.Look -> Unit
                Block.Speed -> speed()
                Block.Eyes -> eyes(request)
                Block.Heat -> heat(request)
                Block.ScreenOff -> screenOff(request)
                Block.Link -> link(request)
                Block.Video -> video(request)
            }
            watch.note("finished")
            say(R.string.finished)
        } finally {
            phone.cancel()
            watch.records = null
            withContext(NonCancellable) { watch.stop() }
            records.close()
        }
    }

    private suspend fun speed() {
        val setups = Resolution.entries.flatMap { resolution -> Processor.entries.map { Setup(it, resolution) } } +
            Processor.entries.map { Setup(it, gestures = false) } +
            Processor.entries.map { Setup(it, drawing = Drawing.OverAnalyzedImage) }
        say(R.string.speed_start)
        delay(WarmUp)
        compare(setups)
    }

    private suspend fun video(request: Request) {
        check(sensors.isOnCable) { "The image only leaves the phone through the cable" }
        compare(
            listOf(Resolution.Low, Resolution.Medium).flatMap { resolution ->
                listOf(false, true).map { Setup(request.processor, resolution, sendsVideo = it) }
            },
        )
    }

    /** The second time goes backwards, so a phone that gets warm does not always harm the same ones. */
    private suspend fun compare(setups: List<Setup>) {
        repeat(PASSES) { pass ->
            watch.pass = pass
            (if (pass % 2 == 0) setups else setups.reversed()).forEach { run(it, SpeedRun) }
        }
    }

    private suspend fun run(setup: Setup, time: Duration) {
        status = setup.label
        watch.cue = "warmUp"
        watch.start(setup, screen)
        delay(WarmUp)
        watch.cue = "run"
        delay(time)
    }

    private suspend fun eyes(request: Request) {
        while (voice.isSilent) {
            status = context.getString(R.string.silent)
            delay(1.seconds)
        }
        Situations.withIndex().drop(request.from).forEach { (index, situation) ->
            watch.pass = index
            watch.cue = "${situation.name}:wait"
            watch.start(Setup(request.processor, situation.resolution), screen)
            say(situation.preparation)
            situation.centimeters?.let { guideTo(it) } ?: CompletableDeferred<Unit>().also { tap = it }.await()
            situation.script.forEach { step ->
                watch.cue = "${situation.name}:${step.name}"
                if (step.opensEyes) voice.beepTwice()
                say(step.order)
                delay(step.time)
            }
        }
    }

    /** Ends when the person has been in the place for a moment, and not just passing by. */
    private suspend fun guideTo(centimeters: IntRange) {
        delay(GuideEvery)
        var arrived = false
        while (true) {
            val now = watch.centimeters
            when {
                now == null -> say(R.string.not_seen)
                now < centimeters.first -> say(R.string.further)
                now > centimeters.last -> say(R.string.closer)
                arrived -> return
                else -> say(R.string.there)
            }
            arrived = now != null && now in centimeters
            delay(GuideEvery)
        }
    }

    private suspend fun heat(request: Request) {
        val coldest = sensors.batteryTenths
        val whole = Setup(request.processor, request.resolution)
        say(R.string.heat_start)
        Processor.entries.reversed().forEach { processor ->
            run(whole.copy(processor = processor), HeatRun)
            rest(coldest)
        }
        run(whole.copy(analyzes = false), ComparisonRun)
        run(whole.copy(imagesPerSecond = SLOW_RHYTHM), ComparisonRun)
    }

    /** Waits for the battery to be as cold as at the beginning, but not for ever. */
    private suspend fun rest(coldest: Int) {
        watch.stop()
        status = context.getString(R.string.resting)
        watch.cue = "rest"
        var rested = Duration.ZERO
        while (rested < LongestRest && sensors.batteryTenths > coldest) {
            delay(1.seconds)
            rested += 1.seconds
        }
    }

    private suspend fun screenOff(request: Request) {
        val service = Intent(context, KeepWatchingService::class.java)
        val awake = context.getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "argus:trial")
        watch.cue = request.help.name
        try {
            if (request.help != Help.None) context.startForegroundService(service)
            if (request.help == Help.ServiceAndAwake) awake.acquire(1.hours.inWholeMilliseconds)
            status = "${request.block} ${request.help}"
            watch.start(Setup(request.processor, request.resolution, shows = false), screen = null)
            awaitCancellation()
        } finally {
            if (awake.isHeld) awake.release()
            context.stopService(service)
        }
    }

    private suspend fun link(request: Request) = withContext(Dispatchers.IO) {
        watch.note("declared permissions: ${declaredPermissions()}")
        val granted = context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK)
        watch.note("local network granted: ${granted == PackageManager.PERMISSION_GRANTED}")
        watch.note("computer through adb reverse: ${tryToReach("127.0.0.1", COMPUTER_PORT)}")
        request.neighbor?.let { watch.note("neighbor: ${tryToReach(it, HTTP)}") }
        listOf(SMALL_MESSAGE, MESSAGE_LIKE_AN_IMAGE).forEach { bytes ->
            val result = runCatching { roundTrips(ROUND_TRIPS, bytes).sorted() }.fold(
                onSuccess = { "median ${it[it.size / 2]} ms; slowest ${it.last()} ms" },
                onFailure = { it.toString() },
            )
            watch.note("$ROUND_TRIPS round trips of $bytes bytes: $result")
        }
    }

    private fun declaredPermissions(): String = context.packageManager
        .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        .requestedPermissions.orEmpty()
        .joinToString(" ") { it.substringAfterLast('.') }

    private fun say(text: Int) {
        status = context.getString(text)
        voice.say(status)
    }
}
