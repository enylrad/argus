package es.enylrad.argus.core.feature

import es.enylrad.argus.core.vision.FaceObservation

/** Follows the face. There is a new one each time the source is turned on, so it can remember. */
fun interface Detector<out Reading : Any> {
    /**
     * What can be said after this image, which may have no face. It is called once for each one, in order, and has to
     * be quick.
     */
    fun read(observation: FaceObservation): Reading
}
