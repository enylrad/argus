package es.enylrad.argus.core.vision

import kotlin.test.assertNotNull

/** The names that MediaPipe gives to its 52 numbers, in its order. */
internal val GesturesOfMediaPipe = """
    _neutral browDownLeft browDownRight browInnerUp browOuterUpLeft browOuterUpRight cheekPuff cheekSquintLeft
    cheekSquintRight eyeBlinkLeft eyeBlinkRight eyeLookDownLeft eyeLookDownRight eyeLookInLeft eyeLookInRight
    eyeLookOutLeft eyeLookOutRight eyeLookUpLeft eyeLookUpRight eyeSquintLeft eyeSquintRight eyeWideLeft eyeWideRight
    jawForward jawLeft jawOpen jawRight mouthClose mouthDimpleLeft mouthDimpleRight mouthFrownLeft mouthFrownRight
    mouthFunnel mouthLeft mouthLowerDownLeft mouthLowerDownRight mouthPressLeft mouthPressRight mouthPucker mouthRight
    mouthRollLower mouthRollUpper mouthShrugLower mouthShrugUpper mouthSmileLeft mouthSmileRight mouthStretchLeft
    mouthStretchRight mouthUpperUpLeft mouthUpperUpRight noseSneerLeft noseSneerRight
""".trim().split(Regex("\\s+"))

/** The numbers of MediaPipe, by their names. Those that are not given are 0. */
internal fun gesturesWith(vararg numbers: Pair<String, Float>): FloatArray {
    val byName = numbers.toMap()
    return FloatArray(52) { place -> byName[GesturesOfMediaPipe[place]] ?: 0f }
}

/** A face of which only what a test gives means something. */
internal fun faceWith(
    landmarks: FloatArray = FloatArray(478 * 3),
    gestures: FloatArray = gesturesWith(),
    pose: FloatArray = poseOf(),
    lens: Lens = Lens(imageWidth = 480, imageHeight = 640, focalLength = 435.5f),
): Face = assertNotNull(faceOf(landmarks, gestures, pose, lens))

/**
 * The 16 numbers of MediaPipe: where the left, the top and the front of the head point, and where its middle is. Each
 * place is x to the right of the image, y up and z towards the lens. Being at one side changes nothing.
 */
internal fun poseOf(
    left: FloatArray = floatArrayOf(1f, 0f, 0f),
    top: FloatArray = floatArrayOf(0f, 1f, 0f),
    front: FloatArray = floatArrayOf(0f, 0f, 1f),
    distance: Float = 50f,
): FloatArray = left + 0f + top + 0f + front + 0f + floatArrayOf(7f, -4f, -distance, 1f)
