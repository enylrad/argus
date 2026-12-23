package es.enylrad.argus.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.time.Duration.Companion.seconds

class WatchSessionOnScreenTest {
    @Test
    fun itWorksAwayFromTheThreadOfTheScreen() = runTest {
        val threads = mutableListOf<Thread>()
        val source = MadeUpSource {
            flow {
                threads += Thread.currentThread()
                emit(imageAt(1.seconds))
            }
        }

        WatchSession(source).watch(MutableStateFlow(Rhythm.EveryImage)).first { it is SessionUpdate.Watching }

        assertNotEquals(Thread.currentThread(), threads.single())
    }
}
