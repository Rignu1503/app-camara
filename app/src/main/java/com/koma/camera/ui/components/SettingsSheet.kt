package com.koma.camera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koma.camera.data.AspectRatioMode
import com.koma.camera.data.CaptureQualityMode
import com.koma.camera.data.UserPreferences
import com.koma.camera.ui.theme.AccentSage
import com.koma.camera.ui.theme.CanvasOled
import com.koma.camera.ui.theme.HairlineBorder
import com.koma.camera.ui.theme.SurfacePill
import com.koma.camera.ui.theme.SurfaceSheet
import com.koma.camera.ui.theme.SurfaceThumbnail
import com.koma.camera.ui.theme.TabularNumberStyle
import com.koma.camera.ui.theme.TextMuted
import com.koma.camera.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: UserPreferences,
    onShowGrid3x3Change: (Boolean) -> Unit,
    onLevelerEnabledChange: (Boolean) -> Unit,
    onCaptureQualityModeChange: (CaptureQualityMode) -> Unit,
    onVolumeShutterEnabledChange: (Boolean) -> Unit,
    onHapticFeedbackEnabledChange: (Boolean) -> Unit,
    onAspectRatioChange: (AspectRatioMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceSheet,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(HairlineBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ajustes de cámara",
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfacePill)
                        .border(1.dp, HairlineBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar ajustes",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Visual Aids Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfacePill)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            ) {
                SettingsSwitchRow(
                    title = "Cuadrícula 3×3",
                    subtitle = "Líneas de regla de tercios en el visor",
                    checked = preferences.showGrid3x3,
                    onCheckedChange = onShowGrid3x3Change
                )
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                SettingsSwitchRow(
                    title = "Nivelador giroscópico",
                    subtitle = "Modo horizonte y cenital automático",
                    checked = preferences.levelerEnabled,
                    onCheckedChange = onLevelerEnabledChange
                )
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                SettingsSwitchRow(
                    title = "Vibración al nivelar",
                    subtitle = "Pulso háptico sutil al alinear",
                    checked = preferences.hapticFeedbackEnabled,
                    onCheckedChange = onHapticFeedbackEnabledChange
                )
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                SettingsSwitchRow(
                    title = "Disparo con volumen",
                    subtitle = "Usa los botones de volumen como obturador",
                    checked = preferences.volumeShutterEnabled,
                    onCheckedChange = onVolumeShutterEnabledChange
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Capture Quality Mode
            Text(
                text = "Calidad de captura",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfacePill)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentOptionButton(
                    label = "Máxima calidad",
                    selected = preferences.captureQualityMode == CaptureQualityMode.MAX_QUALITY,
                    onClick = { onCaptureQualityModeChange(CaptureQualityMode.MAX_QUALITY) },
                    modifier = Modifier.weight(1f)
                )
                SegmentOptionButton(
                    label = "Captura rápida",
                    selected = preferences.captureQualityMode == CaptureQualityMode.FAST,
                    onClick = { onCaptureQualityModeChange(CaptureQualityMode.FAST) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Aspect Ratio Selector
            Text(
                text = "Relación de aspecto",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfacePill)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AspectRatioMode.entries.forEach { ratio ->
                    SegmentOptionButton(
                        label = ratio.label,
                        selected = preferences.aspectRatio == ratio,
                        useTabular = true,
                        onClick = { onAspectRatioChange(ratio) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CanvasOled,
                checkedTrackColor = AccentSage,
                checkedBorderColor = AccentSage,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceThumbnail,
                uncheckedBorderColor = HairlineBorder
            )
        )
    }
}

@Composable
private fun SegmentOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useTabular: Boolean = false
) {
    val bgColor = if (selected) AccentSage else SurfacePill
    val textColor = if (selected) CanvasOled else TextPrimary
    val style = if (useTabular) {
        TabularNumberStyle.copy(
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    } else {
        androidx.compose.ui.text.TextStyle(
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor
        )
    }

    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = style,
            maxLines = 1
        )
    }
}
