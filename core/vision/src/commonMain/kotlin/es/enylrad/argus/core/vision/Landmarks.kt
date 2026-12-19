package es.enylrad.argus.core.vision

private const val LANDMARKS_OF_A_FACE = 478
private const val NUMBERS_OF_A_LANDMARK = 3

/**
 * One point of a face. [x] goes to the right and [y] down, from 0 to 1 over the image, which is upright and is not
 * mirrored. [z] goes away from the lens, with the scale of [x].
 */
data class Landmark(val x: Float, val y: Float, val z: Float)

/** A line that joins two landmarks, by their places in [Landmarks]. */
data class Line(val from: Int, val to: Int)

/** The 478 landmarks of a face, in the order of MediaPipe. The [numbers] are x, y and z of one after another. */
class Landmarks(numbers: FloatArray) {
    init {
        require(numbers.size == LANDMARKS_OF_A_FACE * NUMBERS_OF_A_LANDMARK) {
            "${numbers.size} numbers are not x, y and z of $LANDMARKS_OF_A_FACE landmarks"
        }
    }

    internal val points = List(LANDMARKS_OF_A_FACE) { index ->
        val start = index * NUMBERS_OF_A_LANDMARK
        Landmark(x = numbers[start], y = numbers[start + 1], z = numbers[start + 2])
    }

    operator fun get(index: Int): Landmark = points[index]
}
