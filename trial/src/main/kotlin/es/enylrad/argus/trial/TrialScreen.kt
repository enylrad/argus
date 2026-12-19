package es.enylrad.argus.trial

import android.graphics.SurfaceTexture
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker

private const val UPRIGHT_SENSOR = 3f / 4f
private val LineWidth = 1.5.dp
private val Gap = 8.dp
private val LineColor = Color.Green
private val BigText = TextStyle(color = Color.White, fontSize = 22.sp)
private val DistanceText = TextStyle(color = LineColor, fontSize = 40.sp)
private val ButtonText = TextStyle(color = Color.White, fontSize = 18.sp)
private val ButtonColor = Color.DarkGray

private val Lines = listOf(
    FaceLandmarker.FACE_LANDMARKS_CONNECTORS,
    FaceLandmarker.FACE_LANDMARKS_LEFT_IRIS,
    FaceLandmarker.FACE_LANDMARKS_RIGHT_IRIS,
).flatten()

/** The blocks a person starts. The others need somebody at the computer. */
private val Buttons = mapOf(
    Block.Speed to R.string.speed,
    Block.Eyes to R.string.eyes,
    Block.Heat to R.string.heat,
    Block.Look to R.string.stop,
)

@Composable
fun TrialScreen(watch: Watch, blocks: Blocks) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = blocks::onTap)
            .safeDrawingPadding()
            .padding(Gap),
        verticalArrangement = Arrangement.spacedBy(Gap),
    ) {
        LiveFace(watch, onScreen = { blocks.screen = it })
        if (blocks.showsDistance) Distance(watch)
        BasicText(blocks.status, style = BigText)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Gap), verticalArrangement = Arrangement.spacedBy(Gap)) {
            Buttons.forEach { (block, name) ->
                BasicText(
                    text = stringResource(name),
                    style = ButtonText,
                    modifier = Modifier
                        .clickable { blocks.start(Request(block)) }
                        .background(ButtonColor)
                        .padding(Gap * 2),
                )
            }
        }
    }
}

@Composable
private fun Distance(watch: Watch) {
    val centimeters by remember(watch) { derivedStateOf { watch.centimeters } }
    BasicText(
        text = centimeters?.let { stringResource(R.string.distance, it) } ?: stringResource(R.string.not_seen),
        style = DistanceText,
    )
}

@Composable
private fun LiveFace(watch: Watch, onScreen: (SurfaceTexture) -> Unit) {
    val context = LocalContext.current
    val texture = remember { TextureView(context) }
    var drawn by remember { mutableStateOf<Seen?>(null) }
    LaunchedEffect(watch) {
        var previous = 0L
        while (true) {
            withFrameNanos { time ->
                // By now the last drawing is finished: the image it took from the camera and the lines of that moment.
                val lines = drawn?.taken ?: 0
                val image = if (drawn?.image != null) lines else texture.surfaceTexture?.timestamp ?: 0
                if (previous != 0L) watch.onFrame(previous, image, lines)
                previous = time
                drawn = watch.seen
            }
        }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(UPRIGHT_SENSOR)) {
        AndroidView(
            factory = { texture.apply { surfaceTextureListener = ScreenListener(onScreen) } },
            modifier = Modifier.fillMaxSize(),
        )
        Canvas(Modifier.fillMaxSize()) {
            // The front camera is seen as in a mirror.
            scale(scaleX = -1f, scaleY = 1f) { drawn?.let { draw(it) } }
        }
    }
}

private fun DrawScope.draw(seen: Seen) {
    seen.image?.let {
        drawImage(it.asImageBitmap(), dstSize = IntSize(size.width.toInt(), size.height.toInt()))
    }
    val landmarks = seen.face?.landmarks ?: return
    val ends = Lines.flatMap { listOf(it.start(), it.end()) }
        .map { Offset(landmarks[it].x() * size.width, landmarks[it].y() * size.height) }
    drawPoints(ends, PointMode.Lines, LineColor, LineWidth.toPx())
}

private class ScreenListener(private val onScreen: (SurfaceTexture) -> Unit) : TextureView.SurfaceTextureListener {
    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) = onScreen(surface)

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) = Unit

    /** The camera may still be writing in it, so it is kept: the app has only one. */
    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture) = false

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
}
