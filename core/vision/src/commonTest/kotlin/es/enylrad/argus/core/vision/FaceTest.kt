package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class FaceTest {
    /** Each number says its own place, so what is expected can be counted: the last landmark starts at 477 × 3. */
    @Test
    fun theLandmarksKeepTheOrderOfMediaPipe() {
        val landmarks = faceWith(FloatArray(1434) { place -> place.toFloat() }).landmarks

        assertEquals(Landmark(x = 0f, y = 1f, z = 2f), landmarks[0])
        assertEquals(Landmark(x = 3f, y = 4f, z = 5f), landmarks[1])
        assertEquals(Landmark(x = 1431f, y = 1432f, z = 1433f), landmarks[477])
    }

    /** A source can use the same arrays for every image, and somebody may still be looking at the last face. */
    @Test
    fun aFaceStaysAsItWasWhenItsArraysAreUsedAgain() {
        val landmarks = FloatArray(1434) { 0.25f }
        val gestures = FloatArray(52) { 0.5f }
        val face = faceWith(landmarks, gestures)

        landmarks.fill(0.75f)
        gestures.fill(0.75f)

        assertEquals(Landmark(x = 0.25f, y = 0.25f, z = 0.25f), face.landmarks[0])
        assertEquals(0.5f, face.gestures[Gesture.JawOpen])
    }

    /** The models of MediaPipe without irises give 468 landmarks. */
    @Test
    fun aFaceWithMoreOrFewerLandmarksIsRefused() {
        for (count in listOf(468, 479)) {
            assertFailsWith<IllegalArgumentException> { faceWith(FloatArray(count * 3)) }
        }
    }

    /** When MediaPipe finds nobody, it gives neither landmarks nor gestures nor a pose. */
    @Test
    fun anImageWithoutAFaceIsObservedToo() {
        val image = ImageFacts(480, 640, isMirror = true, light = 0.4f, sharpness = 0.6f, 33.milliseconds, iso = 800)
        val nothing = floatArrayOf()
        val face = faceOf(nothing, gestures = nothing, pose = nothing, Lens(480, 640, focalLength = 435.5f))

        assertNull(FaceObservation(time = 7.seconds, image, face).face)
    }
}
