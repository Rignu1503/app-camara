package com.koma.camera.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.koma.camera.camera.CameraExtensionMode
import com.koma.camera.camera.FlashState
import com.koma.camera.data.AspectRatioMode
import com.koma.camera.domain.model.PresetCategory
import com.koma.camera.sensor.GyroLevelMath
import com.koma.camera.sensor.LevelMode
import com.koma.camera.sensor.LevelReading
import com.koma.camera.ui.components.ApertureShutterButton
import com.koma.camera.ui.components.CompositionOverlayCanvas
import com.koma.camera.ui.components.KomaApertureMark
import com.koma.camera.ui.components.PresetCarouselDeck
import com.koma.camera.ui.components.PresetTipSheet
import com.koma.camera.ui.components.SettingsSheet
import com.koma.camera.ui.theme.AccentChampagne
import com.koma.camera.ui.theme.AccentSage
import com.koma.camera.ui.theme.CanvasOled
import com.koma.camera.ui.theme.DeckScrim16x9
import com.koma.camera.ui.theme.HairlineBorder
import com.koma.camera.ui.theme.ScrimFloating
import com.koma.camera.ui.theme.SurfacePill
import com.koma.camera.ui.theme.SurfaceThumbnail
import com.koma.camera.ui.theme.TabularNumberStyle
import com.koma.camera.ui.theme.TextMuted
import com.koma.camera.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CameraScreen(
    viewModel: CameraViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedPermissionOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        hasRequestedPermissionOnce = true
    }

    // Collect gyro readings strictly when levelerEnabled && RESUMED
    val levelerActive = hasCameraPermission && uiState.preferences.levelerEnabled
    val rawLevelReading by remember(levelerActive, viewModel.gyroSensor) {
        if (levelerActive) {
            viewModel.gyroSensor.observeReadings()
        } else {
            flowOf<LevelReading?>(null)
        }
    }.collectAsStateWithLifecycle(
        initialValue = null,
        minActiveState = Lifecycle.State.RESUMED
    )
    val levelReading = rawLevelReading ?: LevelReading()

    // Track previousLocked reset on leveler toggle or ON_RESUME
    var previousLocked by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(levelerActive) {
        previousLocked = null
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                previousLocked = null
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                viewModel.refreshLatestPhoto()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(levelerActive, rawLevelReading, uiState.preferences.hapticFeedbackEnabled) {
        val sample = rawLevelReading ?: return@LaunchedEffect
        if (!levelerActive) {
            previousLocked = null
            return@LaunchedEffect
        }
        val prev = previousLocked
        val current = sample.isLocked
        if (prev == false && current && uiState.preferences.hapticFeedbackEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        previousLocked = current
        viewModel.updateTargetRotation(
            GyroLevelMath.exifDegreesToSurfaceRotation(sample.exifRotationDegrees)
        )
    }

    // Tap-to-focus auto-hide timer paused during exposure slider drag
    LaunchedEffect(uiState.showFocusReticle, uiState.focusTriggerToken, uiState.isDraggingExposure) {
        if (uiState.showFocusReticle && !uiState.isDraggingExposure) {
            delay(3000L)
            viewModel.hideFocusReticle()
        }
    }

    if (!hasCameraPermission) {
        PermissionGateScreen(
            showSettingsFallback = hasRequestedPermissionOnce,
            onRequestPermission = {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onOpenSettings = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                runCatching { context.startActivity(intent) }
            }
        )
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(
        hasCameraPermission,
        uiState.lensFacing,
        uiState.preferences.aspectRatio,
        uiState.extensionRequestToken,
        uiState.preferences.captureQualityMode
    ) {
        viewModel.bindCamera(lifecycleOwner, previewView)
    }

    val aspectRatio = uiState.preferences.aspectRatio
    val is16x9 = aspectRatio == AspectRatioMode.RATIO_16_9
    val density = LocalDensity.current
    var viewfinderBottomInRootPx by remember { mutableFloatStateOf(0f) }
    var deckTopInRootPx by remember { mutableFloatStateOf(0f) }

    // Measure actual overlap between the viewfinder bottom and BottomControlDeck top across all
    // aspect ratios (4:3, 1:1, 16:9) so 3-button nav or zoomed DPI never clips ZoomPillBar/Heart.
    val overlapPx = if (viewfinderBottomInRootPx > 0f && deckTopInRootPx > 0f) {
        (viewfinderBottomInRootPx - deckTopInRootPx).roundToInt().coerceAtLeast(0)
    } else {
        0
    }
    val viewfinderBottomControlPadding: Dp = with(density) { overlapPx.toDp() } + 12.dp
    val useTranslucentScrim = is16x9 || overlapPx > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasOled)
    ) {
        // 1. Viewfinder Container
        val viewfinderModifier = if (is16x9) {
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .aspectRatio(aspectRatio.portraitRatioFloat)
        } else {
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .fillMaxWidth()
                .aspectRatio(aspectRatio.portraitRatioFloat)
        }

        Box(
            modifier = viewfinderModifier
                .clip(RoundedCornerShape(if (is16x9) 0.dp else 4.dp))
                .onGloballyPositioned { coordinates ->
                    viewfinderBottomInRootPx = coordinates.positionInRoot().y + coordinates.size.height
                }
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Pinch-to-zoom & Tap-to-focus gesture layer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(previewView) {
                        detectTapGestures { offset ->
                            viewModel.onTapToFocus(
                                previewView = previewView,
                                x = offset.x,
                                y = offset.y,
                                width = size.width.toFloat(),
                                height = size.height.toFloat()
                            )
                        }
                    }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount >= 2) {
                                    val zoomChange = event.calculateZoom()
                                    if (zoomChange != 1f) {
                                        viewModel.onPinchZoom(zoomChange)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
            )

            // Composition Guides, 3x3 Grid, Gyro Leveler, Focus Reticle + Exposure Slider
            CompositionOverlayCanvas(
                preset = uiState.activePreset,
                guideOpacity = uiState.preferences.guideOpacity,
                showGrid3x3 = uiState.preferences.showGrid3x3,
                levelerEnabled = uiState.preferences.levelerEnabled,
                levelReading = levelReading,
                showFocusReticle = uiState.showFocusReticle,
                focusNormalized = uiState.focusNormalized,
                exposureRange = uiState.hardwareState.exposureRange,
                exposureIndex = uiState.hardwareState.exposureIndex,
                exposureStepEv = uiState.hardwareState.exposureStepEv,
                onExposureIndexChanged = viewModel::onExposureIndexChanged,
                onExposureDragStart = viewModel::onExposureDragStart,
                onExposureDragEnd = viewModel::onExposureDragEnd
            )

            // Right middle (i) preset tip button
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ScrimFloating)
                    .border(1.dp, HairlineBorder, CircleShape)
                    .clickable(onClick = viewModel::openTipSheet),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Consejos de composición",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Bottom-center Zoom Pill Bar
            ZoomPillBar(
                availableStops = uiState.hardwareState.availableZoomStops,
                currentZoomRatio = uiState.hardwareState.currentZoomRatio,
                onSelectStop = viewModel::selectZoomStop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = viewfinderBottomControlPadding)
            )

            // Bottom-right Favorite Heart Toggle
            val isFavorite = uiState.activePreset.id in uiState.preferences.favoritePresetIds
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = viewfinderBottomControlPadding)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ScrimFloating)
                    .border(
                        width = 1.dp,
                        color = if (isFavorite) AccentSage.copy(alpha = 0.65f) else HairlineBorder,
                        shape = CircleShape
                    )
                    .clickable(onClick = viewModel::toggleFavoriteActivePreset),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                    tint = if (isFavorite) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // 120ms Capture Flash Overlay
            AnimatedVisibility(
                visible = uiState.showCaptureFlash,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.34f))
                )
            }
        }

        // 2. Top Floating Bar (always clears punch-hole cutout via statusBarsPadding)
        TopFloatingBar(
            flashState = uiState.flashState,
            hasFlashUnit = uiState.hardwareState.hasFlashUnit,
            activeExtension = uiState.hardwareState.activeExtension,
            isExtensionSupported = uiState.hardwareState.isHdrAvailable || uiState.hardwareState.isNightAvailable,
            aspectRatio = aspectRatio,
            onFlashClick = viewModel::cycleFlashState,
            onExtensionClick = viewModel::cycleExtensionMode,
            onAspectRatioClick = viewModel::cycleAspectRatio,
            onSwitchCameraClick = viewModel::switchCameraLens,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )

        // 3. Bottom Control Deck
        BottomControlDeck(
            uiState = uiState,
            levelReading = levelReading,
            useTranslucentScrim = useTranslucentScrim,
            onCategorySelected = viewModel::selectCategory,
            onPresetSelected = viewModel::selectPreset,
            onToggleLeveler = viewModel::toggleLeveler,
            onStepOpacity = viewModel::stepGuideOpacity,
            onGalleryClick = { openGallery(context, uiState.latestPhotoUri) },
            onShutterClick = viewModel::capturePhoto,
            onToggleGrid = viewModel::toggleShowGrid3x3,
            onSettingsClick = viewModel::openSettingsSheet,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onGloballyPositioned { coordinates ->
                    deckTopInRootPx = coordinates.positionInRoot().y
                }
        )

        // Transient Camera Error Banner
        uiState.errorMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 60.dp, start = 24.dp, end = 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfacePill)
                    .border(1.dp, AccentChampagne.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable(onClick = viewModel::dismissError)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = msg,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (uiState.showTipSheet) {
        PresetTipSheet(
            preset = uiState.activePreset,
            onDismiss = viewModel::dismissTipSheet
        )
    }

    if (uiState.showSettingsSheet) {
        SettingsSheet(
            preferences = uiState.preferences,
            onShowGrid3x3Change = viewModel::setShowGrid3x3,
            onLevelerEnabledChange = viewModel::setLevelerEnabled,
            onCaptureQualityModeChange = viewModel::setCaptureQualityMode,
            onVolumeShutterEnabledChange = viewModel::setVolumeShutterEnabled,
            onHapticFeedbackEnabledChange = viewModel::setHapticFeedbackEnabled,
            onAspectRatioChange = viewModel::setAspectRatio,
            onDismiss = viewModel::dismissSettingsSheet
        )
    }
}

@Composable
private fun PermissionGateScreen(
    showSettingsFallback: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasOled)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            KomaApertureMark(modifier = Modifier.size(72.dp))

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Koma",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Activa el permiso de cámara para usar el visor en vivo, las guías de composición y el nivelador giroscópico.",
                color = TextMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentSage,
                    contentColor = CanvasOled
                ),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Permitir cámara",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (showSettingsFallback) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Abrir ajustes",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun TopFloatingBar(
    flashState: FlashState,
    hasFlashUnit: Boolean,
    activeExtension: CameraExtensionMode,
    isExtensionSupported: Boolean,
    aspectRatio: AspectRatioMode,
    onFlashClick: () -> Unit,
    onExtensionClick: () -> Unit,
    onAspectRatioClick: () -> Unit,
    onSwitchCameraClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        // Left: Flash + Extension pill
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val flashIcon = when {
                !hasFlashUnit -> Icons.Rounded.FlashOff
                flashState == FlashState.OFF -> Icons.Rounded.FlashOff
                flashState == FlashState.AUTO -> Icons.Rounded.FlashAuto
                else -> Icons.Rounded.FlashOn
            }
            val flashTint = when {
                !hasFlashUnit -> TextMuted
                flashState == FlashState.OFF -> TextPrimary
                else -> AccentChampagne
            }
            FloatingCircleIconButton(
                icon = flashIcon,
                contentDescription = flashState.label,
                tint = flashTint,
                enabled = hasFlashUnit,
                onClick = onFlashClick
            )

            // Extension Pill (Auto / HDR / Noche)
            val extActive = activeExtension != CameraExtensionMode.NONE
            val extIcon = when (activeExtension) {
                CameraExtensionMode.NONE -> Icons.Rounded.AutoAwesome
                CameraExtensionMode.HDR -> Icons.Rounded.HdrOn
                CameraExtensionMode.NIGHT -> Icons.Rounded.NightsStay
            }
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .alpha(if (isExtensionSupported) 1f else 0.48f)
                    .clip(RoundedCornerShape(50))
                    .background(ScrimFloating)
                    .border(
                        width = 1.dp,
                        color = if (extActive) AccentChampagne.copy(alpha = 0.65f) else HairlineBorder,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable(enabled = isExtensionSupported, onClick = onExtensionClick)
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = extIcon,
                    contentDescription = "Modo ${activeExtension.label}",
                    tint = if (extActive) AccentChampagne else TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = activeExtension.label,
                    color = if (extActive) AccentChampagne else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Center: Aspect Ratio pill
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .height(34.dp)
                .clip(RoundedCornerShape(50))
                .background(ScrimFloating)
                .border(1.dp, HairlineBorder, RoundedCornerShape(50))
                .clickable(onClick = onAspectRatioClick)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = aspectRatio.label,
                style = TabularNumberStyle.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            )
        }

        // Right: Switch Camera
        FloatingCircleIconButton(
            icon = Icons.Rounded.Cameraswitch,
            contentDescription = "Cambiar cámara",
            tint = TextPrimary,
            enabled = true,
            onClick = onSwitchCameraClick,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@Composable
private fun FloatingCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .background(ScrimFloating)
            .border(1.dp, HairlineBorder, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ZoomPillBar(
    availableStops: List<Float>,
    currentZoomRatio: Float,
    onSelectStop: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val stops = if (availableStops.isEmpty()) listOf(1.0f) else availableStops
    val nearestStop = stops.minByOrNull { abs(it - currentZoomRatio) } ?: stops.first()
    val isBetweenStops = abs(nearestStop - currentZoomRatio) > 0.14f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (isBetweenStops) {
            Box(
                modifier = Modifier
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ScrimFloating)
                    .border(1.dp, AccentChampagne.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 2.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1fx", currentZoomRatio),
                    style = TabularNumberStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentChampagne
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(ScrimFloating)
                .border(1.dp, HairlineBorder, RoundedCornerShape(50))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stops.forEach { stop ->
                val isActive = stop == nearestStop && !isBetweenStops
                val label = if (stop < 1f) {
                    String.format(Locale.US, "%.1fx", stop)
                } else {
                    "${stop.roundToInt()}x"
                }

                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .widthIn(min = 32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isActive) AccentChampagne.copy(alpha = 0.16f) else Color.Transparent
                        )
                        .border(
                            width = 1.dp,
                            color = if (isActive) AccentChampagne else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { onSelectStop(stop) }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = TabularNumberStyle.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isActive) AccentChampagne else TextPrimary.copy(alpha = 0.88f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomControlDeck(
    uiState: CameraUiState,
    levelReading: LevelReading,
    useTranslucentScrim: Boolean,
    onCategorySelected: (PresetCategory) -> Unit,
    onPresetSelected: (com.koma.camera.domain.model.CompositionPreset) -> Unit,
    onToggleLeveler: () -> Unit,
    onStepOpacity: (Float) -> Unit,
    onGalleryClick: () -> Unit,
    onShutterClick: () -> Unit,
    onToggleGrid: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (useTranslucentScrim) DeckScrim16x9 else CanvasOled

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Category Tabs (horizontally scrollable when needed, centered when fitting)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(items = PresetCategory.entries, key = { it.name }) { category ->
                val selected = uiState.activeCategory == category
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) SurfacePill else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) AccentSage.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { onCategorySelected(category) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.tabLabel,
                        color = if (selected) AccentSage else TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. Live Vector Carousel
        PresetCarouselDeck(
            presets = uiState.visiblePresets,
            selectedPresetId = uiState.activePreset.id,
            activeCategory = uiState.activeCategory,
            onPresetSelected = onPresetSelected
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Dual Utility Bar (Leveler Pill + Opacity Stepper Pill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LevelerUtilityPill(
                enabled = uiState.preferences.levelerEnabled,
                levelReading = levelReading,
                onClick = onToggleLeveler
            )

            OpacityStepperPill(
                opacity = uiState.preferences.guideOpacity,
                onDecrement = { onStepOpacity(-0.1f) },
                onIncrement = { onStepOpacity(0.1f) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Shutter Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Left: Latest Photo Thumbnail / Gallery Fallback
            GalleryThumbnailButton(
                latestPhotoUri = uiState.latestPhotoUri,
                onClick = onGalleryClick,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            // Center: Intertwined Sage Aperture Shutter
            ApertureShutterButton(
                isCapturing = uiState.isCapturing,
                onClick = onShutterClick,
                modifier = Modifier.align(Alignment.Center)
            )

            // Right: 3x3 Grid Toggle + Settings Gear
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val gridOn = uiState.preferences.showGrid3x3
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfacePill)
                        .border(
                            width = 1.dp,
                            color = if (gridOn) AccentSage.copy(alpha = 0.6f) else HairlineBorder,
                            shape = CircleShape
                        )
                        .clickable(onClick = onToggleGrid),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (gridOn) Icons.Rounded.GridOn else Icons.Rounded.GridOff,
                        contentDescription = if (gridOn) "Ocultar cuadrícula 3×3" else "Mostrar cuadrícula 3×3",
                        tint = if (gridOn) AccentSage else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfacePill)
                        .border(1.dp, HairlineBorder, CircleShape)
                        .clickable(onClick = onSettingsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Ajustes",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelerUtilityPill(
    enabled: Boolean,
    levelReading: LevelReading,
    onClick: () -> Unit
) {
    val locked = enabled && levelReading.isLocked
    val modeLabel = when {
        !enabled -> "Nivel off"
        levelReading.mode == LevelMode.FLATLAY -> "Cenital"
        else -> "Nivel"
    }
    val angleValue = if (levelReading.mode == LevelMode.FLATLAY) {
        abs(90f - levelReading.pitchDegrees)
    } else {
        abs(GyroLevelMath.nearestCardinalRollDelta(levelReading.rollDegrees))
    }
    val angleText = if (enabled) String.format(Locale.US, "%.1f°", angleValue) else ""

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(SurfacePill)
            .border(
                width = 1.dp,
                color = if (locked) AccentSage.copy(alpha = 0.65f) else HairlineBorder,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    when {
                        !enabled -> TextMuted.copy(alpha = 0.45f)
                        locked -> AccentSage
                        else -> TextPrimary.copy(alpha = 0.5f)
                    }
                )
        )
        Text(
            text = modeLabel,
            color = if (enabled) TextPrimary else TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        if (enabled) {
            Text(
                text = angleText,
                style = TabularNumberStyle.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (locked) AccentSage else TextMuted
                )
            )
        }
    }
}

@Composable
private fun OpacityStepperPill(
    opacity: Float,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val percent = (opacity * 100f).roundToInt().coerceIn(10, 100)
    val canDecrement = percent > 10
    val canIncrement = percent < 100

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(SurfacePill)
            .border(1.dp, HairlineBorder, RoundedCornerShape(50))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .alpha(if (canDecrement) 1f else 0.35f)
                .clickable(enabled = canDecrement, onClick = onDecrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Reducir opacidad de guía",
                tint = TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }

        // Vector contrast circle (half-filled) + tabular percentage
        Canvas(modifier = Modifier.size(13.dp)) {
            val stroke = 1.2.dp.toPx()
            drawCircle(
                color = TextPrimary.copy(alpha = 0.85f),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = TextPrimary.copy(alpha = 0.85f),
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height)
            )
        }

        Text(
            text = "$percent%",
            style = TabularNumberStyle.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ),
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .alpha(if (canIncrement) 1f else 0.35f)
                .clickable(enabled = canIncrement, onClick = onIncrement),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Aumentar opacidad de guía",
                tint = TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun GalleryThumbnailButton(
    latestPhotoUri: Uri?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(shape)
            .background(SurfaceThumbnail)
            .border(1.dp, HairlineBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (latestPhotoUri != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(latestPhotoUri)
                    .crossfade(true)
                    .build(),
                contentDescription = "Abrir última foto",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.PhotoLibrary,
                contentDescription = "Abrir galería",
                tint = TextPrimary.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun openGallery(context: Context, latestPhotoUri: Uri?) {
    if (latestPhotoUri != null) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(latestPhotoUri, "image/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(viewIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // Fall through to CATEGORY_APP_GALLERY
        } catch (_: SecurityException) {
            // Fall through to CATEGORY_APP_GALLERY
        }
    }

    val galleryIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_APP_GALLERY)
    }
    try {
        context.startActivity(galleryIntent)
    } catch (_: ActivityNotFoundException) {
        // No gallery app available on device
    }
}
