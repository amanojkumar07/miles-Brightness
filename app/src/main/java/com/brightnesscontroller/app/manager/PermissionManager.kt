package com.brightnesscontroller.app.manager

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

data class PermissionStatus(
    val writeSettingsGranted: Boolean,
    val overlayGranted: Boolean,
    val notificationsGranted: Boolean,
    val foregroundServiceSupported: Boolean,
    val nativeExtraDimSettingsAvailable: Boolean
)

class PermissionManager(private val context: Context) {

    fun canWriteSettings(): Boolean {
        return Settings.System.canWrite(context)
    }

    fun canDrawOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isNativeExtraDimSettingsAvailable(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val intent = Intent(ACTION_REDUCE_BRIGHT_COLORS_SETTINGS)
        return intent.resolveActivity(context.packageManager) != null
    }

    fun getStatus(): PermissionStatus {
        return PermissionStatus(
            writeSettingsGranted = canWriteSettings(),
            overlayGranted = canDrawOverlays(),
            notificationsGranted = canPostNotifications(),
            foregroundServiceSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O,
            nativeExtraDimSettingsAvailable = isNativeExtraDimSettingsAvailable()
        )
    }

    fun buildWriteSettingsIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun buildOverlayPermissionIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun openWriteSettings(): Boolean {
        return launchSafely(buildWriteSettingsIntent())
    }

    fun openOverlayPermissionSettings(): Boolean {
        return launchSafely(buildOverlayPermissionIntent())
    }

    fun openNativeExtraDimSettings(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val intent = Intent(ACTION_REDUCE_BRIGHT_COLORS_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchSafely(intent)
    }

    fun openDisplaySettings(): Boolean {
        return launchSafely(
            Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun launchSafely(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            } catch (_: Exception) {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        // Official Android 12+ (API 31+) settings action for the built-in Extra Dim screen.
        private const val ACTION_REDUCE_BRIGHT_COLORS_SETTINGS =
            "android.settings.REDUCE_BRIGHT_COLORS_SETTINGS"
    }
}
