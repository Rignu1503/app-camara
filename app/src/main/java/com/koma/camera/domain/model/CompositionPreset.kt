package com.koma.camera.domain.model

enum class PresetCategory(
    val displayName: String,
    val tabLabel: String
) {
    FOOD_CAFE("Comida y Café", "Comida y Café"),
    OBJECTS("Objetos y Productos", "Objetos"),
    PEOPLE("Personas", "Personas"),
    LANDSCAPE("Paisajes y Arquitectura", "Paisajes"),
    FAVORITES("Favoritos", "Favoritos")
}

enum class LevelHint {
    HORIZON,
    FLATLAY_90,
    ANY
}

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

sealed interface GuidePrimitive {
    data class Circle(
        val centerX: Float,
        val centerY: Float,
        val radius: Float
    ) : GuidePrimitive

    data class Oval(
        val centerX: Float,
        val centerY: Float,
        val radiusX: Float,
        val radiusY: Float
    ) : GuidePrimitive

    data class Line(
        val startX: Float,
        val startY: Float,
        val endX: Float,
        val endY: Float
    ) : GuidePrimitive

    data class RectFrame(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val cornerRadius: Float = 0f
    ) : GuidePrimitive

    data class Arc(
        val centerX: Float,
        val centerY: Float,
        val radiusX: Float,
        val radiusY: Float,
        val startAngleDegrees: Float,
        val sweepAngleDegrees: Float
    ) : GuidePrimitive

    data class PointAnchor(
        val x: Float,
        val y: Float,
        val radius: Float = 0.014f
    ) : GuidePrimitive

    data class Polyline(
        val points: List<NormalizedPoint>,
        val closed: Boolean = false
    ) : GuidePrimitive

    data class CubicBezier(
        val startX: Float,
        val startY: Float,
        val control1X: Float,
        val control1Y: Float,
        val control2X: Float,
        val control2Y: Float,
        val endX: Float,
        val endY: Float
    ) : GuidePrimitive
}

data class PresetTip(
    val title: String,
    val recommendedZoom: String,
    val lightingTip: String,
    val angleHint: String,
    val steps: List<String>
)

data class CompositionPreset(
    val id: String,
    val name: String,
    val category: PresetCategory,
    val primitives: List<GuidePrimitive>,
    val levelHint: LevelHint,
    val tip: PresetTip
)
