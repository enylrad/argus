package es.enylrad.argus.trial

import android.content.Context
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.TotalCaptureResult
import android.util.Size
import android.view.Surface
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.camera2.interop.camera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SessionConfig
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import java.util.concurrent.Executor

/** The front camera, on from [start] to [stop] whatever happens to the screen, as the session will have it. */
class FaceCamera(private val context: Context) : LifecycleOwner {
    private val state = LifecycleRegistry(this).apply { currentState = Lifecycle.State.CREATED }
    override val lifecycle: Lifecycle get() = state

    @OptIn(ExperimentalCamera2Interop::class)
    suspend fun start(
        setup: Setup,
        screen: SurfaceTexture?,
        analysisThread: Executor,
        analyzer: ImageAnalysis.Analyzer,
        onCapture: (TotalCaptureResult) -> Unit,
    ) {
        val uses = listOfNotNull<UseCase>(
            screen?.let(::preview),
            if (setup.analyzes) analysis(setup).apply { setAnalyzer(analysisThread, analyzer) } else null,
        )
        val session = SessionConfig.Builder(uses)
            .camera2Interop { setRepeatingCaptureCallback(Runnable::run, callbackFor(onCapture)) }
            .build()
        val camera = ProcessCameraProvider.awaitInstance(context)
        camera.unbindAll()
        camera.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, session)
        state.currentState = Lifecycle.State.RESUMED
    }

    suspend fun stop() {
        ProcessCameraProvider.awaitInstance(context).unbindAll()
        state.currentState = Lifecycle.State.CREATED
    }

    private fun preview(screen: SurfaceTexture): Preview =
        Preview.Builder().setResolutionSelector(sizeOf(Resolution.Medium)).build().apply {
            setSurfaceProvider { request ->
                screen.setDefaultBufferSize(request.resolution.width, request.resolution.height)
                val surface = Surface(screen)
                request.provideSurface(surface, Runnable::run) { surface.release() }
            }
        }

    private fun analysis(setup: Setup): ImageAnalysis = ImageAnalysis.Builder()
        .setResolutionSelector(sizeOf(setup.resolution))
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
        .setOutputImageRotationEnabled(true)
        .setTargetRotation(Surface.ROTATION_0)
        .build()
}

private fun sizeOf(resolution: Resolution) = ResolutionSelector.Builder()
    .setAspectRatioStrategy(AspectRatioStrategy(AspectRatio.RATIO_4_3, AspectRatioStrategy.FALLBACK_RULE_AUTO))
    .setResolutionStrategy(
        ResolutionStrategy(
            Size(resolution.long, resolution.short),
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
        ),
    )
    .build()

private fun callbackFor(onCapture: (TotalCaptureResult) -> Unit) = object : CameraCaptureSession.CaptureCallback() {
    override fun onCaptureCompleted(
        session: CameraCaptureSession,
        request: CaptureRequest,
        result: TotalCaptureResult,
    ) = onCapture(result)
}
