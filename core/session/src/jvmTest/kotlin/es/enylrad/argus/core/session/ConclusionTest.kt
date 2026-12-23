package es.enylrad.argus.core.session

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import es.enylrad.argus.core.feature.Detector
import es.enylrad.argus.core.feature.Insight
import es.enylrad.argus.core.feature.Measure
import es.enylrad.argus.core.feature.MeasureGroup
import es.enylrad.argus.core.feature.MeasureId
import es.enylrad.argus.core.feature.MeasureUnit
import es.enylrad.argus.core.feature.Overlay
import es.enylrad.argus.core.feature.OverlayId
import es.enylrad.argus.core.feature.OverlayScope
import es.enylrad.argus.core.session.resources.Res
import es.enylrad.argus.core.session.resources.made_up
import es.enylrad.argus.core.testing.DrawnFace
import es.enylrad.argus.core.testing.DrawnPose
import es.enylrad.argus.core.vision.Face
import es.enylrad.argus.core.vision.Landmark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration

private class Smile(val width: Float?)

@OptIn(ExperimentalTestApi::class)
class ConclusionTest {
    private val drawn = mutableListOf<String>()
    private val insight = Insight(
        detector = { Detector { Smile(width = null) } },
        card = { smile, isSmall -> BasicText("width: ${smile.width}, small: $isSmall") },
        overlays = listOf(overlay("lips"), overlay("teeth"), overlay("cheeks")),
        measures = listOf(
            group(measure("width", Smile::width), measure("half") { smile -> smile.width?.div(2) }),
            group(measure("always") { 1f }),
        ),
    )

    /** Whoever shows what is seen does not know what each feature concludes. */
    private val wide: Conclusion<*> = Conclusion(insight, Smile(width = 0.4f))
    private val unknown: Conclusion<*> = Conclusion(insight, Smile(width = null))

    @Test
    fun itShowsItsCard() = runComposeUiTest {
        setContent { wide.Card(isSmall = true) }

        onNodeWithText("width: 0.4, small: true").assertIsDisplayed()
    }

    @Test
    fun withoutACardItShowsNothing() = runComposeUiTest {
        setContent { Conclusion(Insight({ Detector { Smile(null) } }), Smile(null)).Card(isSmall = false) }

        onRoot().onChildren().assertCountEquals(0)
    }

    @Test
    fun itDrawsOnlyItsOverlaysThatAreOnAndInTheirOrder() {
        val on = setOf("cheeks", "lips", "of another feature").map(::OverlayId).toSet()

        wide.draw(NoScreen, faceOfSomebody(), on)

        assertEquals(listOf("lips of 0.4", "cheeks of 0.4"), drawn)
    }

    @Test
    fun itGivesTheNumberOfEachOfItsMeasures() {
        assertEquals(mapOf("width" to 0.4f, "half" to 0.2f, "always" to 1f), wide.numbersByName())
        assertEquals(mapOf("width" to null, "half" to null, "always" to 1f), unknown.numbersByName())
    }

    private fun Conclusion<*>.numbersByName() = numbers().mapKeys { it.key.name }

    private fun overlay(name: String): Overlay<Smile> =
        Overlay(OverlayId(name), Res.string.made_up, isOnAtFirst = true) { _, smile ->
            drawn += "$name of ${smile.width}"
        }

    private fun group(vararg measures: Measure<Smile>) = MeasureGroup(Res.string.made_up, measures.toList())

    private fun measure(name: String, number: (Smile) -> Float?) =
        Measure(MeasureId(name), Res.string.made_up, MeasureUnit("", decimals = 2), range = 0f..1f, number)

    private fun faceOfSomebody(): Face = checkNotNull(DrawnFace(DrawnPose()).observedAt(Duration.ZERO).face)

    private object NoScreen : OverlayScope, DrawScope by CanvasDrawScope() {
        override val left = -1f

        override fun placeOf(landmark: Landmark) = Offset.Zero

        override fun write(number: Float, unit: MeasureUnit, beside: Offset, side: Float) = Unit
    }
}
