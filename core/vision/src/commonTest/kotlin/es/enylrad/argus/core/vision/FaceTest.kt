package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** A head that faces the lens, 50 cm away. */
private val FacingTheLens = floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, -50f, 1f)

class FaceTest {
    /** Each number says its own place, so what is expected can be counted: the last landmark starts at 477 × 3. */
    @Test
    fun theLandmarksKeepTheOrderOfMediaPipe() {
        val landmarks = assertNotNull(faceFrom(FloatArray(1434) { place -> place.toFloat() })).landmarks

        assertEquals(Landmark(x = 0f, y = 1f, z = 2f), landmarks[0])
        assertEquals(Landmark(x = 3f, y = 4f, z = 5f), landmarks[1])
        assertEquals(Landmark(x = 1431f, y = 1432f, z = 1433f), landmarks[477])
    }

    /** A source can use one array for every image, and somebody may still be looking at the last face. */
    @Test
    fun aFaceStaysAsItWasWhenItsArrayIsUsedAgain() {
        val numbers = FloatArray(1434) { 0.25f }
        val face = assertNotNull(faceFrom(numbers))

        numbers.fill(0.75f)

        assertEquals(Landmark(x = 0.25f, y = 0.25f, z = 0.25f), face.landmarks[0])
    }

    /** The models of MediaPipe without irises give 468 landmarks. */
    @Test
    fun aFaceWithMoreOrFewerLandmarksIsRefused() {
        for (count in listOf(468, 479)) {
            assertFailsWith<IllegalArgumentException> { faceFrom(FloatArray(count * 3)) }
        }
    }

    /** When MediaPipe finds nobody, it gives neither landmarks nor a pose. */
    @Test
    fun anImageWithoutAFaceIsObservedToo() {
        val image = ImageFacts(width = 480, height = 640, isMirror = true, exposure = 33.milliseconds, iso = 800)
        val face = faceOf(landmarks = floatArrayOf(), pose = floatArrayOf(), imageHeight = 640, focalLength = 435.5f)

        assertNull(FaceObservation(time = 7.seconds, image, face).face)
    }

    private fun faceFrom(landmarks: FloatArray): Face? =
        faceOf(landmarks, pose = FacingTheLens, imageHeight = 640, focalLength = 435.5f)
}
