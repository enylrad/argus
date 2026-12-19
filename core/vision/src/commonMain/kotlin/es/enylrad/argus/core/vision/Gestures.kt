package es.enylrad.argus.core.vision

/** One of the 51 movements of a face that MediaPipe measures, in its order. Left and right are those of the person. */
enum class Gesture {
    BrowDownLeft,
    BrowDownRight,
    BrowInnerUp,
    BrowOuterUpLeft,
    BrowOuterUpRight,
    CheekPuff,
    CheekSquintLeft,
    CheekSquintRight,
    EyeBlinkLeft,
    EyeBlinkRight,
    EyeLookDownLeft,
    EyeLookDownRight,
    EyeLookInLeft,
    EyeLookInRight,
    EyeLookOutLeft,
    EyeLookOutRight,
    EyeLookUpLeft,
    EyeLookUpRight,
    EyeSquintLeft,
    EyeSquintRight,
    EyeWideLeft,
    EyeWideRight,
    JawForward,
    JawLeft,
    JawOpen,
    JawRight,
    MouthClose,
    MouthDimpleLeft,
    MouthDimpleRight,
    MouthFrownLeft,
    MouthFrownRight,
    MouthFunnel,
    MouthLeft,
    MouthLowerDownLeft,
    MouthLowerDownRight,
    MouthPressLeft,
    MouthPressRight,
    MouthPucker,
    MouthRight,
    MouthRollLower,
    MouthRollUpper,
    MouthShrugLower,
    MouthShrugUpper,
    MouthSmileLeft,
    MouthSmileRight,
    MouthStretchLeft,
    MouthStretchRight,
    MouthUpperUpLeft,
    MouthUpperUpRight,
    NoseSneerLeft,
    NoseSneerRight,
}

/** How much of each gesture there is, from 0 to 1. The [numbers] are those of MediaPipe, with `_neutral` the first. */
class Gestures(numbers: FloatArray) {
    init {
        require(numbers.size == Gesture.entries.size + 1) { "${numbers.size} numbers are not the 52 of MediaPipe" }
    }

    private val numbers = numbers.copyOf()

    /** `_neutral` is not a movement, so the gestures start after it. */
    operator fun get(gesture: Gesture): Float = numbers[gesture.ordinal + 1]
}
