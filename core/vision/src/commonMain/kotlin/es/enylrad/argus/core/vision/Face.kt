package es.enylrad.argus.core.vision

/** A face found in an image. Left and right are always those of the person. */
class Face(val landmarks: Landmarks, val head: Head)

/**
 * The face in what MediaPipe gives of an image, or null when it found none and there are no landmarks.
 *
 * The [landmarks] are x, y and z of one after another. The [pose] is the matrix that takes the average face of
 * MediaPipe to the place of this one, column by column. The arrays are not kept, so they can be used again for the next
 * image.
 *
 * The [imageHeight] and the [focalLength] of the lens are in pixels of that image. It is upright, so its height is
 * another one when the phone is on its side.
 */
fun faceOf(landmarks: FloatArray, pose: FloatArray, imageHeight: Int, focalLength: Float): Face? {
    if (landmarks.isEmpty()) return null
    return Face(Landmarks(landmarks), headOf(pose, imageHeight, focalLength))
}
