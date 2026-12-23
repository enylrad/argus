package es.enylrad.argus.core.session

import es.enylrad.argus.core.vision.FaceObservation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Where what is seen comes from: the camera, a drawn face, the cable, a recording. */
interface ObservationSource {
    /**
     * What it sees, image by image, or why it cannot. It is on while somebody collects it, shown or not.
     *
     * Everything is closed before the collection ends, because after that it can be turned on again. A [RhythmKeeper]
     * says which images the [rhythm] asks for.
     */
    fun sights(rhythm: StateFlow<Rhythm>): Flow<Sight>
}

/** What a source says at a moment. */
sealed interface Sight {
    class Seen(val observation: FaceObservation) : Sight

    class Blocked(val why: Blocker) : Sight
}

/** Why a source sees nothing. */
enum class Blocker {
    NoPermission,
    NoCamera,

    /** Another app has the camera. The source goes on by itself when it is free. */
    InUse,

    /** Whoever manages the phone does not let anybody use the camera. */
    Disabled,

    /** It has failed, and it has to be turned off and on again. */
    Broken,
}
