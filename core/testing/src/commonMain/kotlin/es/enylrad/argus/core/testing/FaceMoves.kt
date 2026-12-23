package es.enylrad.argus.core.testing

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign

// In centimeters, unless a name says something else. They are those of `docs/design/drawn-face.js`.

/** The eyes of the average face are a little closed. */
private const val WIDE_OPEN = 1.43f

/** Closed lids hang between the corners of the eye: a quarter of this, in the middle. */
private const val CLOSED_EYE_SAG = 0.5f

private const val IRIS_RADIUS = 0.585f
private const val IRIS_ABOVE_CORNERS = 0.04f
private const val IRIS_IN_FRONT_OF_LID = 0.05f
private const val GAZE_REACH = 0.4f
private const val BROW_REACH = 0.5f

/** The lips of the average face are a little apart. At rest they almost meet: this share of the gap is left. */
private const val GAP_AT_REST = 0.12f

/** The jaw turns around an axis at the ears. It starts at one height, and from the lower one on it moves whole. */
private const val JAW_DEGREES = 15f
private const val JAW_AXIS_Y = 1f
private const val JAW_AXIS_Z = -1f
private const val JAW_STARTS_Y = -3.6f
private const val JAW_IS_WHOLE_Y = -5.6f

/** The lower lip goes with the jaw, but from the first distance to its middle it starts to lag, up to this share. */
private const val LIP_STARTS_TO_LAG = 1.2f
private const val LIP_LAGS_MOST = 2.5f
private const val LIP_LAG = 0.35f

/** Where a smile takes the corners of the mouth, and in how many square centimeters its pull fades. */
private const val SMILE_ASIDE = 0.45f
private const val SMILE_UP = 0.55f
private const val SMILE_FADING = 1.6f

private const val HALF = 0.5f

/** The 478 landmarks of the drawn face as a pose moves them, with the head straight. */
internal fun pointsOf(pose: DrawnPose): List<Place> {
    val points = AverageFace.points.toMutableList()
    points.moveLids(FaceParts.leftEye, pose.left)
    points.moveLids(FaceParts.rightEye, pose.right)
    points.closeLips(pose.mouth)
    points.dropJaw(pose.mouth)
    FaceParts.cornersOfMouth.forEach { points.pullTo(points[it], pose.smile) }
    FaceParts.brows.flatten().forEach { points[it] = points[it].run { copy(y = y + BROW_REACH * pose.brows) } }
    return points + irisOf(FaceParts.rightEye, pose.gaze) + irisOf(FaceParts.leftEye, pose.gaze)
}

private fun MutableList<Place>.moveLids(eye: FaceParts.Eye, openness: Float) {
    val (outer, inner) = this[eye.outer] to this[eye.inner]
    for (index in eye.upper + eye.lower) {
        val lid = this[index]
        val along = (lid.x - outer.x) / (inner.x - outer.x)
        val level = between(outer.y, inner.y, along)
        val closed = level - CLOSED_EYE_SAG * along * (1 - along)
        val open = level + (lid.y - level) * WIDE_OPEN
        this[index] = lid.copy(y = between(closed, open, openness))
    }
}

/** The center of an iris and the four points of its edge. */
private fun irisOf(eye: FaceParts.Eye, gaze: Float): List<Place> {
    val (outer, inner) = AverageFace.points[eye.outer] to AverageFace.points[eye.inner]
    val middleOfLid = AverageFace.points[eye.upper[eye.upper.size / 2]]
    val x = between(outer.x, inner.x, HALF) + GAZE_REACH * gaze
    val y = between(outer.y, inner.y, HALF) + IRIS_ABOVE_CORNERS
    val center = Place(x, y, middleOfLid.z + IRIS_IN_FRONT_OF_LID)
    return listOf(
        center,
        center.copy(x = x + IRIS_RADIUS),
        center.copy(y = y + IRIS_RADIUS),
        center.copy(x = x - IRIS_RADIUS),
        center.copy(y = y - IRIS_RADIUS),
    )
}

private fun MutableList<Place>.closeLips(mouth: Float) {
    val apart = (GAP_AT_REST + 2 * mouth).coerceAtMost(1f)
    for ((upper, lower) in FaceParts.upperLipInside.zip(FaceParts.lowerLipInside)) {
        val middle = between(this[upper].y, this[lower].y, HALF)
        for (lip in listOf(upper, lower)) this[lip] = this[lip].run { copy(y = between(middle, y, apart)) }
    }
}

private fun MutableList<Place>.dropJaw(mouth: Float) {
    for ((index, point) in withIndex()) {
        val lag = LIP_LAG * ramp(LIP_STARTS_TO_LAG, LIP_LAGS_MOST, abs(point.x))
        val share = when (index) {
            in FaceParts.upperLip, in FaceParts.upperLipInside -> 0f
            in FaceParts.lowerLip, in FaceParts.lowerLipInside -> 1 - lag
            else -> ramp(JAW_STARTS_Y, JAW_IS_WHOLE_Y, point.y)
        }
        val (y, z) = turned(point.y - JAW_AXIS_Y, point.z - JAW_AXIS_Z, -JAW_DEGREES * mouth * share)
        this[index] = point.copy(y = JAW_AXIS_Y + y, z = JAW_AXIS_Z + z)
    }
}

/** A [corner] of the mouth takes with it what is around. */
private fun MutableList<Place>.pullTo(corner: Place, smile: Float) {
    for ((index, point) in withIndex()) {
        val (x, y, z) = Place(point.x - corner.x, point.y - corner.y, point.z - corner.z)
        val pull = smile * exp(-(x * x + y * y + z * z) / SMILE_FADING)
        this[index] = point.copy(x = point.x + sign(corner.x) * SMILE_ASIDE * pull, y = point.y + SMILE_UP * pull)
    }
}

/** From 0 to 1 while a [value] goes [from] a number [to] another, starting and ending slowly. */
private fun ramp(from: Float, to: Float, value: Float): Float {
    val share = ((value - from) / (to - from)).coerceIn(0f, 1f)
    return share * share * (1 + 2 * (1 - share))
}
