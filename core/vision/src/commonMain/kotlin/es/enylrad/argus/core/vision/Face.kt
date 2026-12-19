package es.enylrad.argus.core.vision

/**
 * A face found in an image. Left and right are always those of the person.
 *
 * The [eyes] are null when they cannot be measured, because the head is turned or tilted too much.
 */
class Face(val landmarks: Landmarks, val gestures: Gestures, val head: Head, val eyes: Eyes?) {
    /** How open the mouth is, from 0 (closed) to 1. */
    val mouth: Float get() = gestures[Gesture.JawOpen]
}

/**
 * How a lens sees: the size of its image and its [focalLength], all in pixels of that image. The image is upright, so
 * its width and its height trade places when the phone is on its side.
 */
class Lens(val imageWidth: Int, val imageHeight: Int, val focalLength: Float)

/**
 * The face in what MediaPipe gives of an image, or null when it found none and there are no landmarks.
 *
 * The [landmarks] are x, y and z of one after another, and the [gestures] go in its order, with `_neutral` the first.
 * The [pose] is the matrix that takes the average face of MediaPipe to the place of this one, column by column. The
 * arrays are not kept, so they can be used again for the next image.
 */
fun faceOf(landmarks: FloatArray, gestures: FloatArray, pose: FloatArray, lens: Lens): Face? {
    if (landmarks.isEmpty()) return null
    val faceLandmarks = Landmarks(landmarks)
    val faceGestures = Gestures(gestures)
    val head = headOf(pose, lens)
    return Face(faceLandmarks, faceGestures, head, eyesOf(faceLandmarks, faceGestures, head, lens))
}
