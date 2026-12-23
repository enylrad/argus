package es.enylrad.argus.core.testing

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import es.enylrad.argus.core.vision.brightnessOf
import es.enylrad.argus.core.vision.clarityOf
import java.awt.Color
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration

/** Two browsers would not draw an edge the same either. A part of a color goes from 0 to 255. */
private const val SAME_COLOR = 8
private const val PIXELS_OF_EDGES = 150

@OptIn(ExperimentalTestApi::class)
class DrawnPersonTest {
    @Test
    fun atRestItLooksLikeTheSketch() = assertLooksLike("sketch-at-rest.png", DrawnPose())

    @Test
    fun withEverythingMovedItLooksLikeTheSketch() = assertLooksLike("sketch-moved.png", AllAtOnce)

    @Test
    fun whatIsSaidOfItsLightIsTrue() = runComposeUiTest {
        setContent { DrawnPerson(DrawnPose(), Modifier.size(480.dp, 640.dp)) }
        val drawn = onRoot().captureToImage().toAwtImage()
        val observation = DrawnFace(DrawnPose()).observedAt(Duration.ZERO)
        val clarity = clarityOf(observation.face, imageWidth = 480, imageHeight = 640) { x, y ->
            with(drawn.withoutMirror(x, y)) { brightnessOf(red, green, blue) }
        }

        assertEquals(clarity.light, observation.image.light, 0.005f)
        assertEquals(clarity.sharpness, observation.image.sharpness, 0.005f)
    }

    /** Each picture is what a browser draws with `drawPerson`, of `docs/design/drawn-face.js`, without a mirror. */
    private fun assertLooksLike(picture: String, pose: DrawnPose) = runComposeUiTest {
        val sketch = ImageIO.read(DrawnPersonTest::class.java.getResource("/$picture"))
        setContent { DrawnPerson(pose, Modifier.size(sketch.width.dp, sketch.height.dp)) }
        val drawn = onRoot().captureToImage().toAwtImage()
        val different = (0 until sketch.width * sketch.height).count { place ->
            val (x, y) = place % sketch.width to place / sketch.width
            val (one, other) = drawn.withoutMirror(x, y) to Color(sketch.getRGB(x, y))
            maxOf(abs(one.red - other.red), abs(one.green - other.green), abs(one.blue - other.blue)) > SAME_COLOR
        }

        assertTrue(different < PIXELS_OF_EDGES, "$different pixels are not those of $picture")
    }

    private fun BufferedImage.withoutMirror(x: Int, y: Int) = Color(getRGB(width - 1 - x, y))
}
