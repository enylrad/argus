package es.enylrad.argus.core.vision

import kotlin.math.abs
import kotlin.math.hypot

/** Past these the eyes cannot be measured. MediaPipe says 44° of a head that is turned 50. */
private const val MAX_TURN_DEGREES = 44f
private const val MAX_TILT_DEGREES = 40f

/** The height of an open eye whose width is 1. */
private const val OPEN_EYE_HEIGHT = 0.35f

/** What measures an eye: the lines between its lids give its height, and the one between its corners, its width. */
private class EyeLines(val lids: List<Line>, val corners: Line)

private val LeftEye = EyeLines(lids = listOf(Line(385, 380), Line(387, 373)), corners = Line(263, 362))
private val RightEye = EyeLines(lids = listOf(Line(160, 144), Line(158, 153)), corners = Line(33, 133))

/**
 * How open each eye is, from 0 (closed) to 1, and where they look, from −1 to 1. [gazeAside] is positive to the left of
 * the person, and [gazeUp], up. Neither is an angle.
 */
class Eyes(val left: Float, val right: Float, val gazeAside: Float, val gazeUp: Float)

/** The eyes of a face, or null when its head is turned or tilted too much to measure them. */
internal fun eyesOf(landmarks: Landmarks, gestures: Gestures, head: Head, lens: Lens): Eyes? {
    // 2 faults nobody could notice: whether a head at exactly 44° or 40° is still measured.
    if (abs(head.turn) > MAX_TURN_DEGREES || abs(head.tilt) > MAX_TILT_DEGREES) return null
    val toTheLeft = gestures[Gesture.EyeLookOutLeft] + gestures[Gesture.EyeLookInRight]
    val toTheRight = gestures[Gesture.EyeLookInLeft] + gestures[Gesture.EyeLookOutRight]
    val up = gestures[Gesture.EyeLookUpLeft] + gestures[Gesture.EyeLookUpRight]
    val down = gestures[Gesture.EyeLookDownLeft] + gestures[Gesture.EyeLookDownRight]
    return Eyes(
        left = landmarks.opennessOf(LeftEye, lens),
        right = landmarks.opennessOf(RightEye, lens),
        gazeAside = (toTheLeft - toTheRight) / 2,
        gazeUp = (up - down) / 2,
    )
}

/**
 * The width counts the depth, so an eye does not seem to open as the head turns. The height does not: one lid is always
 * further than the other, and closed ones would never meet.
 */
private fun Landmarks.opennessOf(eye: EyeLines, lens: Lens): Float {
    val height = eye.lids.map { lid -> lengthOf(lid, lens) }.average().toFloat()
    val depth = (this[eye.corners.to].z - this[eye.corners.from].z) * lens.imageWidth
    val width = hypot(lengthOf(eye.corners, lens), depth)
    return (height / width / OPEN_EYE_HEIGHT).coerceAtMost(1f)
}

/** How long a line is in the image, in pixels. */
private fun Landmarks.lengthOf(line: Line, lens: Lens): Float {
    val (from, to) = this[line.from] to this[line.to]
    return hypot((to.x - from.x) * lens.imageWidth, (to.y - from.y) * lens.imageHeight)
}
