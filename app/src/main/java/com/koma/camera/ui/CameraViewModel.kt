package com.koma.camera.ui

import android.app.Application
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.koma.camera.camera.CameraControllerManager
import com.koma.camera.camera.CameraExtensionMode
import com.koma.camera.camera.CameraHardwareState
import com.koma.camera.camera.FlashState
import com.koma.camera.camera.MediaStoreSaver
import com.koma.camera.data.AspectRatioMode
import com.koma.camera.data.CaptureQualityMode
import com.koma.camera.data.PresetCatalog
import com.koma.camera.data.UserPreferences
import com.koma.camera.data.UserPreferencesRepository
import com.koma.camera.domain.model.CompositionPreset
import com.koma.camera.domain.model.PresetCategory
import com.koma.camera.sensor.GyroLevelSensor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CameraUiState(
    val preferences: UserPreferences = UserPreferences(),
    val activeCategory: PresetCategory = PresetCategory.FOOD_CAFE,
    val activePreset: CompositionPreset = PresetCatalog.defaultPreset,
    val visiblePresets: List<CompositionPreset> = PresetCatalog.presetsFor(
        PresetCategory.FOOD_CAFE,
        emptySet()
    ),
    val hardwareState: CameraHardwareState = CameraHardwareState(),
    val requestedExtension: CameraExtensionMode = CameraExtensionMode.NONE,
    val extensionRequestToken: Long = 0L,
    val flashState: FlashState = FlashState.OFF,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val latestPhotoUri: Uri? = null,
    val isCapturing: Boolean = false,
    val showCaptureFlash: Boolean = false,
    val showTipSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showFocusReticle: Boolean = false,
    val focusNormalized: Offset = Offset(0.5f, 0.5f),
    val focusTriggerToken: Long = 0L,
    val isDraggingExposure: Boolean = false,
    val errorMessage: String? = null
)

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application)
    val gyroSensor = GyroLevelSensor(application)
    private val cameraControllerManager = CameraControllerManager(application)

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var initializedFromPreferences = false
    private var userOverrodePresetBeforePrefsLoaded = false
    private var bindJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                val isInitialSync = !initializedFromPreferences
                _uiState.update { current ->
                    val shouldApplyPersistedPreset =
                        isInitialSync && !userOverrodePresetBeforePrefsLoaded
                    val resolvedPreset = if (shouldApplyPersistedPreset) {
                        PresetCatalog.findById(prefs.lastSelectedPresetId)
                            ?: PresetCatalog.defaultPreset
                    } else {
                        current.activePreset
                    }
                    val resolvedCategory = if (shouldApplyPersistedPreset) {
                        resolvedPreset.category
                    } else {
                        current.activeCategory
                    }
                    current.copy(
                        preferences = prefs,
                        activeCategory = resolvedCategory,
                        activePreset = resolvedPreset,
                        visiblePresets = PresetCatalog.presetsFor(
                            resolvedCategory,
                            prefs.favoritePresetIds
                        )
                    )
                }
                if (isInitialSync) {
                    initializedFromPreferences = true
                }
            }
        }

        viewModelScope.launch {
            cameraControllerManager.hardwareState.collect { hardware ->
                _uiState.update { current ->
                    val syncedFlash = if (!hardware.hasFlashUnit) {
                        FlashState.OFF
                    } else {
                        hardware.flashState
                    }
                    val nextErrorMessage = if (
                        hardware.errorMessage != null &&
                        hardware.errorMessage != current.hardwareState.errorMessage
                    ) {
                        hardware.errorMessage
                    } else {
                        current.errorMessage
                    }
                    current.copy(
                        hardwareState = hardware,
                        flashState = syncedFlash,
                        errorMessage = nextErrorMessage
                    )
                }
            }
        }

        refreshLatestPhoto()
    }

    fun refreshLatestPhoto() {
        viewModelScope.launch {
            val uri = runCatching {
                MediaStoreSaver.queryLatestKomaPhotoUri(getApplication())
            }.getOrNull()
            _uiState.update { it.copy(latestPhotoUri = uri) }
        }
    }

    fun bindCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        bindJob?.cancel()
        val snapshot = _uiState.value
        bindJob = viewModelScope.launch {
            cameraControllerManager.bindCamera(
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                lensFacing = snapshot.lensFacing,
                aspectRatio = snapshot.preferences.aspectRatio,
                requestedExtension = snapshot.requestedExtension,
                captureQualityMode = snapshot.preferences.captureQualityMode,
                flashState = snapshot.flashState
            )
            val hardware = cameraControllerManager.hardwareState.value
            if (hardware.errorMessage == null &&
                hardware.activeExtension != snapshot.requestedExtension
            ) {
                _uiState.update { current ->
                    if (current.extensionRequestToken == snapshot.extensionRequestToken &&
                        current.requestedExtension == snapshot.requestedExtension
                    ) {
                        current.copy(requestedExtension = hardware.activeExtension)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun selectCategory(category: PresetCategory) {
        userOverrodePresetBeforePrefsLoaded = true
        var changedPresetId: String? = null
        _uiState.update { current ->
            changedPresetId = null
            val presets = PresetCatalog.presetsFor(category, current.preferences.favoritePresetIds)
            val nextPreset = if (presets.any { it.id == current.activePreset.id }) {
                current.activePreset
            } else {
                presets.firstOrNull() ?: current.activePreset
            }
            if (nextPreset.id != current.activePreset.id) {
                changedPresetId = nextPreset.id
            }
            current.copy(
                activeCategory = category,
                visiblePresets = presets,
                activePreset = nextPreset
            )
        }
        changedPresetId?.let { nextPresetId ->
            viewModelScope.launch {
                preferencesRepository.setLastSelectedPresetId(nextPresetId)
            }
        }
    }

    fun selectPreset(preset: CompositionPreset) {
        userOverrodePresetBeforePrefsLoaded = true
        _uiState.update { it.copy(activePreset = preset) }
        viewModelScope.launch {
            preferencesRepository.setLastSelectedPresetId(preset.id)
        }
    }

    fun toggleFavoriteActivePreset() {
        val presetId = _uiState.value.activePreset.id
        viewModelScope.launch {
            preferencesRepository.toggleFavorite(presetId)
        }
    }

    fun stepGuideOpacity(delta: Float) {
        val current = _uiState.value.preferences.guideOpacity
        val snapped = (((current + delta) * 10f).roundToInt() / 10f).coerceIn(0.1f, 1.0f)
        viewModelScope.launch {
            preferencesRepository.setGuideOpacity(snapped)
        }
    }

    fun toggleShowGrid3x3() {
        val next = !_uiState.value.preferences.showGrid3x3
        setShowGrid3x3(next)
    }

    fun setShowGrid3x3(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowGrid3x3(enabled)
        }
    }

    fun toggleLeveler() {
        val next = !_uiState.value.preferences.levelerEnabled
        setLevelerEnabled(next)
    }

    fun setLevelerEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLevelerEnabled(enabled)
        }
    }

    fun setCaptureQualityMode(mode: CaptureQualityMode) {
        viewModelScope.launch {
            preferencesRepository.setCaptureQualityMode(mode)
        }
    }

    fun setVolumeShutterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setVolumeShutterEnabled(enabled)
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHapticFeedbackEnabled(enabled)
        }
    }

    fun cycleAspectRatio() {
        val entries = AspectRatioMode.entries
        val currentIndex = entries.indexOf(_uiState.value.preferences.aspectRatio)
        val next = entries[(currentIndex + 1) % entries.size]
        setAspectRatio(next)
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _uiState.update { it.copy(showFocusReticle = false) }
        viewModelScope.launch {
            preferencesRepository.setAspectRatio(mode)
        }
    }

    fun cycleFlashState() {
        val hardware = _uiState.value.hardwareState
        if (!hardware.hasFlashUnit) return
        val entries = FlashState.entries
        val currentIndex = entries.indexOf(_uiState.value.flashState)
        val next = entries[(currentIndex + 1) % entries.size]
        _uiState.update { it.copy(flashState = next) }
        cameraControllerManager.setFlashState(next)
    }

    fun cycleExtensionMode() {
        val hardware = _uiState.value.hardwareState
        val available = buildList {
            add(CameraExtensionMode.NONE)
            if (hardware.isHdrAvailable) add(CameraExtensionMode.HDR)
            if (hardware.isNightAvailable) add(CameraExtensionMode.NIGHT)
        }
        if (available.size <= 1) return
        val currentIndex = available.indexOf(hardware.activeExtension).coerceAtLeast(0)
        val next = available[(currentIndex + 1) % available.size]
        _uiState.update { current ->
            current.copy(
                requestedExtension = next,
                extensionRequestToken = current.extensionRequestToken + 1L
            )
        }
    }

    fun switchCameraLens() {
        _uiState.update { current ->
            val nextLens = if (current.lensFacing == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }
            current.copy(
                lensFacing = nextLens,
                requestedExtension = CameraExtensionMode.NONE,
                showFocusReticle = false
            )
        }
    }

    fun selectZoomStop(stop: Float) {
        val hardware = _uiState.value.hardwareState
        val target = stop.coerceIn(hardware.minZoomRatio, hardware.maxZoomRatio)
        cameraControllerManager.setZoomRatio(target)
    }

    fun onPinchZoom(scaleFactor: Float) {
        cameraControllerManager.scaleZoomBy(scaleFactor)
    }

    fun onTapToFocus(previewView: PreviewView, x: Float, y: Float, width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        val normX = (x / width).coerceIn(0f, 1f)
        val normY = (y / height).coerceIn(0f, 1f)
        cameraControllerManager.tapToFocus(previewView, x, y)
        _uiState.update { current ->
            current.copy(
                showFocusReticle = true,
                focusNormalized = Offset(normX, normY),
                focusTriggerToken = current.focusTriggerToken + 1L
            )
        }
    }

    fun onExposureIndexChanged(index: Int) {
        cameraControllerManager.setExposureIndex(index)
    }

    fun onExposureDragStart() {
        _uiState.update { it.copy(isDraggingExposure = true) }
    }

    fun onExposureDragEnd() {
        _uiState.update { current ->
            current.copy(
                isDraggingExposure = false,
                focusTriggerToken = current.focusTriggerToken + 1L
            )
        }
    }

    fun hideFocusReticle() {
        _uiState.update { it.copy(showFocusReticle = false) }
    }

    fun updateTargetRotation(surfaceRotation: Int) {
        cameraControllerManager.updateTargetRotation(surfaceRotation)
    }

    fun openTipSheet() {
        _uiState.update { it.copy(showTipSheet = true) }
    }

    fun dismissTipSheet() {
        _uiState.update { it.copy(showTipSheet = false) }
    }

    fun openSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun dismissSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
        cameraControllerManager.clearError()
    }

    fun isVolumeShutterEnabled(): Boolean = _uiState.value.preferences.volumeShutterEnabled

    fun onVolumeShutterPressed() {
        val state = _uiState.value
        if (!state.preferences.volumeShutterEnabled ||
            state.isCapturing ||
            state.showTipSheet ||
            state.showSettingsSheet
        ) {
            return
        }
        capturePhoto()
    }

    fun capturePhoto() {
        if (_uiState.value.isCapturing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true, showCaptureFlash = true, errorMessage = null) }
            launch {
                delay(120L)
                _uiState.update { it.copy(showCaptureFlash = false) }
            }
            try {
                val result = cameraControllerManager.capturePhoto()
                result.onSuccess { savedUri ->
                    _uiState.update { it.copy(latestPhotoUri = savedUri) }
                }.onFailure {
                    _uiState.update {
                        it.copy(errorMessage = "No se pudo guardar la foto en la galería")
                    }
                }
            } finally {
                _uiState.update { it.copy(isCapturing = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        bindJob?.cancel()
        cameraControllerManager.release()
    }
}
