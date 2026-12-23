package es.enylrad.argus.core.testing

import es.enylrad.argus.core.vision.Eyes
import es.enylrad.argus.core.vision.Gesture
import es.enylrad.argus.core.vision.ImageFacts
import es.enylrad.argus.core.vision.Lens
import es.enylrad.argus.core.vision.faceOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** In degrees and in centimeters. */
private const val TOLERANCE = 0.01f

/** Wide open, an eye gives 0.97, and 0.92 with the chin 15° down, because its height is measured flat. */
private const val EYE_TOLERANCE = 0.1f

/** What is lost by keeping the coordinates as Float. */
private const val SUM_TOLERANCE = 0.001

internal val AllAtOnce = DrawnPose(
    turn = -25f,
    tilt = 15f,
    lean = 10f,
    distance = 50f,
    left = 0.2f,
    right = 0.8f,
    mouth = 0.6f,
    smile = 0.5f,
    brows = 0.7f,
    gaze = -0.6f,
)

class DrawnFaceTest {
    @Test
    fun whatIsMeasuredIsWhatWasAskedFor() {
        assertMeasured(DrawnPose())
        for (side in listOf(1f, -1f)) {
            assertMeasured(DrawnPose(turn = side * 40f))
            assertMeasured(DrawnPose(tilt = side * 15f))
            assertMeasured(DrawnPose(lean = side * 30f))
            assertMeasured(DrawnPose(gaze = side), gaze = side * 0.5f)
        }
        assertMeasured(DrawnPose(distance = 25f))
        assertMeasured(DrawnPose(distance = 100f))
        assertMeasured(DrawnPose(left = 0f))
        assertMeasured(DrawnPose(right = 0f))
        assertMeasured(DrawnPose(left = 0.5f, right = 0.5f))
        assertMeasured(DrawnPose(mouth = 1f), mouth = 0.4f)
        assertMeasured(DrawnPose(smile = 1f), smile = 0.4f)
        assertMeasured(DrawnPose(brows = 1f), brows = 1f)
        assertMeasured(AllAtOnce, mouth = 0.24f, smile = 0.2f, brows = 0.7f, gaze = -0.3f)
    }

    /**
     * MediaPipe says 44° of a head turned 50, and there `core/vision` stops measuring. The drawn face says the 50 it
     * has, so its landmarks go here with the pose of one that faces the lens.
     */
    @Test
    fun theEyesAreToldApartTurnedUpTo50DegreesAndTiltedUpTo40() {
        for (turn in -50..50 step 10) {
            for (tilt in -40..40 step 10) {
                val pose = DrawnPose(turn = turn.toFloat(), tilt = tilt.toFloat())
                val open = eyesFacingTheLens(pose)
                val closed = eyesFacingTheLens(pose.copy(left = 0f, right = 0f))

                assertTrue(minOf(open.left, open.right) > 0.6f, "open: $pose")
                assertTrue(maxOf(closed.left, closed.right) < 0.15f, "closed: $pose")
            }
        }
    }

    /**
     * Each number is a sum of the coordinates of the 478 landmarks, as [weighedSumOf] does it. They were calculated
     * apart, with `docs/design/drawn-face.js`: with a landmark 1 pixel away, or with the one beside it, it is another.
     */
    @Test
    fun theLandmarksAreWhereTheSketchPutsThem() {
        val sums = mapOf(
            DrawnPose() to 21_279.7446,
            DrawnPose(turn = 30f) to 22_625.8073,
            DrawnPose(tilt = 20f) to 20_690.9000,
            DrawnPose(lean = -15f) to 21_345.3503,
            DrawnPose(distance = 60f) to 21_909.2170,
            DrawnPose(left = 0f) to 21_282.0417,
            DrawnPose(right = 0f) to 21_282.8428,
            DrawnPose(left = 0.5f, right = 0.5f) to 21_282.4422,
            DrawnPose(mouth = 1f) to 21_507.0125,
            DrawnPose(mouth = 0.3f) to 21_349.6470,
            DrawnPose(smile = 1f) to 21_254.0198,
            DrawnPose(brows = 1f) to 21_272.1477,
            DrawnPose(gaze = 1f) to 21_285.5122,
            AllAtOnce to 20_868.0725,
        )
        for ((pose, sum) in sums) {
            assertEquals(sum, weighedSumOf(DrawnFace(pose).landmarks().toList()), SUM_TOLERANCE, "$pose")
        }
    }

    /** Calculated apart too, from the file of MediaPipe: a number copied wrong gives another. */
    @Test
    fun theAverageFaceIsTheOneOfMediaPipe() {
        val points = AverageFace.points.flatMap { (x, y, z) -> listOf(x, y, z) }

        assertEquals(80_286.8100, weighedSumOf(points), SUM_TOLERANCE)
        assertEquals(30_687_337.0, weighedSumOf(AverageSkin.triangles.flatten().map(Int::toFloat)))
    }

    @Test
    fun theImageIsTheOneOfAFrontCameraThatSaysNothingOfItself() {
        val observation = DrawnFace(DrawnPose()).observedAt(7.seconds)
        val image = ImageFacts(480, 640, isMirror = true, light = 0.53f, sharpness = 0.88f, exposure = null, iso = null)

        assertEquals(7.seconds, observation.time)
        assertEquals(image, observation.image)
    }

    /** Its gestures are given by hand, because MediaPipe does not give as much as was asked for. */
    private fun assertMeasured(
        pose: DrawnPose,
        mouth: Float = 0f,
        smile: Float = 0f,
        brows: Float = 0f,
        gaze: Float = 0f,
    ) {
        val face = assertNotNull(DrawnFace(pose).observedAt(Duration.ZERO).face)
        val eyes = assertNotNull(face.eyes, "$pose")
        fun assertGesture(expected: Float, vararg gestures: Gesture) =
            gestures.forEach { assertEquals(expected, face.gestures[it], TOLERANCE, "$it: $pose") }

        assertEquals(pose.turn, face.head.turn, TOLERANCE, "turn: $pose")
        assertEquals(pose.tilt, face.head.tilt, TOLERANCE, "tilt: $pose")
        assertEquals(pose.lean, face.head.lean, TOLERANCE, "lean: $pose")
        assertEquals(pose.distance, face.head.distance, TOLERANCE, "distance: $pose")
        assertEquals(pose.left, eyes.left, EYE_TOLERANCE, "left eye: $pose")
        assertEquals(pose.right, eyes.right, EYE_TOLERANCE, "right eye: $pose")
        assertEquals(gaze, eyes.gazeAside, TOLERANCE, "gaze: $pose")
        assertGesture(1 - pose.left, Gesture.EyeBlinkLeft)
        assertGesture(1 - pose.right, Gesture.EyeBlinkRight)
        assertGesture(mouth, Gesture.JawOpen)
        assertGesture(smile, Gesture.MouthSmileLeft, Gesture.MouthSmileRight)
        assertGesture(brows, Gesture.BrowOuterUpLeft, Gesture.BrowOuterUpRight)
    }

    private fun eyesFacingTheLens(pose: DrawnPose): Eyes {
        val lens = Lens(imageWidth = 480, imageHeight = 640, focalLength = 435.5f)
        val straight = DrawnFace(DrawnPose())
        val face = faceOf(DrawnFace(pose).landmarks(), straight.gestures(), straight.poseNumbers(), lens)
        return assertNotNull(face?.eyes)
    }

    /** Each number counts from 1 to 97 times, so the sum also changes when two of them trade places. */
    private fun weighedSumOf(numbers: List<Float>): Double =
        numbers.withIndex().sumOf { (place, number) -> (1 + place % 97) * number.toDouble() }
}
