package com.koma.camera.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class CaptureQualityMode {
    MAX_QUALITY,
    FAST
}

enum class AspectRatioMode(
    val label: String,
    val portraitRatioFloat: Float,
    val portraitRationalWidth: Int,
    val portraitRationalHeight: Int
) {
    RATIO_4_3("4:3", 3f / 4f, 3, 4),
    RATIO_1_1("1:1", 1f, 1, 1),
    RATIO_16_9("16:9", 9f / 16f, 9, 16)
}

data class UserPreferences(
    val favoritePresetIds: Set<String> = emptySet(),
    val guideOpacity: Float = 0.7f,
    val showGrid3x3: Boolean = true,
    val levelerEnabled: Boolean = true,
    val captureQualityMode: CaptureQualityMode = CaptureQualityMode.MAX_QUALITY,
    val volumeShutterEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val aspectRatio: AspectRatioMode = AspectRatioMode.RATIO_4_3,
    val lastSelectedPresetId: String = PresetCatalog.defaultPreset.id
)

private val Context.dataStore by preferencesDataStore(name = "koma_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val FAVORITE_PRESET_IDS = stringSetPreferencesKey("favorite_preset_ids")
        val GUIDE_OPACITY = floatPreferencesKey("guide_opacity")
        val SHOW_GRID_3X3 = booleanPreferencesKey("show_grid_3x3")
        val LEVELER_ENABLED = booleanPreferencesKey("leveler_enabled")
        val CAPTURE_QUALITY_MODE = stringPreferencesKey("capture_quality_mode")
        val VOLUME_SHUTTER_ENABLED = booleanPreferencesKey("volume_shutter_enabled")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val LAST_SELECTED_PRESET_ID = stringPreferencesKey("last_selected_preset_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> mapPreferences(prefs) }

    suspend fun toggleFavorite(presetId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[PreferencesKeys.FAVORITE_PRESET_IDS] ?: emptySet()
            prefs[PreferencesKeys.FAVORITE_PRESET_IDS] = if (presetId in current) {
                current - presetId
            } else {
                current + presetId
            }
        }
    }

    suspend fun setGuideOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(0.1f, 1.0f)
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.GUIDE_OPACITY] = clamped
        }
    }

    suspend fun setShowGrid3x3(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.SHOW_GRID_3X3] = enabled
        }
    }

    suspend fun setLevelerEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.LEVELER_ENABLED] = enabled
        }
    }

    suspend fun setCaptureQualityMode(mode: CaptureQualityMode) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.CAPTURE_QUALITY_MODE] = mode.name
        }
    }

    suspend fun setVolumeShutterEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.VOLUME_SHUTTER_ENABLED] = enabled
        }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.HAPTIC_FEEDBACK_ENABLED] = enabled
        }
    }

    suspend fun setAspectRatio(mode: AspectRatioMode) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.ASPECT_RATIO] = mode.name
        }
    }

    suspend fun setLastSelectedPresetId(presetId: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.LAST_SELECTED_PRESET_ID] = presetId
        }
    }

    private fun mapPreferences(prefs: Preferences): UserPreferences {
        val qualityMode = prefs[PreferencesKeys.CAPTURE_QUALITY_MODE]
            ?.let { raw -> runCatching { CaptureQualityMode.valueOf(raw) }.getOrNull() }
            ?: CaptureQualityMode.MAX_QUALITY

        val aspectRatio = prefs[PreferencesKeys.ASPECT_RATIO]
            ?.let { raw -> runCatching { AspectRatioMode.valueOf(raw) }.getOrNull() }
            ?: AspectRatioMode.RATIO_4_3

        val storedPresetId = prefs[PreferencesKeys.LAST_SELECTED_PRESET_ID]
        val validPresetId = if (storedPresetId != null && PresetCatalog.findById(storedPresetId) != null) {
            storedPresetId
        } else {
            PresetCatalog.defaultPreset.id
        }

        return UserPreferences(
            favoritePresetIds = prefs[PreferencesKeys.FAVORITE_PRESET_IDS] ?: emptySet(),
            guideOpacity = (prefs[PreferencesKeys.GUIDE_OPACITY] ?: 0.7f).coerceIn(0.1f, 1.0f),
            showGrid3x3 = prefs[PreferencesKeys.SHOW_GRID_3X3] ?: true,
            levelerEnabled = prefs[PreferencesKeys.LEVELER_ENABLED] ?: true,
            captureQualityMode = qualityMode,
            volumeShutterEnabled = prefs[PreferencesKeys.VOLUME_SHUTTER_ENABLED] ?: true,
            hapticFeedbackEnabled = prefs[PreferencesKeys.HAPTIC_FEEDBACK_ENABLED] ?: true,
            aspectRatio = aspectRatio,
            lastSelectedPresetId = validPresetId
        )
    }
}
