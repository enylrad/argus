package es.enylrad.argus.core.vision

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class FaceLinesTest {
    /** Nor the other way around. They join every landmark but the last ten, which are those of the irises. */
    @Test
    fun theMeshHas1322LinesWithoutRepeatingAny() {
        assertEquals(1322, FaceLines.mesh.size)
        assertEquals(1322, FaceLines.mesh.distinctBy { (from, to) -> setOf(from, to) }.size)
        assertEquals((0..467).toSet(), FaceLines.mesh.flatMap { (from, to) -> listOf(from, to) }.toSet())
    }

    /** Both sums were calculated apart, from the files of MediaPipe: a number changed by accident gives another. */
    @Test
    fun theLinesAreThoseOfMediaPipe() {
        assertEquals(260_622_261, FaceLines.mesh.sumOf { (from, to) -> 1000 * from + to })
        assertEquals(30_194_406, FaceLines.contour.sumOf { (from, to) -> 1000 * from + to })
    }

    /** From between the eyes to below the tip, and around the wings. */
    @Test
    fun theContourHasTheNose() {
        val bridge = listOf(168, 6, 197, 195, 5, 4, 1, 19, 94, 2)
        val wings = listOf(98, 97, 2, 326, 327, 294, 278, 344, 440, 275, 4, 45, 220, 115, 48, 64, 98)
        for ((from, to) in bridge.zipWithNext() + wings.zipWithNext()) assertContains(FaceLines.contour, Line(from, to))
    }

    @Test
    fun theEdgeOfAnIrisIsTwoLandmarksAfterItsCenter() {
        assertEquals(Line(473, 475), FaceLines.leftIris)
        assertEquals(Line(468, 470), FaceLines.rightIris)
    }
}
