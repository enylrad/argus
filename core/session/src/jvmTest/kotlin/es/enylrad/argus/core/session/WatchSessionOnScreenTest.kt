package es.enylrad.argus.core.session

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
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
import es.enylrad.argus.core.session.resources.Res
import es.enylrad.argus.core.session.resources.made_up
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class WatchSessionOnScreenTest {
    @Test
    fun theLiveImageIsThatOfTheSource() = runComposeUiTest {
        val source = object : ObservationSource by MadeUpSource() {
            @Composable
            override fun LiveImage(modifier: Modifier) = BasicText("What the source sees", modifier)
        }

        setContent { sessionOf(source).LiveImage(Modifier.testTag("image")) }

        onNodeWithTag("image").assertIsDisplayed()
    }

    @Test
    fun aSourceCanHaveNothingToShow() = runComposeUiTest {
        setContent { sessionOf(MadeUpSource()).LiveImage(Modifier) }

        onRoot().onChildren().assertCountEquals(0)
    }

    @Test
    fun theDetectorsWorkAwayFromTheThreadOfTheScreen() = runTest {
        val threads = mutableListOf<Thread>()
        val insight = Insight({ Detector { threads += Thread.currentThread() } })
        // It does not wait before its image, because that is enough to go to another thread.
        val source = MadeUpSource { flowOf(imageAt(1.seconds)) }
        val session = sessionOf(source, MadeUpFeature("pear", insight))

        session.watch(MutableStateFlow(Rhythm.EveryImage)).first { it is SessionUpdate.Watching }

        assertNotEquals(Thread.currentThread(), threads.single())
    }

    @Test
    fun anIdCannotBeRepeated() {
        val eyes = insightWith(measures = listOf("eyes.left", "eyes.right"), overlay = "mesh")
        val head = insightWith(measures = listOf("mesh", "turn"), overlay = "arrow")
        val again = insightWith(measures = listOf("turn", "eyes.left"), overlay = "numbers")
        val mesh = insightWith(measures = emptyList(), overlay = "mesh")

        sessionOf(MadeUpSource(), eyes, head)
        assertEquals(setOf("eyes.left", "turn"), repeatedIn(eyes, head, again))
        assertEquals(setOf("mesh"), repeatedIn(eyes, head, mesh))
        assertEquals(setOf("smile"), repeatedIn(insightWith(measures = listOf("smile", "smile"), overlay = "lips")))
    }

    private fun repeatedIn(vararg features: MadeUpFeature): Set<String> {
        val refusal = assertFailsWith<IllegalArgumentException> { sessionOf(MadeUpSource(), *features) }
        return refusal.message.orEmpty().substringAfter(": ").split(", ").toSet()
    }

    private fun sessionOf(source: ObservationSource, vararg features: MadeUpFeature) =
        WatchSession(source, MadeUpAccess(), features.toList())

    private fun insightWith(measures: List<String>, overlay: String): MadeUpFeature {
        val unit = MeasureUnit(symbol = "", decimals = 0)
        val insight = Insight(
            detector = { Detector { 1f } },
            overlays = listOf(Overlay(OverlayId(overlay), Res.string.made_up, isOnAtFirst = true) { _, _ -> }),
            measures = measures.map { id ->
                val measure = Measure<Float>(MeasureId(id), Res.string.made_up, unit, range = 0f..1f) { it }
                MeasureGroup(Res.string.made_up, listOf(measure))
            },
        )
        return MadeUpFeature(overlay, insight)
    }
}
