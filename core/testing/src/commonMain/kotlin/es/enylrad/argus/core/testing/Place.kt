package es.enylrad.argus.core.testing

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal const val RADIANS_PER_DEGREE = (PI / 180).toFloat()

/** Where something is, in centimeters from the middle of the head: [x] to its left, [y] up and [z] to its front. */
internal data class Place(val x: Float, val y: Float, val z: Float) {
    /** Where it is when the head leans, then tilts and then turns, which is the order `core/vision` supposes. */
    fun turnedBy(pose: DrawnPose): Place {
        val (leanedX, leanedY) = turned(x, y, pose.lean)
        val (tiltedY, tiltedZ) = turned(leanedY, z, pose.tilt)
        val (turnedX, turnedZ) = turned(leanedX, tiltedZ, pose.turn)
        return Place(turnedX, tiltedY, turnedZ)
    }

    operator fun minus(other: Place) = Place(x - other.x, y - other.y, z - other.z)

    infix fun dot(other: Place): Float = x * other.x + y * other.y + z * other.z

    /** What points away from the face of a triangle whose sides are these two. */
    infix fun cross(other: Place) =
        Place(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x)
}

/** Two coordinates after turning from the [second] one to the [first]. */
internal fun turned(first: Float, second: Float, degrees: Float): Pair<Float, Float> {
    val angle = degrees * RADIANS_PER_DEGREE
    return first * cos(angle) + second * sin(angle) to second * cos(angle) - first * sin(angle)
}

/** What is between two numbers: the first one when the [share] is 0, and the other when it is 1. */
internal fun between(from: Float, to: Float, share: Float): Float = from + (to - from) * share
