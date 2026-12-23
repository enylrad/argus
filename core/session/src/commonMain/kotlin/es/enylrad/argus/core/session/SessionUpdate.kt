package es.enylrad.argus.core.session

import es.enylrad.argus.core.vision.FaceObservation

/** What the session says at a moment. */
sealed interface SessionUpdate {
    /** The source is turning on, and nothing has been seen yet. */
    data object Starting : SessionUpdate

    class Blocked(val why: Blocker) : SessionUpdate

    /** What is seen in the last image, and what each insight says of it. */
    class Watching(val observation: FaceObservation, val conclusions: List<Conclusion<*>>) : SessionUpdate
}
