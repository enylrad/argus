package es.enylrad.argus.trial

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

private const val MODEL = "face_landmarker.task"

/** Corners of an eye, and the pairs of points above and below it, as MediaPipe numbers them. */
private class EyeLandmarks(val outer: Int, val inner: Int, val upper: List<Int>, val lower: List<Int>)

private val LeftEye = EyeLandmarks(outer = 263, inner = 362, upper = listOf(385, 387), lower = listOf(380, 373))
private val RightEye = EyeLandmarks(outer = 33, inner = 133, upper = listOf(160, 158), lower = listOf(144, 153))

/** Places of the matrix of the head, which is stored column by column. */
private const val SIDEWAYS_X = 0
private const val SIDEWAYS_Y = 1
private const val FORWARD_X = 8
private const val FORWARD_Y = 9
private const val FORWARD_Z = 10
private const val DEPTH = 14

/** What is measured in one image. [landmarks] are only to be drawn: they are never written. */
class Face(
    val landmarks: List<NormalizedLandmark>,
    val closedLeft: Float?,
    val closedRight: Float?,
    val ratioLeft: Float,
    val ratioRight: Float,
    val jawOpen: Float?,
    val yaw: Double,
    val pitch: Double,
    val roll: Double,
    val distanceInCentimeters: Float,
)

/** MediaPipe Face Landmarker. With the GPU, the thread that creates it has to be the one that uses and closes it. */
class FaceFinder(context: Context, setup: Setup) : AutoCloseable {
    private val landmarker = FaceLandmarker.createFromOptions(
        context,
        FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder().setModelAssetPath(MODEL).setDelegate(setup.processor.delegate).build(),
            )
            .setRunningMode(RunningMode.VIDEO)
            .setNumFaces(1)
            .setOutputFaceBlendshapes(setup.gestures)
            .setOutputFacialTransformationMatrixes(true)
            .build(),
    )

    fun find(image: Bitmap, takenNanos: Long): Face? =
        landmarker.detectForVideo(BitmapImageBuilder(image).build(), takenNanos / NANOS_PER_MILLI)
            .toFace(image.width, image.height)

    override fun close() = landmarker.close()
}

private fun FaceLandmarkerResult.toFace(width: Int, height: Int): Face? {
    val landmarks = faceLandmarks().firstOrNull() ?: return null
    val gestures = faceBlendshapes().orElse(null)?.firstOrNull()?.associate { it.categoryName() to it.score() }
    val head = facialTransformationMatrixes().get().first()
    return Face(
        landmarks = landmarks,
        closedLeft = gestures?.getValue("eyeBlinkLeft"),
        closedRight = gestures?.getValue("eyeBlinkRight"),
        ratioLeft = landmarks.heightToWidth(LeftEye, width, height),
        ratioRight = landmarks.heightToWidth(RightEye, width, height),
        jawOpen = gestures?.getValue("jawOpen"),
        yaw = Math.toDegrees(atan2(head[FORWARD_X], head[FORWARD_Z]).toDouble()),
        pitch = Math.toDegrees(asin((head[FORWARD_Y] / head.lengthOfForward()).coerceIn(-1f, 1f)).toDouble()),
        roll = Math.toDegrees(atan2(head[SIDEWAYS_Y], head[SIDEWAYS_X]).toDouble()),
        distanceInCentimeters = -head[DEPTH],
    )
}

private fun FloatArray.lengthOfForward(): Float =
    sqrt(this[FORWARD_X] * this[FORWARD_X] + this[FORWARD_Y] * this[FORWARD_Y] + this[FORWARD_Z] * this[FORWARD_Z])

/** How tall an eye is for its width. The places go from 0 to 1 on each side, so they need the size of the image. */
private fun List<NormalizedLandmark>.heightToWidth(eye: EyeLandmarks, width: Int, height: Int): Float {
    fun distance(from: Int, to: Int) =
        hypot((this[from].x() - this[to].x()) * width, (this[from].y() - this[to].y()) * height)
    val tall = eye.upper.zip(eye.lower).map { (upper, lower) -> distance(upper, lower) }.average()
    return (tall / distance(eye.outer, eye.inner)).toFloat()
}
