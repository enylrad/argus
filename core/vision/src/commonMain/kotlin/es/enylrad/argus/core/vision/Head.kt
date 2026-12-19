package es.enylrad.argus.core.vision

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.tan

/**
 * Where each number is in a pose, which goes column by column: where the left, the top and the front of the head point,
 * and where its middle is. Each place is x to the right of the image, y up and z towards the lens.
 */
private const val LEFT_Y = 1
private const val TOP_Y = 5
private const val TOP_Z = 6
private const val FRONT_X = 8
private const val FRONT_Y = 9
private const val FRONT_Z = 10
private const val MIDDLE_Z = 14

/** How far the eyes of the average face of MediaPipe are from the middle of its head, in centimeters. */
private const val EYES_ABOVE = 2.62f
private const val EYES_IN_FRONT = 3.47f

/** What MediaPipe supposes that every lens sees, from the top of the image to its bottom. */
private const val SUPPOSED_VIEW_DEGREES = 63f

private const val DEGREES_PER_RADIAN = (180 / PI).toFloat()

/**
 * Where a head points, in degrees, and how far its eyes are from the lens, in centimeters.
 *
 * The [turn] is positive to the left of the person, the [tilt] with the chin up and the [lean] to their left shoulder.
 */
class Head(val turn: Float, val tilt: Float, val lean: Float, val distance: Float)

/** The head in a [pose] of MediaPipe. [faceOf] says what each thing is. */
internal fun headOf(pose: FloatArray, imageHeight: Int, focalLength: Float): Head {
    // The front is 1 long unless the pose has a scale, which must not change the tilt.
    val lengthOfFront = hypot(hypot(pose[FRONT_X], pose[FRONT_Y]), pose[FRONT_Z])
    val lensCorrection = focalLength / supposedFocalLength(imageHeight)
    return Head(
        turn = atan2(pose[FRONT_X], pose[FRONT_Z]) * DEGREES_PER_RADIAN,
        tilt = asin(pose[FRONT_Y] / lengthOfFront) * DEGREES_PER_RADIAN,
        lean = atan2(-pose[LEFT_Y], pose[TOP_Y]) * DEGREES_PER_RADIAN,
        distance = -pose[MIDDLE_Z] * lensCorrection - (EYES_ABOVE * pose[TOP_Z] + EYES_IN_FRONT * pose[FRONT_Z]),
    )
}

private fun supposedFocalLength(imageHeight: Int): Float =
    imageHeight / 2f / tan(SUPPOSED_VIEW_DEGREES / 2 / DEGREES_PER_RADIAN)
