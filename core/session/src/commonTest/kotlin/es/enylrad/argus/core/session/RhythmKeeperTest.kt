package es.enylrad.argus.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** When a camera gives its first image. It is never zero, because each one counts from a moment that only it knows. */
private val Start = 1.hours

class RhythmKeeperTest {
    private val rhythm = MutableStateFlow(Rhythm.Saving)
    private val keeper = RhythmKeeper(rhythm)

    @Test
    fun savingGives15PerSecondWithAnyCameraThatHasThem() {
        for (perSecond in listOf(18, 20, 25, 30, 60)) {
            val taken = imagesOf(perSecond, seconds = 60).filter(RhythmKeeper(rhythm)::takes)

            assertEquals(List(60) { 15 }, inEachSecond(taken), "$perSecond")
        }
    }

    @Test
    fun aCameraThatIsNotExactGivesTheSame() {
        for (perSecond in listOf(18, 20, 25, 30)) {
            val images = imagesOf(perSecond, seconds = 60)
                .mapIndexed { i, time -> if (i % 2 == 0) time else time - 3.milliseconds }

            assertEquals(900, images.count(RhythmKeeper(rhythm)::takes), "$perSecond")
        }
    }

    @Test
    fun savingTakesAllTheImagesOfACameraWithFewer() {
        for (perSecond in listOf(1, 10, 14)) {
            val images = imagesOf(perSecond, seconds = 60)

            assertEquals(images, images.filter(RhythmKeeper(rhythm)::takes), "$perSecond")
        }
    }

    /** The light changes how many images a camera gives. The one more is that of the change. */
    @Test
    fun whatASlowCameraMissedIsNotTakenLater() {
        val inTheDark = imagesOf(perSecond = 10, seconds = 10)
        val inTheLight = imagesOf(perSecond = 30, seconds = 10).map { it + 10.seconds }

        assertEquals(100, inTheDark.count(keeper::takes))
        assertEquals(151, inTheLight.count(keeper::takes))
    }

    @Test
    fun theRhythmCanChangeAtAnyMoment() {
        val taken = imagesOf(perSecond = 30, seconds = 3).filter { time ->
            rhythm.value = if (time - Start in 1.seconds..<2.seconds) Rhythm.EveryImage else Rhythm.Saving
            keeper.takes(time)
        }

        assertEquals(listOf(15, 30, 15), inEachSecond(taken))
    }

    private fun imagesOf(perSecond: Int, seconds: Int): List<Duration> =
        List(perSecond * seconds) { i -> Start + i.seconds / perSecond }

    private fun inEachSecond(images: List<Duration>): List<Int> =
        images.groupBy { (it - Start).inWholeSeconds }.map { it.value.size }
}
