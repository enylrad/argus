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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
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
    fun itWorksAwayFromTheThreadOfTheScreen() = runTest {
        val threads = mutableListOf<Thread>()
        val source = MadeUpSource {
            flow {
                threads += Thread.currentThread()
                emit(imageAt(1.seconds))
            }
        }

        sessionOf(source).watch(MutableStateFlow(Rhythm.EveryImage)).first { it is SessionUpdate.Watching }

        assertNotEquals(Thread.currentThread(), threads.single())
    }

    private fun sessionOf(source: ObservationSource) = WatchSession(source, MadeUpAccess())
}
