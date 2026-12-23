package es.enylrad.argus.core.session

import es.enylrad.argus.core.vision.FaceObservation
import es.enylrad.argus.core.vision.ImageFacts
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Those of a camera of 20 images per second: a test counts its time in whole milliseconds. */
private val BetweenImages = 50.milliseconds

/** A source that counts how many times it is turned on and off, and fails if it is turned on twice at a time. */
internal class MadeUpSource(
    private val timeToClose: Duration = Duration.ZERO,
    private val seen: (StateFlow<Rhythm>) -> Flow<Sight> = ::imagesOfACamera,
) : ObservationSource {
    private var timesOn = 0
    private var timesOff = 0

    override fun sights(rhythm: StateFlow<Rhythm>): Flow<Sight> = flow {
        check(timesOn == timesOff) { "The source is already on" }
        timesOn++
        try {
            emitAll(seen(rhythm))
        } finally {
            withContext(NonCancellable) { delay(timeToClose) }
            timesOff++
        }
    }

    fun assertTurned(on: Int, off: Int) = assertEquals("$on on, $off off", "$timesOn on, $timesOff off")
}

private fun imagesOfACamera(rhythm: StateFlow<Rhythm>): Flow<Sight> = flow {
    val keeper = RhythmKeeper(rhythm)
    var time = Duration.ZERO
    while (true) {
        if (keeper.takes(time)) emit(imageAt(time))
        delay(BetweenImages)
        time += BetweenImages
    }
}

/** A source that sees this, with time between one thing and the next for everybody to be told. */
internal fun seeing(vararg sights: Sight) = MadeUpSource { sights.asFlow().onEach { delay(BetweenImages) } }

/** An image without a face, because the session does not look at what is in it. */
internal fun imageAt(time: Duration): Sight {
    val image = ImageFacts(480, 640, isMirror = true, light = 0.5f, sharpness = 0.5f, exposure = null, iso = null)
    return Sight.Seen(FaceObservation(time, image, face = null))
}
