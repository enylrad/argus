package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** In degrees and in centimeters. */
private const val TOLERANCE = 0.001f

/** The one that MediaPipe supposes in an image 640 pixels high, 320 / tan(31.5°): it corrects nothing. */
private const val SUPPOSED_FOCAL_LENGTH = 522.1925f

/** The front lens of a Pixel 6a, in pixels of an image of 640×480. */
private const val PIXEL_6A_FOCAL_LENGTH = 435.5f

/**
 * What is expected is calculated by hand, and can be checked on paper:
 *
 * - Every angle has an exact sine and cosine: 0.6 and 0.8 for 36.870°, 0.8 and 0.6 for 53.130°, and 0.28 and 0.96 for
 *   16.260°.
 * - The middle of the head is at 50 cm, and the eyes are nearer: 2.62 times the last number of its top, plus 3.47 times
 *   the last one of its front.
 */
class HeadTest {
    @Test
    fun aHeadThatFacesTheLensIsStraight() = assertHead(poseOf(), distance = 46.530f)

    @Test
    fun theTurnIsPositiveToTheLeftOfThePerson() {
        val toTheirLeft = poseOf(left = floatArrayOf(0.8f, 0f, -0.6f), front = floatArrayOf(0.6f, 0f, 0.8f))
        val toTheirRight = poseOf(left = floatArrayOf(0.8f, 0f, 0.6f), front = floatArrayOf(-0.6f, 0f, 0.8f))

        assertHead(toTheirLeft, turn = 36.870f, distance = 47.224f)
        assertHead(toTheirRight, turn = -36.870f, distance = 47.224f)
    }

    @Test
    fun theTiltIsPositiveWithTheChinUp() {
        val chinUp = poseOf(top = floatArrayOf(0f, 0.8f, -0.6f), front = floatArrayOf(0f, 0.6f, 0.8f))
        val chinDown = poseOf(top = floatArrayOf(0f, 0.8f, 0.6f), front = floatArrayOf(0f, -0.6f, 0.8f))

        assertHead(chinUp, tilt = 36.870f, distance = 48.796f)
        assertHead(chinDown, tilt = -36.870f, distance = 45.652f)
    }

    @Test
    fun theLeanIsPositiveToTheLeftShoulder() {
        val toTheLeft = poseOf(left = floatArrayOf(0.8f, -0.6f, 0f), top = floatArrayOf(0.6f, 0.8f, 0f))
        val toTheRight = poseOf(left = floatArrayOf(0.8f, 0.6f, 0f), top = floatArrayOf(-0.6f, 0.8f, 0f))

        assertHead(toTheLeft, lean = 36.870f, distance = 46.530f)
        assertHead(toTheRight, lean = -36.870f, distance = 46.530f)
    }

    /** The head leans, then tilts and then turns, so its front points to 0.96 × 0.6, 0.28 and 0.96 × 0.8. */
    @Test
    fun turnTiltAndLeanAreToldApartWhenTheyHappenAtOnce() {
        val pose = poseOf(
            left = floatArrayOf(0.6144f, -0.768f, -0.1808f),
            top = floatArrayOf(0.5392f, 0.576f, -0.6144f),
            front = floatArrayOf(0.576f, 0.28f, 0.768f),
        )

        assertHead(pose, turn = 36.870f, tilt = 16.260f, lean = 53.130f, distance = 48.945f)
    }

    /** The pose of the last test, with a scale of 1.25. */
    @Test
    fun whereAHeadPointsDoesNotDependOnItsScale() {
        val pose = poseOf(
            left = floatArrayOf(0.768f, -0.96f, -0.226f),
            top = floatArrayOf(0.674f, 0.72f, -0.768f),
            front = floatArrayOf(0.72f, 0.35f, 0.96f),
        )

        assertHead(pose, turn = 36.870f, tilt = 16.260f, lean = 53.130f, distance = 48.681f)
    }

    /** What MediaPipe says has to be multiplied by 0.83398 with this lens held upright, and by 1.11198 on its side. */
    @Test
    fun theLensOfThePhoneCorrectsTheDistance() {
        val pose = poseOf(distance = 100f)
        val upright = headFrom(pose, imageHeight = 640, focalLength = PIXEL_6A_FOCAL_LENGTH)
        val onItsSide = headFrom(pose, imageHeight = 480, focalLength = PIXEL_6A_FOCAL_LENGTH)

        assertEquals(79.928f, upright.distance, TOLERANCE)
        assertEquals(107.728f, onItsSide.distance, TOLERANCE)
    }

    /**
     * The 16 numbers of MediaPipe: where the left, the top and the front of the head point, and where its middle is.
     * Each place is x to the right of the image, y up and z towards the lens. Being at one side changes nothing.
     */
    private fun poseOf(
        left: FloatArray = floatArrayOf(1f, 0f, 0f),
        top: FloatArray = floatArrayOf(0f, 1f, 0f),
        front: FloatArray = floatArrayOf(0f, 0f, 1f),
        distance: Float = 50f,
    ): FloatArray = left + 0f + top + 0f + front + 0f + floatArrayOf(7f, -4f, -distance, 1f)

    private fun headFrom(pose: FloatArray, imageHeight: Int, focalLength: Float): Head =
        assertNotNull(faceOf(FloatArray(478 * 3), pose, imageHeight, focalLength)).head

    private fun assertHead(pose: FloatArray, turn: Float = 0f, tilt: Float = 0f, lean: Float = 0f, distance: Float) {
        val head = headFrom(pose, imageHeight = 640, focalLength = SUPPOSED_FOCAL_LENGTH)
        assertEquals(turn, head.turn, TOLERANCE, "turn")
        assertEquals(tilt, head.tilt, TOLERANCE, "tilt")
        assertEquals(lean, head.lean, TOLERANCE, "lean")
        assertEquals(distance, head.distance, TOLERANCE, "distance")
    }
}
