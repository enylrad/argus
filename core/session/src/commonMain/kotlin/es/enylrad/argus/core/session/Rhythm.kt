package es.enylrad.argus.core.session

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** How many images are analyzed: all of them, or 15 per second when nobody looks at the lines. */
enum class Rhythm { EveryImage, Saving }

private const val SAVING_IMAGES_PER_SECOND = 15
private val SavingPeriod = 1.seconds / SAVING_IMAGES_PER_SECOND

/**
 * Says which images are analyzed with the [rhythm] that is asked for. A source has a new one each time it is turned on.
 *
 * To save it goes by the time of each image, because one of every two is 15 per second only with a camera of 30. With
 * one that gives fewer than 15, it takes them all.
 */
class RhythmKeeper(private val rhythm: StateFlow<Rhythm>) {
    /** The time from which an image is analyzed. The first one always is. */
    private var due: Duration? = null

    /** Whether the image of this [time] is analyzed. It is asked once for each one, in order. */
    fun takes(time: Duration): Boolean {
        val expected = due ?: time
        val isDue = time >= expected
        // When it is late the next one is due now, or a slow camera would leave a debt of images to take later.
        if (isDue) due = maxOf(expected + SavingPeriod, time)
        return isDue || rhythm.value == Rhythm.EveryImage
    }
}
