package es.enylrad.argus.core.session

import es.enylrad.argus.core.feature.Insight
import es.enylrad.argus.core.vision.FaceObservation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration

/** What there is to say of what a source sees, with the detectors of the [insights]. */
internal fun Flow<Sight>.followedBy(insights: List<Insight<*>>): Flow<SessionUpdate> = flow {
    var follower = Follower(insights)
    collect { sight ->
        when (sight) {
            is Sight.Seen -> follower.conclude(sight.observation)?.let { emit(it) }

            is Sight.Blocked -> {
                // With new detectors, the time without images is not taken for closed eyes.
                follower = Follower(insights)
                emit(SessionUpdate.Blocked(sight.why))
            }
        }
    }
}

/** A new detector for each of the [insights], and the images they have read. */
private class Follower(insights: List<Insight<*>>) {
    private val detectors = insights.map { it.concluding() }
    private var last = -Duration.INFINITE

    /** Null for an image that is not later than the last one. */
    fun conclude(observation: FaceObservation): SessionUpdate? {
        if (observation.time <= last) return null
        last = observation.time
        return SessionUpdate.Watching(observation, detectors.map { conclude -> conclude(observation) })
    }
}

private fun <Reading : Any> Insight<Reading>.concluding(): (FaceObservation) -> Conclusion<Reading> {
    val detector = detector()
    return { observation -> Conclusion(this, detector.read(observation)) }
}
