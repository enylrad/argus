package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertEquals

private const val TOLERANCE = 0.0001f

class ClarityTest {
    /** 29.9 + 117.4 + 5.7. */
    @Test
    fun eachPartOfAColorHasItsWeight() = assertEquals(153f, brightnessOf(red = 100, green = 200, blue = 50), TOLERANCE)

    /** It goes from the column 3.5 to the 6.5, and from the row 2.5 to the 4.5. */
    @Test
    fun theLightAndTheSharpnessAreThoseOfTheBoxOfTheFace() {
        val face = faceBetween(left = 0.35f, top = 0.125f, right = 0.65f, bottom = 0.225f)
        assertOnlyTheBoxCounts(face, imageWidth = 10, imageHeight = 20, left = 3, top = 2)
    }

    @Test
    fun withoutAFaceTheyAreThoseOfTheMiddleOfTheImage() =
        assertOnlyTheBoxCounts(face = null, imageWidth = 8, imageHeight = 6, left = 2, top = 1)

    /** The whole image: 150 in its first point and in its last one, and 50 in the other 198. Their mean is 51. */
    @Test
    fun whatAFaceHasOutOfTheImageDoesNotCount() {
        val face = faceBetween(left = -0.2f, top = -0.2f, right = 1.2f, bottom = 1.2f)
        val clarity = clarityOf(face, imageWidth = 10, imageHeight = 20) { x, y ->
            check(x in 0..9 && y in 0..19) { "$x, $y is out of the image" }
            if (x + y == 0 || x + y == 28) 150f else 50f
        }

        assertEquals(0.2f, clarity.light, TOLERANCE)
    }

    @Test
    fun aFaceThatHasLeftTheImageGivesNothing() {
        for (left in listOf(-0.4f, 1.2f)) {
            val face = faceBetween(left, top = 0.1f, right = left + 0.2f, bottom = 0.9f)
            val clarity = clarityOf(face, imageWidth = 10, imageHeight = 20) { _, _ -> 51f }

            assertEquals(0f, clarity.light)
            assertEquals(0f, clarity.sharpness)
        }
    }

    @Test
    fun aFaceAsSmallAsAPointHasItsLight() {
        val face = faceBetween(left = 0.5f, top = 0.5f, right = 0.5f, bottom = 0.5f)
        val clarity = clarityOf(face, imageWidth = 10, imageHeight = 20) { x, y ->
            if (x == 5 &&
                y == 10
            ) {
                51f
            } else {
                255f
            }
        }

        assertEquals(0.2f, clarity.light, TOLERANCE)
        assertEquals(0f, clarity.sharpness)
    }

    /** 100.3 / 255. Adding up so many points with less precision would show. */
    @Test
    fun anImageOfTheCameraIsAsLightAsItsPoints() {
        val clarity = clarityOf(face = null, imageWidth = 480, imageHeight = 640) { _, _ -> 100.3f }

        assertEquals(0.39333f, clarity.light, TOLERANCE)
    }

    /**
     * A box of 4 × 3 points in a white image. Their mean is 51, which is 0.2 × 255.
     *
     * Only the two in the middle have four beside them: the Laplacian of the 54 is 12, and that of the 51, −8. Both are
     * 10 away from their mean, so the variance is 100, which gives half of the sharpness.
     */
    private fun assertOnlyTheBoxCounts(face: Face?, imageWidth: Int, imageHeight: Int, left: Int, top: Int) {
        val box = listOf(
            listOf(43f, 51f, 54f, 51f),
            listOf(51f, 54f, 51f, 52f),
            listOf(51f, 51f, 52f, 51f),
        )
        var asked = 0
        val clarity = clarityOf(face, imageWidth, imageHeight) { x, y ->
            asked++
            box.getOrNull(y - top)?.getOrNull(x - left) ?: 255f
        }

        assertEquals(0.2f, clarity.light, TOLERANCE)
        assertEquals(0.5f, clarity.sharpness, TOLERANCE)
        assertEquals(12, asked, "asking for a point more than once takes time from every image")
    }

    /** Its first landmark is in the middle, another at the left and the bottom, and the others at the right and top. */
    private fun faceBetween(left: Float, top: Float, right: Float, bottom: Float): Face {
        val middle = floatArrayOf((left + right) / 2, (top + bottom) / 2, 0f)
        val others = FloatArray(476 * 3) { floatArrayOf(right, top, 0f)[it % 3] }
        return faceWith(middle + floatArrayOf(left, bottom, 0f) + others)
    }
}
