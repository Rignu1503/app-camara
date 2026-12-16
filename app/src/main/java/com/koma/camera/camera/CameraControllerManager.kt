package com.koma.camera.camera

import android.content.Context
import android.net.Uri
import android.os.Looper
import android.util.Rational
import android.view.Surface
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.ViewPort
import androidx.camera.core.ZoomState
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import com.google.common.util.concurrent.ListenableFuture
import com.koma.camera.data.AspectRatioMode
import com.koma.camera.data.CaptureQualityMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executor
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

enum class CameraExtensionMode(val label: String) {
    NONE("Auto"),
    HDR("HDR"),
    NIGHT("Noche")
}

enum class FlashState(val label: String) {
    OFF("Flash desactivado"),
    AUTO("Flash automático"),
    ON("Flash activado")
}

data class CameraHardwareState(
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val minZoomRatio: Float = 1.0f,
    val maxZoomRatio: Float = 4.0f,
    val currentZoomRatio: Float = 1.0f,
    val availableZoomStops: List<Float> = listOf(1.0f, 2.0f, 3.0f, 4.0f),
    val exposureRange: IntRange = 0..0,
    val exposureIndex: Int = 0,
    val exposureStepEv: Float = 0f,
    val isHdrAvailable: Boolean = false,
    val isNightAvailable: Boolean = false,
    val activeExtension: CameraExtensionMode = CameraExtensionMode.NONE,
    val flashState: FlashState = FlashState.OFF,
    val hasFlashUnit: Boolean = false,
    val isBinding: Boolean = false,
    val errorMessage: String? = null
)

class CameraControllerManager(private val context: Context) {

    private val _hardwareState = MutableStateFlow(CameraHardwareState())
    val hardwareState: StateFlow<CameraHardwareState> = _hardwareState.asStateFlow()

    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)

    private var cameraProvider: ProcessCameraProvider? = null
    private var extensionsManager: ExtensionsManager? = null
    private var camera: Camera? = null
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null

    private var observedZoomCameraInfo: CameraInfo? = null
    private var zoomStateObserver: Observer<ZoomState>? = null

    suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: Int,
        aspectRatio: AspectRatioMode,
        requestedExtension: CameraExtensionMode,
        captureQualityMode: CaptureQualityMode,
        flashState: FlashState
    ) = withContext(Dispatchers.Main.immediate) {
        _hardwareState.update {
            it.copy(
                lensFacing = lensFacing,
                isBinding = true,
                errorMessage = null
            )
        }

        try {
            val provider = cameraProvider ?: ProcessCameraProvider.getInstance(context)
                .awaitOnExecutor(mainExecutor)
                .also { cameraProvider = it }

            val extManager = extensionsManager ?: try {
                ExtensionsManager.getInstanceAsync(context, provider)
                    .awaitOnExecutor(mainExecutor)
                    .also { extensionsManager = it }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                null
            }

            val baseSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            val isHdrAvailable = extManager?.isExtensionAvailable(baseSelector, ExtensionMode.HDR) == true
            val isNightAvailable = extManager?.isExtensionAvailable(baseSelector, ExtensionMode.NIGHT) == true

            var effectiveExtension = when (requestedExtension) {
                CameraExtensionMode.HDR -> if (isHdrAvailable) CameraExtensionMode.HDR else CameraExtensionMode.NONE
                CameraExtensionMode.NIGHT -> if (isNightAvailable) CameraExtensionMode.NIGHT else CameraExtensionMode.NONE
                CameraExtensionMode.NONE -> CameraExtensionMode.NONE
            }

            val selectedCameraSelector = if (extManager != null && effectiveExtension != CameraExtensionMode.NONE) {
                val cameraXExtensionMode = when (effectiveExtension) {
                    CameraExtensionMode.HDR -> ExtensionMode.HDR
                    CameraExtensionMode.NIGHT -> ExtensionMode.NIGHT
                    CameraExtensionMode.NONE -> ExtensionMode.NONE
                }
                try {
                    extManager.getExtensionEnabledCameraSelector(baseSelector, cameraXExtensionMode)
                } catch (_: Throwable) {
                    effectiveExtension = CameraExtensionMode.NONE
                    baseSelector
                }
            } else {
                baseSelector
            }

            val targetRotation = previewView.display?.rotation ?: Surface.ROTATION_0
            val resolutionSelector = buildResolutionSelector(aspectRatio)

            val previewUseCase = Preview.Builder()
                .setResolutionSelector(resolutionSelector)
                .setTargetRotation(targetRotation)
                .build()
                .apply {
                    surfaceProvider = previewView.surfaceProvider
                }

            val captureMode = when (captureQualityMode) {
                CaptureQualityMode.MAX_QUALITY -> ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
                CaptureQualityMode.FAST -> ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
            }

            val imageCaptureUseCase = ImageCapture.Builder()
                .setCaptureMode(captureMode)
                .setResolutionSelector(resolutionSelector)
                .setJpegQuality(JPEG_QUALITY)
                .setFlashMode(flashState.toCameraXFlashMode())
                .setTargetRotation(targetRotation)
                .build()

            val viewPort = ViewPort.Builder(
                Rational(aspectRatio.portraitRationalWidth, aspectRatio.portraitRationalHeight),
                targetRotation
            )
                .setScaleType(ViewPort.FILL_CENTER)
                .build()

            val useCaseGroup = UseCaseGroup.Builder()
                .setViewPort(viewPort)
                .addUseCase(previewUseCase)
                .addUseCase(imageCaptureUseCase)
                .build()

            detachZoomObserver()
            camera = null
            preview = null
            imageCapture = null
            provider.unbindAll()

            val boundCamera = try {
                provider.bindToLifecycle(lifecycleOwner, selectedCameraSelector, useCaseGroup)
            } catch (e: CancellationException) {
                throw e
            } catch (extensionError: Throwable) {
                if (effectiveExtension != CameraExtensionMode.NONE) {
                    provider.unbindAll()
                    effectiveExtension = CameraExtensionMode.NONE
                    provider.bindToLifecycle(lifecycleOwner, baseSelector, useCaseGroup)
                } else {
                    throw extensionError
                }
            }

            camera = boundCamera
            preview = previewUseCase
            imageCapture = imageCaptureUseCase

            val cameraInfo = boundCamera.cameraInfo
            val hasFlashUnit = cameraInfo.hasFlashUnit()
            val effectiveFlashState = if (hasFlashUnit) flashState else FlashState.OFF
            imageCaptureUseCase.flashMode = effectiveFlashState.toCameraXFlashMode()

            val exposureState = cameraInfo.exposureState
            val exposureRange = if (exposureState.isExposureCompensationSupported) {
                exposureState.exposureCompensationRange.lower..exposureState.exposureCompensationRange.upper
            } else {
                0..0
            }
            val exposureIndex = if (exposureState.isExposureCompensationSupported) {
                exposureState.exposureCompensationIndex.coerceIn(exposureRange.first, exposureRange.last)
            } else {
                0
            }
            val exposureStepEv = if (exposureState.isExposureCompensationSupported) {
                exposureState.exposureCompensationStep.toFloat()
            } else {
                0f
            }

            val initialZoom = cameraInfo.zoomState.value
            val minZoom = initialZoom?.minZoomRatio ?: 1.0f
            val maxZoom = initialZoom?.maxZoomRatio ?: 4.0f
            val currentZoom = initialZoom?.zoomRatio ?: 1.0f
            val zoomStops = computeAvailableZoomStops(minZoom, maxZoom)

            _hardwareState.value = CameraHardwareState(
                lensFacing = lensFacing,
                minZoomRatio = minZoom,
                maxZoomRatio = maxZoom,
                currentZoomRatio = currentZoom,
                availableZoomStops = zoomStops,
                exposureRange = exposureRange,
                exposureIndex = exposureIndex,
                exposureStepEv = exposureStepEv,
                isHdrAvailable = isHdrAvailable,
                isNightAvailable = isNightAvailable,
                activeExtension = effectiveExtension,
                flashState = effectiveFlashState,
                hasFlashUnit = hasFlashUnit,
                isBinding = false,
                errorMessage = null
            )

            attachZoomObserver(cameraInfo)
        } catch (e: CancellationException) {
            _hardwareState.update { it.copy(isBinding = false) }
            throw e
        } catch (t: Throwable) {
            _hardwareState.update {
                it.copy(
                    isBinding = false,
                    errorMessage = t.localizedMessage ?: "No se pudo inicializar la cámara."
                )
            }
        }
    }

    fun setZoomRatio(ratio: Float) {
        if (!ratio.isFinite()) return
        val activeCamera = camera ?: return
        val zoomState = activeCamera.cameraInfo.zoomState.value
        val minZoom = zoomState?.minZoomRatio ?: _hardwareState.value.minZoomRatio
        val maxZoom = zoomState?.maxZoomRatio ?: _hardwareState.value.maxZoomRatio
        val targetZoom = ratio.coerceIn(minZoom, maxZoom)
        consumeFutureSafely(activeCamera.cameraControl.setZoomRatio(targetZoom))
    }

    fun scaleZoomBy(scaleFactor: Float) {
        if (!scaleFactor.isFinite() || scaleFactor <= 0f) return
        val activeCamera = camera ?: return
        val currentZoom = activeCamera.cameraInfo.zoomState.value?.zoomRatio
            ?: _hardwareState.value.currentZoomRatio
        setZoomRatio(currentZoom * scaleFactor)
    }

    fun tapToFocus(previewView: PreviewView, x: Float, y: Float) {
        val activeCamera = camera ?: return
        if (previewView.width <= 0 || previewView.height <= 0) return

        val meteringPoint = previewView.meteringPointFactory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(
            meteringPoint,
            FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
        )
            .setAutoCancelDuration(FOCUS_AUTO_CANCEL_SECONDS, TimeUnit.SECONDS)
            .build()

        if (!activeCamera.cameraInfo.isFocusMeteringSupported(action)) {
            return
        }

        consumeFutureSafely(activeCamera.cameraControl.startFocusAndMetering(action))
    }

    fun setExposureIndex(index: Int) {
        val activeCamera = camera ?: return
        val exposureState = activeCamera.cameraInfo.exposureState
        if (!exposureState.isExposureCompensationSupported) return

        val range = exposureState.exposureCompensationRange
        val clampedIndex = index.coerceIn(range.lower, range.upper)
        _hardwareState.update { it.copy(exposureIndex = clampedIndex) }
        consumeFutureSafely(activeCamera.cameraControl.setExposureCompensationIndex(clampedIndex))
    }

    fun setFlashState(state: FlashState) {
        val effectiveState = if (_hardwareState.value.hasFlashUnit) state else FlashState.OFF
        imageCapture?.flashMode = effectiveState.toCameraXFlashMode()
        _hardwareState.update { it.copy(flashState = effectiveState) }
    }

    fun updateTargetRotation(surfaceRotation: Int) {
        if (surfaceRotation !in Surface.ROTATION_0..Surface.ROTATION_270) return
        imageCapture?.targetRotation = surfaceRotation
    }

    fun clearError() {
        _hardwareState.update { it.copy(errorMessage = null) }
    }

    suspend fun capturePhoto(): Result<Uri> {
        val capture = imageCapture
            ?: return Result.failure(IllegalStateException("La cámara aún no está lista para capturar."))

        val outputOptions = try {
            MediaStoreSaver.createOutputOptions(context)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            return Result.failure(t)
        }

        return suspendCancellableCoroutine { continuation ->
            try {
                capture.takePicture(
                    outputOptions,
                    Dispatchers.IO.asExecutor(),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            if (!continuation.isActive) return
                            val savedUri = outputFileResults.savedUri
                            if (savedUri != null) {
                                continuation.resume(Result.success(savedUri))
                            } else {
                                continuation.resume(
                                    Result.failure(
                                        IllegalStateException("No se pudo obtener la URI de la imagen guardada.")
                                    )
                                )
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            if (!continuation.isActive) return
                            continuation.resume(Result.failure(exception))
                        }
                    }
                )
            } catch (t: Throwable) {
                if (continuation.isActive) {
                    continuation.resume(Result.failure(t))
                }
            }
        }
    }

    fun release() {
        val cleanup = {
            detachZoomObserver()
            cameraProvider?.unbindAll()
            camera = null
            preview = null
            imageCapture = null
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cleanup()
        } else {
            mainExecutor.execute(cleanup)
        }
    }

    private fun attachZoomObserver(cameraInfo: CameraInfo) {
        detachZoomObserver()
        val observer = Observer<ZoomState> { state ->
            val stops = computeAvailableZoomStops(state.minZoomRatio, state.maxZoomRatio)
            _hardwareState.update { current ->
                current.copy(
                    minZoomRatio = state.minZoomRatio,
                    maxZoomRatio = state.maxZoomRatio,
                    currentZoomRatio = state.zoomRatio,
                    availableZoomStops = stops
                )
            }
        }
        observedZoomCameraInfo = cameraInfo
        zoomStateObserver = observer
        cameraInfo.zoomState.observeForever(observer)
    }

    private fun detachZoomObserver() {
        val info = observedZoomCameraInfo
        val observer = zoomStateObserver
        if (info != null && observer != null) {
            info.zoomState.removeObserver(observer)
        }
        observedZoomCameraInfo = null
        zoomStateObserver = null
    }

    private fun buildResolutionSelector(aspectRatio: AspectRatioMode): ResolutionSelector {
        val aspectRatioStrategy = when (aspectRatio) {
            AspectRatioMode.RATIO_4_3, AspectRatioMode.RATIO_1_1 ->
                AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
            AspectRatioMode.RATIO_16_9 ->
                AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
        }
        return ResolutionSelector.Builder()
            .setAspectRatioStrategy(aspectRatioStrategy)
            .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
            .build()
    }

    private fun computeAvailableZoomStops(minZoomRatio: Float, maxZoomRatio: Float): List<Float> {
        val filtered = BASE_ZOOM_STOPS.filter { stop ->
            if (stop < 1.0f) {
                minZoomRatio <= ULTRAWIDE_THRESHOLD && stop <= maxZoomRatio + ZOOM_UPPER_TOLERANCE
            } else {
                stop >= minZoomRatio - ZOOM_UPPER_TOLERANCE && stop <= maxZoomRatio + ZOOM_UPPER_TOLERANCE
            }
        }
        return if (filtered.isNotEmpty()) filtered else listOf(1.0f)
    }

    private fun FlashState.toCameraXFlashMode(): Int = when (this) {
        FlashState.OFF -> ImageCapture.FLASH_MODE_OFF
        FlashState.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashState.ON -> ImageCapture.FLASH_MODE_ON
    }

    private fun <T> consumeFutureSafely(future: ListenableFuture<T>) {
        future.addListener(
            {
                try {
                    future.get()
                } catch (_: Throwable) {
                    // Safely ignore OperationCanceledException or transient hardware cancellations
                }
            },
            mainExecutor
        )
    }

    private suspend fun <T> ListenableFuture<T>.awaitOnExecutor(executor: Executor): T =
        suspendCancellableCoroutine { continuation ->
            addListener(
                {
                    if (isCancelled) {
                        if (continuation.isActive) {
                            continuation.cancel()
                        }
                        return@addListener
                    }
                    try {
                        val result = get()
                        if (continuation.isActive) {
                            continuation.resume(result)
                        }
                    } catch (e: ExecutionException) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(e.cause ?: e)
                        }
                    } catch (t: Throwable) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(t)
                        }
                    }
                },
                executor
            )
        }

    companion object {
        private val BASE_ZOOM_STOPS = listOf(0.5f, 1.0f, 2.0f, 3.0f, 4.0f)
        private const val ULTRAWIDE_THRESHOLD = 0.58f
        private const val ZOOM_UPPER_TOLERANCE = 0.05f
        private const val JPEG_QUALITY = 95
        private const val FOCUS_AUTO_CANCEL_SECONDS = 3L
    }
}
