package es.enylrad.argus.core.testing

/**
 * How the drawn face is. Without anything else it is at rest, as in the sketch: straight, with its eyes open, its mouth
 * closed and the middle of its head at 42 cm.
 *
 * The [turn], the [tilt] and the [lean] are in degrees, and the [distance] goes from the lens to the eyes, in
 * centimeters: all four as `core/vision` measures them. The rest goes from 0 to 1, except the [gaze], which goes from
 * −1, fully to the right of the person, to 1.
 */
data class DrawnPose(
    val turn: Float = 0f,
    val tilt: Float = 0f,
    val lean: Float = 0f,
    val distance: Float = 38.53f,
    val left: Float = 1f,
    val right: Float = 1f,
    val mouth: Float = 0f,
    val smile: Float = 0f,
    val brows: Float = 0f,
    val gaze: Float = 0f,
)
