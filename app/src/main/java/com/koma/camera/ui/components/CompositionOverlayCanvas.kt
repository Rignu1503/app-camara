package com.koma.camera.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koma.camera.domain.model.CompositionPreset
import com.koma.camera.domain.model.GuidePrimitive
import com.koma.camera.sensor.GyroLevelMath
import com.koma.camera.sensor.LevelMode
import com.koma.camera.sensor.LevelReading
import com.koma.camera.ui.theme.AccentChampagne
import com.koma.camera.ui.theme.AccentSage
import com.koma.camera.ui.theme.GuideHaloDark
import com.koma.camera.ui.theme.GuideStrokeWhite
import com.koma.camera.ui.theme.HairlineBorder
import com.koma.camera.ui.theme.ScrimFloating
import com.koma.camera.ui.theme.TabularNumberStyle
import com.koma.camera.ui.theme.TextPrimary
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

fun DrawScope.drawGuidePrimitives(
    primitives: List<GuidePrimitive>,
    opacity: Float,
    strokeWidthPx: Float,
    haloWidthPx: Float,
    primaryColor: Color = GuideStrokeWhite,
    haloColor: Color = GuideHaloDark
) {
    val clampedOpacity = opacity.coerceIn(0.1f, 1f)
    val haloStroke = Stroke(width = haloWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val mainStroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val w = size.width
    val h = size.height
    val minDim = min(w, h)

    fun drawPass(color: Color, stroke: Stroke, isHalo: Boolean) {
        for (primitive in primitives) {
            when (primitive) {
                is GuidePrimitive.Circle -> {
                    drawCircle(
                        color = color,
                        radius = primitive.radius * minDim,
                        center = Offset(primitive.centerX * w, primitive.centerY * h),
                        style = stroke
                    )
                }
                is GuidePrimitive.Oval -> {
                    val left = (primitive.centerX - primitive.radiusX) * w
                    val top = (primitive.centerY - primitive.radiusY) * h
                    drawOval(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(primitive.radiusX * 2f * w, primitive.radiusY * 2f * h),
                        style = stroke
                    )
                }
                is GuidePrimitive.Line -> {
                    drawLine(
                        color = color,
                        start = Offset(primitive.startX * w, primitive.startY * h),
                        end = Offset(primitive.endX * w, primitive.endY * h),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }
                is GuidePrimitive.RectFrame -> {
                    val cornerPx = primitive.cornerRadius * minDim
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(primitive.left * w, primitive.top * h),
                        size = Size(
                            (primitive.right - primitive.left) * w,
                            (primitive.bottom - primitive.top) * h
                        ),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = stroke
                    )
                }
                is GuidePrimitive.Arc -> {
                    val left = (primitive.centerX - primitive.radiusX) * w
                    val top = (primitive.centerY - primitive.radiusY) * h
                    drawArc(
                        color = color,
                        startAngle = primitive.startAngleDegrees,
                        sweepAngle = primitive.sweepAngleDegrees,
                        useCenter = false,
                        topLeft = Offset(left, top),
                        size = Size(primitive.radiusX * 2f * w, primitive.radiusY * 2f * h),
                        style = stroke
                    )
                }
                is GuidePrimitive.PointAnchor -> {
                    val center = Offset(primitive.x * w, primitive.y * h)
                    val radiusPx = primitive.radius * minDim
                    if (isHalo) {
                        drawCircle(
                            color = color,
                            radius = radiusPx + (haloWidthPx - strokeWidthPx) * 0.5f,
                            center = center
                        )
                    } else {
                        drawCircle(
                            color = color,
                            radius = radiusPx,
                            center = center
                        )
                    }
                }
                is GuidePrimitive.Polyline -> {
                    if (primitive.points.size >= 2) {
                        val path = Path().apply {
                            val first = primitive.points.first()
                            moveTo(first.x * w, first.y * h)
                            for (i in 1 until primitive.points.size) {
                                val pt = primitive.points[i]
                                lineTo(pt.x * w, pt.y * h)
                            }
                            if (primitive.closed) {
                                close()
                            }
                        }
                        drawPath(path = path, color = color, style = stroke)
                    }
                }
                is GuidePrimitive.CubicBezier -> {
                    val path = Path().apply {
                        moveTo(primitive.startX * w, primitive.startY * h)
                        cubicTo(
                            primitive.control1X * w,
                            primitive.control1Y * h,
                            primitive.control2X * w,
                            primitive.control2Y * h,
                            primitive.endX * w,
                            primitive.endY * h
                        )
                    }
                    drawPath(path = path, color = color, style = stroke)
                }
            }
        }
    }

    if (haloWidthPx > 0f && haloColor.alpha > 0f) {
        drawPass(
            color = haloColor.copy(alpha = haloColor.alpha * clampedOpacity),
            stroke = haloStroke,
            isHalo = true
        )
    }
    drawPass(
        color = primaryColor.copy(alpha = primaryColor.alpha * clampedOpacity),
        stroke = mainStroke,
        isHalo = false
    )
}

@Composable
fun CompositionOverlayCanvas(
    preset: CompositionPreset,
    guideOpacity: Float,
    showGrid3x3: Boolean,
    levelerEnabled: Boolean,
    levelReading: LevelReading,
    showFocusReticle: Boolean,
    focusNormalized: Offset,
    exposureRange: IntRange,
    exposureIndex: Int,
    exposureStepEv: Float,
    onExposureIndexChanged: (Int) -> Unit,
    onExposureDragStart: () -> Unit,
    onExposureDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (showGrid3x3) {
                val gridHalo = Color(0x42000000)
                val gridLine = Color(0x52F4F4F1)
                val x1 = w / 3f
                val x2 = (w * 2f) / 3f
                val y1 = h / 3f
                val y2 = (h * 2f) / 3f
                val haloW = 1.6.dp.toPx()
                val lineW = 0.75.dp.toPx()

                for (x in floatArrayOf(x1, x2)) {
                    drawLine(gridHalo, Offset(x, 0f), Offset(x, h), strokeWidth = haloW)
                    drawLine(gridLine, Offset(x, 0f), Offset(x, h), strokeWidth = lineW)
                }
                for (y in floatArrayOf(y1, y2)) {
                    drawLine(gridHalo, Offset(0f, y), Offset(w, y), strokeWidth = haloW)
                    drawLine(gridLine, Offset(0f, y), Offset(w, y), strokeWidth = lineW)
                }
            }

            drawGuidePrimitives(
                primitives = preset.primitives,
                opacity = guideOpacity,
                strokeWidthPx = 1.5.dp.toPx(),
                haloWidthPx = 2.7.dp.toPx()
            )

            if (levelerEnabled) {
                val center = Offset(w / 2f, h / 2f)
                val activeColor = if (levelReading.isLocked) {
                    AccentSage
                } else {
                    TextPrimary.copy(alpha = 0.72f)
                }
                val haloColor = Color(0x88000000)

                when (levelReading.mode) {
                    LevelMode.HORIZON -> {
                        val delta = GyroLevelMath.nearestCardinalRollDelta(levelReading.rollDegrees)
                        val tickInner = 26.dp.toPx()
                        val tickOuter = 38.dp.toPx()

                        // Static horizontal reference ticks
                        drawLine(
                            color = haloColor,
                            start = Offset(center.x - tickOuter, center.y),
                            end = Offset(center.x - tickInner, center.y),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = haloColor,
                            start = Offset(center.x + tickInner, center.y),
                            end = Offset(center.x + tickOuter, center.y),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = activeColor,
                            start = Offset(center.x - tickOuter, center.y),
                            end = Offset(center.x - tickInner, center.y),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = activeColor,
                            start = Offset(center.x + tickInner, center.y),
                            end = Offset(center.x + tickOuter, center.y),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        // Rotating horizon bar
                        val halfBar = 20.dp.toPx()
                        rotate(degrees = -delta, pivot = center) {
                            drawLine(
                                color = haloColor,
                                start = Offset(center.x - halfBar, center.y),
                                end = Offset(center.x + halfBar, center.y),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = activeColor,
                                start = Offset(center.x - halfBar, center.y),
                                end = Offset(center.x + halfBar, center.y),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    LevelMode.FLATLAY -> {
                        val ringRadius = 24.dp.toPx()
                        val maxTravel = 20.dp.toPx()
                        val dotX = center.x + levelReading.flatlayOffsetX * maxTravel
                        val dotY = center.y + levelReading.flatlayOffsetY * maxTravel

                        drawCircle(
                            color = haloColor,
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = 2.6.dp.toPx())
                        )
                        drawCircle(
                            color = activeColor,
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = 1.4.dp.toPx())
                        )

                        // Center crosshair ticks
                        val cross = 6.dp.toPx()
                        drawLine(
                            color = activeColor.copy(alpha = 0.55f),
                            start = Offset(center.x - cross, center.y),
                            end = Offset(center.x + cross, center.y),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = activeColor.copy(alpha = 0.55f),
                            start = Offset(center.x, center.y - cross),
                            end = Offset(center.x, center.y + cross),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Moving inner dot
                        drawCircle(
                            color = haloColor,
                            radius = 6.5.dp.toPx(),
                            center = Offset(dotX, dotY)
                        )
                        drawCircle(
                            color = activeColor,
                            radius = 5.dp.toPx(),
                            center = Offset(dotX, dotY)
                        )
                    }
                }
            }
        }

        // Numeric angle badge for Horizon leveler
        if (levelerEnabled && levelReading.mode == LevelMode.HORIZON) {
            val deltaAbs = abs(GyroLevelMath.nearestCardinalRollDelta(levelReading.rollDegrees))
            val angleText = String.format(Locale.US, "%.1f°", deltaAbs)
            val tint = if (levelReading.isLocked) AccentSage else TextPrimary.copy(alpha = 0.85f)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 26.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ScrimFloating)
                    .border(
                        width = 1.dp,
                        color = if (levelReading.isLocked) AccentSage.copy(alpha = 0.5f) else HairlineBorder,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = angleText,
                    style = TabularNumberStyle.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = tint
                    )
                )
            }
        }

        // Tap-to-Focus Reticle + Vertical Exposure Slider
        AnimatedVisibility(
            visible = showFocusReticle,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val reticleSizePx = with(density) { 64.dp.toPx() }
            val sliderWidthPx = with(density) { 42.dp.toPx() }
            val sliderHeightPx = with(density) { 126.dp.toPx() }
            val marginPx = with(density) { 14.dp.toPx() }
            val gapPx = with(density) { 10.dp.toPx() }

            val cx = (focusNormalized.x * widthPx).coerceIn(
                reticleSizePx / 2f + marginPx,
                (widthPx - reticleSizePx / 2f - marginPx).coerceAtLeast(reticleSizePx / 2f + marginPx)
            )
            val cy = (focusNormalized.y * heightPx).coerceIn(
                reticleSizePx / 2f + marginPx,
                (heightPx - reticleSizePx / 2f - marginPx).coerceAtLeast(reticleSizePx / 2f + marginPx)
            )

            val hasExposure = exposureRange.first < exposureRange.last
            val placeSliderRight = cx + reticleSizePx / 2f + gapPx + sliderWidthPx <= widthPx - marginPx
            val sliderX = if (placeSliderRight) {
                cx + reticleSizePx / 2f + gapPx
            } else {
                (cx - reticleSizePx / 2f - gapPx - sliderWidthPx).coerceAtLeast(marginPx)
            }
            val sliderY = (cy - sliderHeightPx / 2f).coerceIn(
                marginPx,
                (heightPx - sliderHeightPx - marginPx).coerceAtLeast(marginPx)
            )

            Box(modifier = Modifier.fillMaxSize()) {
                // Champagne Gold Focus Square with inward ticks
                Canvas(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (cx - reticleSizePx / 2f).roundToInt(),
                                (cy - reticleSizePx / 2f).roundToInt()
                            )
                        }
                        .size(64.dp)
                ) {
                    val strokePx = 1.4.dp.toPx()
                    val tickPx = 6.dp.toPx()
                    val w = size.width
                    val h = size.height
                    drawRect(
                        color = AccentChampagne,
                        topLeft = Offset.Zero,
                        size = Size(w, h),
                        style = Stroke(width = strokePx)
                    )
                    // 4 inward ticks
                    drawLine(AccentChampagne, Offset(w / 2f, 0f), Offset(w / 2f, tickPx), strokePx)
                    drawLine(AccentChampagne, Offset(w / 2f, h), Offset(w / 2f, h - tickPx), strokePx)
                    drawLine(AccentChampagne, Offset(0f, h / 2f), Offset(tickPx, h / 2f), strokePx)
                    drawLine(AccentChampagne, Offset(w, h / 2f), Offset(w - tickPx, h / 2f), strokePx)
                }

                if (hasExposure) {
                    VerticalExposureSlider(
                        exposureRange = exposureRange,
                        exposureIndex = exposureIndex,
                        exposureStepEv = exposureStepEv,
                        onExposureIndexChanged = onExposureIndexChanged,
                        onDragStart = onExposureDragStart,
                        onDragEnd = onExposureDragEnd,
                        modifier = Modifier
                            .offset {
                                IntOffset(sliderX.roundToInt(), sliderY.roundToInt())
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalExposureSlider(
    exposureRange: IntRange,
    exposureIndex: Int,
    exposureStepEv: Float,
    onExposureIndexChanged: (Int) -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val span = (exposureRange.last - exposureRange.first).coerceAtLeast(1)
    val normalizedProgress = ((exposureIndex - exposureRange.first).toFloat() / span.toFloat())
        .coerceIn(0f, 1f)
    val evValue = exposureIndex * exposureStepEv
    val evText = if (evValue >= 0f) {
        String.format(Locale.US, "+%.1f", evValue)
    } else {
        String.format(Locale.US, "%.1f", evValue)
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(normalizedProgress) }

    LaunchedEffect(normalizedProgress, isDragging) {
        if (!isDragging) {
            dragProgress = normalizedProgress
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(42.dp)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(104.dp)
                .pointerInput(exposureRange) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            onDragStart()
                            val p = (1f - (offset.y / size.height.toFloat())).coerceIn(0f, 1f)
                            dragProgress = p
                            val idx = (exposureRange.first + (p * span).roundToInt())
                                .coerceIn(exposureRange.first, exposureRange.last)
                            onExposureIndexChanged(idx)
                        },
                        onDragEnd = {
                            isDragging = false
                            onDragEnd()
                        },
                        onDragCancel = {
                            isDragging = false
                            onDragEnd()
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val deltaFraction = -dragAmount.y / size.height.toFloat()
                            val nextP = (dragProgress + deltaFraction).coerceIn(0f, 1f)
                            dragProgress = nextP
                            val idx = (exposureRange.first + (nextP * span).roundToInt())
                                .coerceIn(exposureRange.first, exposureRange.last)
                            onExposureIndexChanged(idx)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Vertical track
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(50))
                    .background(TextPrimary.copy(alpha = 0.28f))
            )

            // Active thumb
            val displayProgress = if (isDragging) dragProgress else normalizedProgress
            val thumbOffsetDp = (1f - displayProgress) * 74f
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = thumbOffsetDp.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ScrimFloating)
                    .border(1.dp, AccentChampagne.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Compensación de exposición",
                    tint = AccentChampagne,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${evText}EV",
            style = TabularNumberStyle.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = AccentChampagne
            )
        )
    }
}
