package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val TOLERANCE = 0.0001f

/** How far apart the ends of each line that measures an eye are. */
private class Eye(val corners: Landmark, val lids: List<Landmark>)

/** In pixels of an image of 100 × 200, so its width cannot be mistaken for its height. */
private fun apart(x: Float = 0f, y: Float = 0f, z: Float = 0f) = Landmark(x / 100, y / 200, z / 100)

/** It is 20 pixels wide. Open, it would be 7 high, and it is 3.5: the mean of both lines between its lids. */
private val HalfOpen = Eye(corners = apart(x = 20f), lids = listOf(apart(y = 2.1f), apart(y = 4.9f)))

class EyesTest {
    @Test
    fun eachEyeHasItsOwnOpenness() {
        val moreOpen = Eye(HalfOpen.corners, lids = listOf(apart(y = 4.2f), apart(y = 7f)))
        val eyes = assertNotNull(eyesWith(left = HalfOpen, right = moreOpen))

        assertEquals(0.5f, eyes.left, TOLERANCE)
        assertEquals(0.8f, eyes.right, TOLERANCE)
    }

    /** Its 20 pixels are now 20 × the cosine of 50° aside and 20 × its sine in depth. */
    @Test
    fun anEyeTurned50DegreesIsAsOpenAsFacingTheLens() {
        assertOpenness(0.5f, Eye(corners = apart(x = 12.8558f, z = 15.3209f), lids = HalfOpen.lids))
        assertOpenness(0.5f, Eye(corners = apart(x = 12.8558f, z = -15.3209f), lids = HalfOpen.lids))
    }

    /** It leans 36.870°, whose sine and cosine are 0.6 and 0.8. */
    @Test
    fun anEyeIsAsOpenWithTheHeadOnAShoulder() {
        val lids = listOf(apart(x = -1.26f, y = 1.68f), apart(x = -2.94f, y = 3.92f))
        assertOpenness(0.5f, Eye(corners = apart(x = 16f, y = 12f), lids))
    }

    @Test
    fun closedLidsMeetAlsoWhenOneIsFurther() =
        assertOpenness(0f, Eye(HalfOpen.corners, lids = listOf(apart(z = 3f), apart(z = -3f))))

    /** It is 9 pixels high. */
    @Test
    fun anEyeIsNeverMoreThanOpen() =
        assertOpenness(1f, Eye(HalfOpen.corners, lids = listOf(apart(y = 9f), apart(y = 9f))))

    /** The sine and the cosine of 43.9° and 44.1° of turn, and of 39.9° and 40.1° of tilt. */
    @Test
    fun theEyesAreMeasuredUpTo44DegreesOfTurnAnd40OfTilt() {
        for (side in listOf(1f, -1f)) {
            assertNotNull(eyesWith(pose = poseOf(front = floatArrayOf(side * 0.69340f, 0f, 0.72055f))))
            assertNull(eyesWith(pose = poseOf(front = floatArrayOf(side * 0.69591f, 0f, 0.71813f))))
            assertNotNull(eyesWith(pose = poseOf(front = floatArrayOf(0f, side * 0.64145f, 0.76717f))))
            assertNull(eyesWith(pose = poseOf(front = floatArrayOf(0f, side * 0.64412f, 0.76492f))))
        }
    }

    /**
     * Aside, half of 0.8 + 0.6 − 0.1 − 0.3: to look to their left, the left eye goes out and the right one, in.
     * Up, half of 0.2 + 0.5 − 0.9 − 0.4.
     */
    @Test
    fun theGazeIsPositiveToTheLeftOfThePersonAndUp() {
        val gestures = gesturesWith(
            "eyeLookOutLeft" to 0.8f,
            "eyeLookInRight" to 0.6f,
            "eyeLookInLeft" to 0.1f,
            "eyeLookOutRight" to 0.3f,
            "eyeLookUpLeft" to 0.2f,
            "eyeLookUpRight" to 0.5f,
            "eyeLookDownLeft" to 0.9f,
            "eyeLookDownRight" to 0.4f,
        )
        val eyes = assertNotNull(eyesWith(gestures = gestures))

        assertEquals(0.5f, eyes.gazeAside, TOLERANCE)
        assertEquals(-0.3f, eyes.gazeUp, TOLERANCE)
    }

    private fun assertOpenness(expected: Float, eye: Eye) {
        val eyes = assertNotNull(eyesWith(left = eye, right = eye))
        assertEquals(expected, eyes.left, TOLERANCE)
        assertEquals(expected, eyes.right, TOLERANCE)
    }

    private fun eyesWith(
        left: Eye = HalfOpen,
        right: Eye = HalfOpen,
        gestures: FloatArray = gesturesWith(),
        pose: FloatArray = poseOf(),
    ): Eyes? {
        // Each of the other landmarks is far from the rest, so measuring with one of them gives something else.
        val landmarks = FloatArray(478 * 3) { place -> place.toFloat() }
        val ends = listOf(263 to 362, 385 to 380, 387 to 373, 33 to 133, 160 to 144, 158 to 153)
        for ((line, apart) in ends.zip(listOf(left.corners) + left.lids + right.corners + right.lids)) {
            floatArrayOf(0.5f, 0.3f, 0.1f).copyInto(landmarks, line.first * 3)
            floatArrayOf(0.5f + apart.x, 0.3f + apart.y, 0.1f + apart.z).copyInto(landmarks, line.second * 3)
        }
        return faceWith(landmarks, gestures, pose, Lens(imageWidth = 100, imageHeight = 200, focalLength = 100f)).eyes
    }
}
