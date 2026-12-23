package es.enylrad.argus.core.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import es.enylrad.argus.core.feature.resources.Res
import es.enylrad.argus.core.feature.resources.made_up
import es.enylrad.argus.core.testing.DrawnFace
import es.enylrad.argus.core.testing.DrawnPose
import es.enylrad.argus.core.vision.Gesture
import es.enylrad.argus.core.vision.Landmark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration

private class Smile(val width: Float?)

private val Share = MeasureUnit(symbol = "", decimals = 2)

@OptIn(ExperimentalTestApi::class)
class InsightTest {
    private val written = mutableListOf<String>()

    /** The app has a list of features, so it never knows what each one concludes. */
    private val insight: Insight<*> = Insight(
        detector = { Detector { observation -> Smile(observation.face?.gestures?.get(Gesture.MouthSmileLeft)) } },
        card = { smile, isSmall -> BasicText("smiling: ${smile.width != null}, small: $isSmall") },
        overlays = listOf(
            Overlay(OverlayId("smile"), Res.string.made_up, isOnAtFirst = true) { face, smile ->
                smile.width?.let { write(it, Share, beside = placeOf(face.landmarks[0]), side = left) }
            },
        ),
        measures = listOf(
            MeasureGroup(
                title = Res.string.made_up,
                measures = listOf(Measure(MeasureId("smile"), Res.string.made_up, Share, range = 0f..1f, Smile::width)),
            ),
        ),
    )

    @Test
    fun itsCardItsOverlaysAndItsMeasuresAreShownWithoutKnowingWhatItConcludes() = runComposeUiTest {
        setContent { LiveScreen(insight) }

        onNodeWithText("smiling: true, small: false").assertIsDisplayed()
        onNodeWithText("measured: 0.40").assertIsDisplayed()
        assertEquals(setOf("0.40"), written.toSet())
    }

    /** What the live screen will do with each insight. */
    @Composable
    private fun <Reading : Any> LiveScreen(insight: Insight<Reading>) {
        val observation = DrawnFace(DrawnPose(smile = 1f)).observedAt(Duration.ZERO)
        val reading = insight.detector().read(observation)
        Column(
            modifier = Modifier.drawBehind {
                val scope = MadeUpScope(this)
                observation.face?.let { face -> insight.overlays.forEach { it.draw(scope, face, reading) } }
            },
        ) {
            insight.card?.invoke(reading, false)
            for (measure in insight.measures.flatMap { it.measures }) {
                BasicText("measured: ${measure.unit.textOf(measure.number(reading), decimalPoint = ".")}")
            }
        }
    }

    private inner class MadeUpScope(draw: DrawScope) : OverlayScope, DrawScope by draw {
        override val left = -1f

        override fun placeOf(landmark: Landmark) = Offset(landmark.x * size.width, landmark.y * size.height)

        override fun write(number: Float, unit: MeasureUnit, beside: Offset, side: Float) {
            written += unit.textOf(number, decimalPoint = ".")
        }
    }
}
