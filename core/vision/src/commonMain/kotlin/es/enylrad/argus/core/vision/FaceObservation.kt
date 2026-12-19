package es.enylrad.argus.core.vision

import kotlin.time.Duration

/**
 * What is measured in one image. Only numbers, with the [time] the image was taken.
 *
 * The time counts from a moment that only its source knows: only the difference between two says something.
 */
class FaceObservation(val time: Duration, val image: ImageFacts, val face: Face?)

/**
 * How the image was, to know whether the detection fails or the light does. [isMirror] says how it is shown.
 *
 * Its [width] and its [height] are those of the analyzed image, which is upright. [clarityOf] says its [light] and its
 * [sharpness], from 0 to 1. The [exposure] and the [iso] are null when the source cannot say them.
 */
data class ImageFacts(
    val width: Int,
    val height: Int,
    val isMirror: Boolean,
    val light: Float,
    val sharpness: Float,
    val exposure: Duration?,
    val iso: Int?,
)
