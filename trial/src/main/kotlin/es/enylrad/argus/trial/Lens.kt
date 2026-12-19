package es.enylrad.argus.trial

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import kotlin.math.tan

/** The lens MediaPipe imagines for every phone: how much it sees from top to bottom. */
private const val ASSUMED_DEGREES = 63.0

/** The front lens. One that sees more than MediaPipe imagines makes the face smaller, as if it were further away. */
class Lens(context: Context) {
    /** What turns the distance of MediaPipe into the one of this phone. */
    val correction: Float = run {
        val cameras = context.getSystemService(CameraManager::class.java)
        val front = cameras.cameraIdList.map(cameras::getCameraCharacteristics)
            .first { it[CameraCharacteristics.LENS_FACING] == CameraCharacteristics.LENS_FACING_FRONT }
        val sensorLength = checkNotNull(front[CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE]).width
        val focalLength = checkNotNull(front[CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS]).first()
        (tan(Math.toRadians(ASSUMED_DEGREES / 2)) / (sensorLength / (2 * focalLength))).toFloat()
    }
}
