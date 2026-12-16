package com.koma.camera.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koma.camera.domain.model.CompositionPreset
import com.koma.camera.domain.model.PresetCategory
import com.koma.camera.ui.theme.AccentSage
import com.koma.camera.ui.theme.CanvasOled
import com.koma.camera.ui.theme.HairlineBorder
import com.koma.camera.ui.theme.SurfacePill
import com.koma.camera.ui.theme.SurfaceThumbnail
import com.koma.camera.ui.theme.TextMuted
import com.koma.camera.ui.theme.TextPrimary

private val CarouselEaseOut = Easing { fraction ->
    val t = 1f - fraction
    1f - t * t * t
}

@Composable
fun PresetCarouselDeck(
    presets: List<CompositionPreset>,
    selectedPresetId: String,
    activeCategory: PresetCategory,
    onPresetSelected: (CompositionPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedPresetId, presets) {
        val index = presets.indexOfFirst { it.id == selectedPresetId }
        if (index >= 0) {
            listState.animateScrollToItem(index = (index - 1).coerceAtLeast(0))
        }
    }

    if (presets.isEmpty() && activeCategory == PresetCategory.FAVORITES) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SurfacePill)
                .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = AccentSage,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Toca el corazón en el visor para guardar tus guías favoritas",
                    color = TextMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(items = presets, key = { it.id }) { preset ->
            PresetThumbnailCard(
                preset = preset,
                isSelected = preset.id == selectedPresetId,
                onClick = { onPresetSelected(preset) }
            )
        }
    }
}

@Composable
private fun PresetThumbnailCard(
    preset: CompositionPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 80, easing = CarouselEaseOut),
        label = "presetCardScale"
    )

    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (isSelected) AccentSage else HairlineBorder
    val borderWidth = if (isSelected) 1.5.dp else 1.dp

    Box(
        modifier = Modifier
            .size(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(SurfaceThumbnail)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Subtle 3x3 grid + live vector preview of preset primitives
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            val w = size.width
            val h = size.height
            val microGridColor = Color(0x18F4F4F1)
            val microStroke = 0.6.dp.toPx()
            drawLine(microGridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), microStroke)
            drawLine(microGridColor, Offset((w * 2f) / 3f, 0f), Offset((w * 2f) / 3f, h), microStroke)
            drawLine(microGridColor, Offset(0f, h / 3f), Offset(w, h / 3f), microStroke)
            drawLine(microGridColor, Offset(0f, (h * 2f) / 3f), Offset(w, (h * 2f) / 3f), microStroke)

            drawGuidePrimitives(
                primitives = preset.primitives,
                opacity = if (isSelected) 0.95f else 0.72f,
                strokeWidthPx = 1.15.dp.toPx(),
                haloWidthPx = 0f,
                primaryColor = if (isSelected) AccentSage else TextPrimary
            )
        }

        // Bottom subtle scrim for legible Spanish preset label
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, CanvasOled.copy(alpha = 0.86f))
                    )
                )
                .padding(horizontal = 4.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = preset.name,
                color = if (isSelected) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(AccentSage),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Guía activa",
                    tint = CanvasOled,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
