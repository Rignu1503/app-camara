package com.koma.camera.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.koma.camera.ui.theme.AccentSage

private val EaseOutSnappy = Easing { fraction ->
    val t = 1f - fraction
    1f - t * t * t
}

@Composable
fun ApertureShutterButton(
    isCapturing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.92f
            isCapturing -> 0.95f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 80, easing = EaseOutSnappy),
        label = "shutterScale"
    )

    val pulseAlpha by animateFloatAsState(
        targetValue = if (isCapturing) 0.24f else 0f,
        animationSpec = tween(durationMillis = 120, easing = EaseOutSnappy),
        label = "shutterPulse"
    )

    Box(
        modifier = modifier
            .size(76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .semantics { contentDescription = "Capturar foto" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isCapturing,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val strokePx = 1.65.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val rx = size.width * 0.44f
            val ry = size.height * 0.36f
            val ovalTopLeft = Offset(center.x - rx, center.y - ry)
            val ovalSize = Size(rx * 2f, ry * 2f)

            if (pulseAlpha > 0f) {
                drawCircle(
                    color = AccentSage.copy(alpha = pulseAlpha),
                    radius = size.minDimension * 0.36f,
                    center = center
                )
            }

            val angles = floatArrayOf(0f, 58f, 118f)
            val alphas = floatArrayOf(0.95f, 0.78f, 0.68f)
            for (i in angles.indices) {
                rotate(degrees = angles[i], pivot = center) {
                    drawOval(
                        color = AccentSage.copy(alpha = alphas[i]),
                        topLeft = ovalTopLeft,
                        size = ovalSize,
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
    }
}

@Composable
fun KomaApertureMark(
    modifier: Modifier = Modifier,
    color: Color = AccentSage
) {
    Canvas(modifier = modifier) {
        val strokePx = 1.8.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val rx = size.width * 0.43f
        val ry = size.height * 0.35f
        val ovalTopLeft = Offset(center.x - rx, center.y - ry)
        val ovalSize = Size(rx * 2f, ry * 2f)
        val angles = floatArrayOf(0f, 58f, 118f)
        for (angle in angles) {
            rotate(degrees = angle, pivot = center) {
                drawOval(
                    color = color,
                    topLeft = ovalTopLeft,
                    size = ovalSize,
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}
