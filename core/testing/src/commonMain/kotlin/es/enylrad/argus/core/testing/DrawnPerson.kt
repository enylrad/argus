package es.enylrad.argus.core.testing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** The drawn face in a [pose], in its room: the whole image, and as in a mirror, as a phone shows its front camera. */
@Composable
fun DrawnPerson(pose: DrawnPose, modifier: Modifier = Modifier) {
    val face = remember(pose) { DrawnFace(pose) }
    Canvas(modifier.aspectRatio(IMAGE_WIDTH.toFloat() / IMAGE_HEIGHT).clipToBounds()) {
        scale(scaleX = -1f, scaleY = 1f) {
            scale(size.width / IMAGE_WIDTH, pivot = Offset.Zero) { drawPerson(face) }
        }
    }
}

/** The pose of the approved sketch of the live screen. */
@PreviewLightDark
@Composable
private fun DrawnPersonPreview() {
    val pose = DrawnPose(turn = 12f, tilt = -3f, lean = 1f, distance = 42f)
    DrawnPerson(pose, Modifier.width(360.dp))
}

@PreviewLightDark
@Composable
private fun DrawnPersonEyesClosedPreview() {
    DrawnPerson(DrawnPose(left = 0f, right = 0f), Modifier.width(360.dp))
}

@PreviewLightDark
@Composable
private fun DrawnPersonTurnedPreview() {
    val pose = DrawnPose(turn = -35f, tilt = 10f, lean = 15f, mouth = 1f, brows = 1f, gaze = -1f)
    DrawnPerson(pose, Modifier.width(360.dp))
}
