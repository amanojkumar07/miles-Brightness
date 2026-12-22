package com.brightnesscontroller.app.manager

import android.content.Context
import android.provider.Settings
import android.view.Window
import android.view.WindowManager
import kotlin.math.roundToInt

sealed class BrightnessResult {
    data class Success(val brightnessValue: Int, val percent: Int) : BrightnessResult()
    data class PermissionRequired(val message: String) : BrightnessResult()
    data class Error(val message: String) : BrightnessResult()
}

class BrightnessManager(
    private val context: Context,
    private val permissionManager: PermissionManager
) {

    fun getCurrentBrightness(): Int {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            ).coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        } catch (_: Settings.SettingNotFoundException) {
            DEFAULT_BRIGHTNESS
        } catch (_: Exception) {
            DEFAULT_BRIGHTNESS
        }
    }

    fun getCurrentBrightnessPercent(): Int {
        return brightnessToPercent(getCurrentBrightness())
    }

    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            val mode = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE
            )
            mode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (_: Exception) {
            false
        }
    }

    fun setSystemBrightness(rawValue: Int, disableAutoMode: Boolean = true): BrightnessResult {
        if (!permissionManager.canWriteSettings()) {
            return BrightnessResult.PermissionRequired(
                "Grant 'Modify system settings' permission to adjust display brightness."
            )
        }

        val clamped = rawValue.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        return try {
            if (disableAutoMode && isAutoBrightnessEnabled()) {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
            }
            val written = Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                clamped
            )
            if (written) {
                BrightnessResult.Success(clamped, brightnessToPercent(clamped))
            } else {
                BrightnessResult.Error("Android did not apply the brightness change on this device.")
            }
        } catch (e: SecurityException) {
            BrightnessResult.PermissionRequired(
                "System blocked brightness write. Please re-check 'Modify system settings' permission."
            )
        } catch (e: Exception) {
            BrightnessResult.Error(e.localizedMessage ?: "Unable to update system brightness.")
        }
    }

    fun setSystemBrightnessPercent(percent: Int): BrightnessResult {
        return setSystemBrightness(percentToBrightness(percent))
    }

    fun setExtraBright(): BrightnessResult {
        return setSystemBrightness(MAX_BRIGHTNESS, disableAutoMode = true)
    }

    /**
     * Applies an app-window brightness override so the user sees immediate feedback inside
     * the app even before granting WRITE_SETTINGS. Pass null to restore system control.
     */
    fun applyWindowBrightness(window: Window, brightnessPercent: Int?) {
        try {
            val params = window.attributes
            params.screenBrightness = if (brightnessPercent == null) {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            } else {
                (brightnessPercent.coerceIn(1, 100) / 100f)
            }
            window.attributes = params
        } catch (_: Exception) {
            // Non-fatal window attribute update failure
        }
    }

    fun getHardwareLimitationNote(): String {
        return "Android caps standard apps at 100% of the hardware's permitted backlight range (value 255). " +
            "Peak outdoor boost (HBM) is controlled solely by the device manufacturer's firmware and ambient light sensor."
    }

    companion object {
        const val MIN_BRIGHTNESS = 1
        const val MAX_BRIGHTNESS = 255
        const val DEFAULT_BRIGHTNESS = 128

        fun brightnessToPercent(rawValue: Int): Int {
            val clamped = rawValue.coerceIn(0, MAX_BRIGHTNESS)
            return ((clamped / MAX_BRIGHTNESS.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        }

        fun percentToBrightness(percent: Int): Int {
            val clamped = percent.coerceIn(0, 100)
            return ((clamped / 100f) * MAX_BRIGHTNESS).roundToInt().coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        }
    }
}
