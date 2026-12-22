package com.brightnesscontroller.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val extraDimEnabled: Boolean = false,
    val dimIntensity: Int = 45, // 0..100 percent (100 = pure black)
    val activePresetId: String = "normal",
    val autoRestoreOverlay: Boolean = true,
    val lastManualBrightness: Int = 128 // 1..255
)

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSettings(): UserSettings {
        return UserSettings(
            extraDimEnabled = prefs.getBoolean(KEY_EXTRA_DIM_ENABLED, false),
            dimIntensity = prefs.getInt(KEY_DIM_INTENSITY, 45).coerceIn(0, MAX_DIM_INTENSITY),
            activePresetId = prefs.getString(KEY_ACTIVE_PRESET, "normal") ?: "normal",
            autoRestoreOverlay = prefs.getBoolean(KEY_AUTO_RESTORE, true),
            lastManualBrightness = prefs.getInt(KEY_LAST_BRIGHTNESS, 128).coerceIn(1, 255)
        )
    }

    fun setExtraDimEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EXTRA_DIM_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(extraDimEnabled = enabled)
    }

    fun setDimIntensity(intensityPercent: Int) {
        val clamped = intensityPercent.coerceIn(0, MAX_DIM_INTENSITY)
        prefs.edit().putInt(KEY_DIM_INTENSITY, clamped).apply()
        _settings.value = _settings.value.copy(dimIntensity = clamped)
    }

    fun setActivePresetId(presetId: String) {
        prefs.edit().putString(KEY_ACTIVE_PRESET, presetId).apply()
        _settings.value = _settings.value.copy(activePresetId = presetId)
    }

    fun setAutoRestoreOverlay(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RESTORE, enabled).apply()
        _settings.value = _settings.value.copy(autoRestoreOverlay = enabled)
    }

    fun setLastManualBrightness(value: Int) {
        val clamped = value.coerceIn(1, 255)
        prefs.edit().putInt(KEY_LAST_BRIGHTNESS, clamped).apply()
        _settings.value = _settings.value.copy(lastManualBrightness = clamped)
    }

    fun resetAll() {
        val defaults = UserSettings(
            extraDimEnabled = false,
            dimIntensity = 45,
            activePresetId = "normal",
            autoRestoreOverlay = true,
            lastManualBrightness = 128
        )
        prefs.edit()
            .putBoolean(KEY_EXTRA_DIM_ENABLED, defaults.extraDimEnabled)
            .putInt(KEY_DIM_INTENSITY, defaults.dimIntensity)
            .putString(KEY_ACTIVE_PRESET, defaults.activePresetId)
            .putBoolean(KEY_AUTO_RESTORE, defaults.autoRestoreOverlay)
            .putInt(KEY_LAST_BRIGHTNESS, defaults.lastManualBrightness)
            .apply()
        _settings.value = defaults
    }

    companion object {
        private const val PREFS_NAME = "brightness_controller_prefs"
        private const val KEY_EXTRA_DIM_ENABLED = "extra_dim_enabled"
        private const val KEY_DIM_INTENSITY = "dim_intensity"
        private const val KEY_ACTIVE_PRESET = "active_preset_id"
        private const val KEY_AUTO_RESTORE = "auto_restore_overlay"
        private const val KEY_LAST_BRIGHTNESS = "last_manual_brightness"
        const val MAX_DIM_INTENSITY = 100
    }
}
