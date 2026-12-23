package es.enylrad.argus.core.testing

import es.enylrad.argus.core.vision.FaceObservation
import es.enylrad.argus.core.vision.Gesture
import es.enylrad.argus.core.vision.ImageFacts
import es.enylrad.argus.core.vision.Lens
import es.enylrad.argus.core.vision.faceOf
import kotlin.math.tan
import kotlin.time.Duration

/** The analyzed image, held upright, and the front lens of a Pixel 6a in pixels of that image. */
internal const val IMAGE_WIDTH = 480
internal const val IMAGE_HEIGHT = 640
private const val FOCAL_LENGTH = 435.5f

/** What MediaPipe supposes that every lens sees, from the top of the image to its bottom. `core/vision` corrects it. */
private const val SUPPOSED_VIEW_DEGREES = 63f
private val SupposedFocalLength = IMAGE_HEIGHT / 2 / tan(SUPPOSED_VIEW_DEGREES / 2 * RADIANS_PER_DEGREE)

/**
 * What MediaPipe gives of the drawn face at most, as `docs/research/live-checks.md` says. Nobody has measured its
 * eyebrows, so they are given as they are asked for.
 */
private const val WIDEST_MOUTH = 0.4f
private const val WIDEST_SMILE = 0.4f
private const val FURTHEST_GAZE = 0.5f

/** Those of its drawing at rest, as `clarityOf` measures them. */
private const val LIGHT = 0.53f
private const val SHARPNESS = 0.88f

/** Where a [place] is seen in the image, in pixels from its left and its top. */
internal class SeenPoint(val x: Float, val y: Float, val place: Place)

/**
 * The drawn face in a [pose]: the average face of MediaPipe, moved by hand and seen through the lens of a phone.
 *
 * It stands in for a real one. `core/vision` measures in it what the pose asks for.
 */
class DrawnFace(val pose: DrawnPose) {
    private val eyesInFront = FaceParts.cornersOfEyes.map { AverageFace.points[it].turnedBy(pose).z }.average()
    private val middleDistance = pose.distance + eyesInFront.toFloat()

    /** How many pixels of the image a centimeter is, at the distance of the middle of the head. */
    internal val scale = FOCAL_LENGTH / middleDistance

    /** The 478 landmarks, where the lens sees them. */
    internal val points = pointsOf(pose).map { seen(it.turnedBy(pose)) }

    /** Where the lens sees a [place], which does not turn with the head. */
    internal fun seen(place: Place): SeenPoint {
        val scale = FOCAL_LENGTH / (middleDistance - place.z)
        return SeenPoint(IMAGE_WIDTH / 2 + scale * place.x, IMAGE_HEIGHT / 2 - scale * place.y, place)
    }

    /** What is measured in its image. Nothing says its exposure and its ISO, because no camera takes it. */
    fun observedAt(time: Duration): FaceObservation {
        val image = ImageFacts(
            width = IMAGE_WIDTH,
            height = IMAGE_HEIGHT,
            isMirror = true,
            light = LIGHT,
            sharpness = SHARPNESS,
            exposure = null,
            iso = null,
        )
        val face = faceOf(landmarks(), gestures(), poseNumbers(), Lens(IMAGE_WIDTH, IMAGE_HEIGHT, FOCAL_LENGTH))
        return FaceObservation(time, image, face)
    }

    /** As MediaPipe gives them: from 0 to 1 over the image, with a depth that has the scale of the width. */
    internal fun landmarks(): FloatArray = points.flatMap { point ->
        listOf(point.x / IMAGE_WIDTH, point.y / IMAGE_HEIGHT, -point.place.z * scale / IMAGE_WIDTH)
    }.toFloatArray()

    /** The 16 of MediaPipe: where the left, the top and the front of the head point, and where its middle is. */
    internal fun poseNumbers(): FloatArray {
        val axes = listOf(Place(1f, 0f, 0f), Place(0f, 1f, 0f), Place(0f, 0f, 1f)).map { it.turnedBy(pose) }
        val supposedDistance = middleDistance * SupposedFocalLength / FOCAL_LENGTH
        return axes.flatMap { (x, y, z) -> listOf(x, y, z, 0f) }.toFloatArray() +
            floatArrayOf(0f, 0f, -supposedDistance, 1f)
    }

    internal fun gestures(): FloatArray {
        // `_neutral` goes before the others.
        val numbers = FloatArray(1 + Gesture.entries.size)
        fun set(number: Float, vararg gestures: Gesture) = gestures.forEach { numbers[1 + it.ordinal] = number }
        set(1 - pose.left, Gesture.EyeBlinkLeft)
        set(1 - pose.right, Gesture.EyeBlinkRight)
        set(WIDEST_MOUTH * pose.mouth, Gesture.JawOpen)
        set(WIDEST_SMILE * pose.smile, Gesture.MouthSmileLeft, Gesture.MouthSmileRight)
        set(pose.brows, Gesture.BrowOuterUpLeft, Gesture.BrowOuterUpRight)
        set(maxOf(0f, FURTHEST_GAZE * pose.gaze), Gesture.EyeLookOutLeft, Gesture.EyeLookInRight)
        set(maxOf(0f, -FURTHEST_GAZE * pose.gaze), Gesture.EyeLookInLeft, Gesture.EyeLookOutRight)
        return numbers
    }
}
