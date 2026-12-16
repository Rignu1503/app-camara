package com.koma.camera

import com.koma.camera.data.PresetCatalog
import com.koma.camera.domain.model.GuidePrimitive
import com.koma.camera.domain.model.PresetCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetCatalogTest {

    @Test
    fun catalogHasExactly18PresetsAndExpectedCategoryCounts() {
        val presets = PresetCatalog.allPresets
        assertEquals("El catálogo debe contener exactamente 18 presets", 18, presets.size)

        val countsByCategory = presets.groupingBy { it.category }.eachCount()
        assertEquals(8, countsByCategory[PresetCategory.FOOD_CAFE] ?: 0)
        assertEquals(6, countsByCategory[PresetCategory.OBJECTS] ?: 0)
        assertEquals(4, countsByCategory[PresetCategory.PEOPLE] ?: 0)
        assertEquals(0, countsByCategory[PresetCategory.FAVORITES] ?: 0)

        assertEquals(8, PresetCatalog.presetsFor(PresetCategory.FOOD_CAFE, emptySet()).size)
        assertEquals(6, PresetCatalog.presetsFor(PresetCategory.OBJECTS, emptySet()).size)
        assertEquals(4, PresetCatalog.presetsFor(PresetCategory.PEOPLE, emptySet()).size)
    }

    @Test
    fun allPresetIdsAndNamesAreUniqueAndNonBlank() {
        val presets = PresetCatalog.allPresets
        assertTrue(presets.isNotEmpty())

        presets.forEach { preset ->
            assertTrue("Preset id blank: $preset", preset.id.isNotBlank())
            assertTrue("Preset name blank for ${preset.id}", preset.name.isNotBlank())
            assertTrue("Preset primitives empty for ${preset.id}", preset.primitives.isNotEmpty())
            assertEquals(preset, PresetCatalog.findById(preset.id))
        }

        val uniqueIds = presets.map { it.id }.toSet()
        val uniqueNames = presets.map { it.name }.toSet()
        assertEquals("IDs de presets duplicados", presets.size, uniqueIds.size)
        assertEquals("Nombres de presets duplicados", presets.size, uniqueNames.size)

        assertEquals("food_triangle_1", PresetCatalog.defaultPreset.id)
        assertNotNull(PresetCatalog.findById(PresetCatalog.defaultPreset.id))
        assertNull(PresetCatalog.findById("preset_inexistente"))
    }

    @Test
    fun allPrimitivesHaveNormalizedCoordinatesInUnitRange() {
        PresetCatalog.allPresets.forEach { preset ->
            preset.primitives.forEachIndexed { index, primitive ->
                val context = "${preset.id}[$index] (${primitive::class.simpleName})"
                when (primitive) {
                    is GuidePrimitive.Circle -> {
                        assertUnitRange(primitive.centerX, "$context.centerX")
                        assertUnitRange(primitive.centerY, "$context.centerY")
                        assertUnitRange(primitive.radius, "$context.radius")
                        assertTrue("$context.radius must be > 0", primitive.radius > 0f)
                    }

                    is GuidePrimitive.Oval -> {
                        assertUnitRange(primitive.centerX, "$context.centerX")
                        assertUnitRange(primitive.centerY, "$context.centerY")
                        assertUnitRange(primitive.radiusX, "$context.radiusX")
                        assertUnitRange(primitive.radiusY, "$context.radiusY")
                        assertTrue("$context.radiusX must be > 0", primitive.radiusX > 0f)
                        assertTrue("$context.radiusY must be > 0", primitive.radiusY > 0f)
                    }

                    is GuidePrimitive.Line -> {
                        assertUnitRange(primitive.startX, "$context.startX")
                        assertUnitRange(primitive.startY, "$context.startY")
                        assertUnitRange(primitive.endX, "$context.endX")
                        assertUnitRange(primitive.endY, "$context.endY")
                    }

                    is GuidePrimitive.RectFrame -> {
                        assertUnitRange(primitive.left, "$context.left")
                        assertUnitRange(primitive.top, "$context.top")
                        assertUnitRange(primitive.right, "$context.right")
                        assertUnitRange(primitive.bottom, "$context.bottom")
                        assertUnitRange(primitive.cornerRadius, "$context.cornerRadius")
                        assertTrue("$context requires left < right", primitive.left < primitive.right)
                        assertTrue("$context requires top < bottom", primitive.top < primitive.bottom)
                    }

                    is GuidePrimitive.Arc -> {
                        assertUnitRange(primitive.centerX, "$context.centerX")
                        assertUnitRange(primitive.centerY, "$context.centerY")
                        assertUnitRange(primitive.radiusX, "$context.radiusX")
                        assertUnitRange(primitive.radiusY, "$context.radiusY")
                        assertTrue("$context.radiusX must be > 0", primitive.radiusX > 0f)
                        assertTrue("$context.radiusY must be > 0", primitive.radiusY > 0f)
                        assertTrue("$context.startAngleDegrees finite", primitive.startAngleDegrees.isFinite())
                        assertTrue("$context.sweepAngleDegrees finite", primitive.sweepAngleDegrees.isFinite())
                        assertFalse("$context.sweepAngleDegrees must be non-zero", primitive.sweepAngleDegrees == 0f)
                    }

                    is GuidePrimitive.PointAnchor -> {
                        assertUnitRange(primitive.x, "$context.x")
                        assertUnitRange(primitive.y, "$context.y")
                        assertUnitRange(primitive.radius, "$context.radius")
                        assertTrue("$context.radius must be > 0", primitive.radius > 0f)
                    }

                    is GuidePrimitive.Polyline -> {
                        assertTrue("$context requires points.size >= 2", primitive.points.size >= 2)
                        primitive.points.forEachIndexed { ptIndex, pt ->
                            assertUnitRange(pt.x, "$context.points[$ptIndex].x")
                            assertUnitRange(pt.y, "$context.points[$ptIndex].y")
                        }
                    }
                }
            }
        }
    }

    @Test
    fun allPresetsHaveCompleteSpanishTips() {
        PresetCatalog.allPresets.forEach { preset ->
            val tip = preset.tip
            assertTrue("title blank for ${preset.id}", tip.title.isNotBlank())
            assertTrue("recommendedZoom blank for ${preset.id}", tip.recommendedZoom.isNotBlank())
            assertTrue("lightingTip blank for ${preset.id}", tip.lightingTip.isNotBlank())
            assertTrue("angleHint blank for ${preset.id}", tip.angleHint.isNotBlank())
            assertTrue("steps empty for ${preset.id}", tip.steps.isNotEmpty())
            tip.steps.forEachIndexed { idx, step ->
                assertTrue("step[$idx] blank for ${preset.id}", step.isNotBlank())
            }
        }
    }

    @Test
    fun presetsForFavoritesFiltersDynamically() {
        assertTrue(PresetCatalog.presetsFor(PresetCategory.FAVORITES, emptySet()).isEmpty())
        assertTrue(PresetCatalog.presetsFor(PresetCategory.FAVORITES, setOf("id_desconocido")).isEmpty())

        val selectedIds = setOf("food_1_point", "obj_minimal", "ppl_duo")
        val favorites = PresetCatalog.presetsFor(PresetCategory.FAVORITES, selectedIds)
        assertEquals(3, favorites.size)
        assertEquals(selectedIds, favorites.map { it.id }.toSet())

        // Regular categories are unaffected by favoriteIds
        val people = PresetCatalog.presetsFor(PresetCategory.PEOPLE, setOf("food_1_point"))
        assertEquals(4, people.size)
        assertTrue(people.all { it.category == PresetCategory.PEOPLE })
    }

    private fun assertUnitRange(value: Float, label: String) {
        assertFalse("$label must not be NaN", value.isNaN())
        assertTrue("$label=$value must be in [0f..1f]", value in 0f..1f)
    }
}
