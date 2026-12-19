package es.enylrad.argus.trial

import com.google.mediapipe.tasks.core.Delegate

enum class Processor(val delegate: Delegate) {
    Cpu(Delegate.CPU),
    Gpu(Delegate.GPU),
}

/** The long and the short side of the analyzed image. All have the shape of the sensor, so they see the same. */
enum class Resolution(val long: Int, val short: Int) {
    Low(640, 480),
    Medium(1280, 960),
    High(1440, 1080),
}

enum class Drawing {
    /** The newest image of the camera, with the last lines there are. */
    OverLiveImage,

    /** The image the lines came from: they always match, and both arrive later. */
    OverAnalyzedImage,
}

/** One way of working, to compare it with the others. */
data class Setup(
    val processor: Processor = Processor.Cpu,
    val resolution: Resolution = Resolution.Low,
    val gestures: Boolean = true,
    val drawing: Drawing = Drawing.OverLiveImage,
    /** Null analyzes every image it has time for. */
    val imagesPerSecond: Int? = null,
    /** False only shows the camera: what the rest costs is measured against it. */
    val analyzes: Boolean = true,
    /** False turns off the image of the screen, which does not exist while the screen is off. */
    val shows: Boolean = true,
    val sendsVideo: Boolean = false,
) {
    val label: String
        get() = listOfNotNull(
            if (analyzes) processor.name else "CameraOnly",
            "${resolution.long}x${resolution.short}",
            "noGestures".takeIf { !gestures },
            "matched".takeIf { drawing == Drawing.OverAnalyzedImage },
            imagesPerSecond?.let { "${it}ips" },
            "video".takeIf { sendsVideo },
        ).joinToString("-")
}
