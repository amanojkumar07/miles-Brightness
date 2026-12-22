package com.brightnesscontroller.app.manager

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.brightnesscontroller.app.service.DimOverlayService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OverlayRuntimeState(
    val isRunning: Boolean = false,
    val intensityPercent: Int = 0,
    val lastError: String? = null
)

object OverlayStateHolder {
    private val _state = MutableStateFlow(OverlayRuntimeState())
    val state: StateFlow<OverlayRuntimeState> = _state.asStateFlow()

    fun updateRunning(isRunning: Boolean, intensityPercent: Int, error: String? = null) {
        _state.value = OverlayRuntimeState(
            isRunning = isRunning,
            intensityPercent = intensityPercent.coerceIn(0, 100),
            lastError = error
        )
    }

    fun reportError(message: String) {
        _state.value = _state.value.copy(isRunning = false, lastError = message)
    }
}

sealed class OverlayResult {
    data object Success : OverlayResult()
    data class PermissionRequired(val message: String) : OverlayResult()
    data class Error(val message: String) : OverlayResult()
}

class OverlayManager(
    private val context: Context,
    private val permissionManager: PermissionManager
) {

    fun startOrUpdateOverlay(intensityPercent: Int): OverlayResult {
        if (!permissionManager.canDrawOverlays()) {
            return OverlayResult.PermissionRequired(
                "Grant 'Display over other apps' permission to enable the Extra Dim overlay."
            )
        }

        val clamped = intensityPercent.coerceIn(0, MAX_OVERLAY_INTENSITY)
        val intent = Intent(context, DimOverlayService::class.java).apply {
            action = DimOverlayService.ACTION_START_OR_UPDATE
            putExtra(DimOverlayService.EXTRA_INTENSITY, clamped)
        }

        return try {
            ContextCompat.startForegroundService(context, intent)
            OverlayStateHolder.updateRunning(isRunning = true, intensityPercent = clamped)
            OverlayResult.Success
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Failed to start Extra Dim overlay service."
            OverlayStateHolder.reportError(msg)
            OverlayResult.Error(msg)
        }
    }

    fun updateIntensityIfRunning(intensityPercent: Int) {
        if (!OverlayStateHolder.state.value.isRunning) return
        if (!permissionManager.canDrawOverlays()) {
            stopOverlay()
            return
        }

        val clamped = intensityPercent.coerceIn(0, MAX_OVERLAY_INTENSITY)
        val intent = Intent(context, DimOverlayService::class.java).apply {
            action = DimOverlayService.ACTION_UPDATE_INTENSITY
            putExtra(DimOverlayService.EXTRA_INTENSITY, clamped)
        }
        try {
            context.startService(intent)
        } catch (_: Exception) {
            // If background start restriction hits, restart cleanly as foreground service
            startOrUpdateOverlay(clamped)
        }
    }

    fun stopOverlay() {
        val intent = Intent(context, DimOverlayService::class.java).apply {
            action = DimOverlayService.ACTION_STOP
        }
        try {
            context.stopService(intent)
        } catch (_: Exception) {
            // Safe cleanup if already stopped
        }
        OverlayStateHolder.updateRunning(isRunning = false, intensityPercent = 0)
    }

    companion object {
        const val MAX_OVERLAY_INTENSITY = 100
    }
}
