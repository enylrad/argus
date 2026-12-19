package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GesturesTest {
    @Test
    fun theyAreThoseOfMediaPipeInItsOrder() =
        assertEquals(GesturesOfMediaPipe.drop(1), Gesture.entries.map { it.name.replaceFirstChar(Char::lowercase) })

    /** Each number says its own place. The first one is that of `_neutral`, which is not a movement. */
    @Test
    fun eachGestureHasItsNumber() {
        val face = faceWith(gestures = FloatArray(52) { place -> place / 100f })

        assertEquals(0.01f, face.gestures[Gesture.BrowDownLeft])
        assertEquals(0.51f, face.gestures[Gesture.NoseSneerRight])
        assertEquals(0.25f, face.mouth, "jawOpen")
    }

    /** Without `_neutral` they would be 51, and each gesture would get the number of the next one. */
    @Test
    fun moreOrFewerNumbersAreRefused() {
        for (count in listOf(51, 53)) {
            assertFailsWith<IllegalArgumentException> { faceWith(gestures = FloatArray(count)) }
        }
    }
}
