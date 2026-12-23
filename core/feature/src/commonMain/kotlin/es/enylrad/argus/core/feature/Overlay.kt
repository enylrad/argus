package es.enylrad.argus.core.feature

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import es.enylrad.argus.core.vision.Face
import es.enylrad.argus.core.vision.Landmark
import org.jetbrains.compose.resources.StringResource
import kotlin.jvm.JvmInline

/** Something drawn over the live image while there is a face, that can be turned on and off. */
class Overlay<in Reading : Any>(
    val id: OverlayId,
    val name: StringResource,
    val isOnAtFirst: Boolean,
    val draw: OverlayScope.(face: Face, reading: Reading) -> Unit,
)

/** The name of an overlay in the code, such as `contour`. */
@JvmInline
value class OverlayId(val name: String)

/** Draws over the live image, with its size and its mirror already counted. */
interface OverlayScope : DrawScope {
    /** Where the left of the person is on the screen: −1 is to the left, as in a mirror, and 1 to the right. */
    val left: Float

    fun placeOf(landmark: Landmark): Offset

    /**
     * Writes a number at one side of a point, with a letter and an edge that can be read over a camera. The [side] is
     * told as in [left].
     */
    fun write(number: Float, unit: MeasureUnit, beside: Offset, side: Float)
}
