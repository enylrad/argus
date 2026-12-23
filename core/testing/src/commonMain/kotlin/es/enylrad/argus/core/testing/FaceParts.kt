package es.enylrad.argus.core.testing

import es.enylrad.argus.core.vision.FaceLines
import es.enylrad.argus.core.vision.Line

/** Which landmarks are the parts of the face that move or that are drawn on their own. */
internal object FaceParts {
    /** Both lids go from the [outer] corner of the eye to the [inner] one. */
    class Eye(val outer: Int, val inner: Int, val upper: List<Int>, val lower: List<Int>, val iris: Line)

    val leftEye = Eye(
        outer = 263,
        inner = 362,
        upper = listOf(466, 388, 387, 386, 385, 384, 398),
        lower = listOf(249, 390, 373, 374, 380, 381, 382),
        iris = FaceLines.leftIris,
    )
    val rightEye = Eye(
        outer = 33,
        inner = 133,
        upper = listOf(246, 161, 160, 159, 158, 157, 173),
        lower = listOf(7, 163, 144, 145, 153, 154, 155),
        iris = FaceLines.rightIris,
    )
    val cornersOfEyes = listOf(rightEye.outer, rightEye.inner, leftEye.inner, leftEye.outer)

    /** The outer edge of each lip and the inner one, from the right corner of the mouth to the left one. */
    val upperLip = listOf(61, 185, 40, 39, 37, 0, 267, 269, 270, 409, 291)
    val lowerLip = listOf(61, 146, 91, 181, 84, 17, 314, 405, 321, 375, 291)
    val upperLipInside = listOf(78, 191, 80, 81, 82, 13, 312, 311, 310, 415, 308)
    val lowerLipInside = listOf(78, 95, 88, 178, 87, 14, 317, 402, 318, 324, 308)
    val cornersOfMouth = listOf(upperLip.first(), upperLip.last())

    /** The edge of the right eyebrow and that of the left one. */
    val brows = listOf(
        listOf(70, 63, 105, 66, 107, 55, 65, 52, 53, 46),
        listOf(300, 293, 334, 296, 336, 285, 295, 282, 283, 276),
    )
}
