package es.enylrad.argus.core.session

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val EveryImage = MutableStateFlow(Rhythm.EveryImage)
private val Saving = MutableStateFlow(Rhythm.Saving)

@OptIn(ExperimentalCoroutinesApi::class)
class WatchSessionTest {
    private val access = MadeUpAccess()

    @Test
    fun theSourceIsOnOnlyWhileSomebodyWatches() = runTest {
        val source = MadeUpSource()
        val session = sessionOf(source)
        runCurrent()
        source.assertTurned(on = 0, off = 0)

        val somebody = Watching(session)
        source.assertTurned(on = 1, off = 0)

        somebody.leave()
        source.assertTurned(on = 1, off = 1)

        Watching(session)
        source.assertTurned(on = 2, off = 1)
    }

    @Test
    fun goingOutAndInQuicklyLeavesNeitherTwoOnNorNone() = runTest {
        val source = MadeUpSource(timeToClose = 1.seconds)
        val session = sessionOf(source)

        repeat(3) { Watching(session).leave() }
        val somebody = Watching(session)
        advanceTimeBy(999.milliseconds)
        source.assertTurned(on = 1, off = 0)
        assertEquals(listOf("starting"), somebody.told)

        advanceTimeBy(2.milliseconds)
        source.assertTurned(on = 2, off = 1)
        assertEquals(listOf("starting", "0 ms"), somebody.told)

        somebody.leave()
        advanceTimeBy(2.seconds)
        source.assertTurned(on = 2, off = 2)
    }

    @Test
    fun nothingIsKeptNotEvenForAMoment() = runTest {
        val source = MadeUpSource()
        val session = sessionOf(source)
        val before = Watching(session)
        advanceTimeBy(1.seconds)

        before.job.cancel()
        val after = Watching(session)

        assertEquals(listOf("starting", "0 ms"), after.told)
        source.assertTurned(on = 2, off = 1)
    }

    @Test
    fun twoWhoWatchAtATimeShareOneSource() = runTest {
        val source = MadeUpSource()
        val session = sessionOf(source)

        val first = Watching(session)
        advanceTimeBy(120.milliseconds)
        val second = Watching(session)
        assertEquals(listOf("starting", "0 ms", "50 ms", "100 ms"), first.told)
        assertEquals(listOf("100 ms"), second.told)

        first.leave()
        source.assertTurned(on = 1, off = 0)

        second.leave()
        source.assertTurned(on = 1, off = 1)
    }

    @Test
    fun savingAnalyzes15ImagesPerSecondAndChangingTheRhythmDoesNotTurnItOff() = runTest {
        val source = MadeUpSource()
        val rhythm = MutableStateFlow(Rhythm.Saving)
        val somebody = Watching(sessionOf(source), rhythm)
        advanceTimeBy(1.seconds)

        rhythm.value = Rhythm.EveryImage
        advanceTimeBy(1.seconds)

        assertEquals(listOf(15, 20), somebody.imagesInEachSecond)
        source.assertTurned(on = 1, off = 0)
    }

    @Test
    fun theRhythmIsThatOfWhoeverAsksForMore() = runTest {
        val session = sessionOf(MadeUpSource())
        val somebody = Watching(session, Saving)
        val whoeverAsksForMore = Watching(session, EveryImage)
        Watching(session, Saving)
        advanceTimeBy(1.seconds)

        whoeverAsksForMore.leave()
        advanceTimeBy(1.seconds)

        assertEquals(listOf(20, 15), somebody.imagesInEachSecond)
    }

    /** With this dispatcher, the first image is there before whoever turned the source on looks. */
    @Test
    fun whoeverTurnsItOnIsToldSoHoweverQuickTheSourceIs() = runTest {
        val session = sessionOf(MadeUpSource(), scope = backgroundScope + UnconfinedTestDispatcher(testScheduler))

        assertEquals(listOf("starting", "0 ms"), Watching(session).told)
    }

    @Test
    fun whoeverIsSlowGetsTheNewestAndHoldsNobodyBack() = runTest {
        val session = sessionOf(MadeUpSource())
        val slow = Watching(session, timeForEach = 1.seconds)
        val quick = Watching(session)

        advanceTimeBy(2.seconds)

        assertEquals(listOf("starting", "950 ms"), slow.told)
        assertEquals(listOf(20, 20), quick.imagesInEachSecond)
    }

    @Test
    fun whatBlocksTheSourceIsToldUntilItSeesAgain() = runTest {
        val source = seeing(imageAt(1.seconds), Sight.Blocked(Blocker.InUse), imageAt(2.seconds))

        val somebody = Watching(sessionOf(source))
        advanceTimeBy(1.seconds)

        assertEquals(listOf("starting", "1000 ms", "InUse", "2000 ms"), somebody.told)
    }

    @Test
    fun withoutPermissionTheSourceIsOff() = runTest {
        val source = MadeUpSource()
        access.isAllowed.value = false
        val somebody = Watching(sessionOf(source))
        assertEquals(listOf("starting", "NoPermission"), somebody.told)
        source.assertTurned(on = 0, off = 0)

        access.isAllowed.value = true
        runCurrent()
        assertEquals("0 ms", somebody.told.last())
        source.assertTurned(on = 1, off = 0)

        access.isAllowed.value = false
        runCurrent()
        assertEquals("NoPermission", somebody.told.last())
        source.assertTurned(on = 1, off = 1)
    }

    @Test
    fun theAppAsksForTheCamera() = runTest {
        sessionOf(MadeUpSource()).askForCamera()

        assertEquals(1, access.timesAsked)
    }

    @Test
    fun tryingAgainTurnsTheSourceOffAndOn() = runTest {
        val source = seeing(Sight.Blocked(Blocker.Broken), imageAt(1.seconds))
        val session = sessionOf(source)
        val somebody = Watching(session)
        advanceTimeBy(60.milliseconds)

        session.tryAgain()
        advanceTimeBy(60.milliseconds)

        source.assertTurned(on = 2, off = 1)
        assertEquals(listOf("starting", "Broken", "starting", "Broken"), somebody.told)
    }

    private fun TestScope.sessionOf(
        source: ObservationSource,
        scope: CoroutineScope = backgroundScope,
    ) = WatchSession(source, access, scope)

    /** Somebody who watches until they leave, and what they are told. */
    private inner class Watching(
        private val test: TestScope,
        session: WatchSession,
        rhythm: MutableStateFlow<Rhythm>,
        timeForEach: Duration,
    ) {
        private val updates = mutableListOf<SessionUpdate>()
        val told get() = updates.map(::textOf)
        val images get() = updates.filterIsInstance<SessionUpdate.Watching>()
        val imagesInEachSecond
            get() = images.groupBy { it.observation.time.inWholeSeconds }.map { it.value.size }
        val job = test.backgroundScope.launch {
            session.watch(rhythm).collect {
                updates += it
                delay(timeForEach)
            }
        }

        init {
            test.runCurrent()
        }

        fun leave() {
            job.cancel()
            test.runCurrent()
        }
    }

    private fun TestScope.Watching(
        session: WatchSession,
        rhythm: MutableStateFlow<Rhythm> = EveryImage,
        timeForEach: Duration = Duration.ZERO,
    ) = Watching(this, session, rhythm, timeForEach)

    private fun textOf(update: SessionUpdate) = when (update) {
        SessionUpdate.Starting -> "starting"
        is SessionUpdate.Blocked -> update.why.name
        is SessionUpdate.Watching -> "${update.observation.time.inWholeMilliseconds} ms"
    }
}
