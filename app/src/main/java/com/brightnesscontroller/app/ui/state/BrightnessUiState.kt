package com.brightnesscontroller.app.ui.state

import android.app.Application
import android.view.Window
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brightnesscontroller.app.data.SettingsRepository
import com.brightnesscontroller.app.manager.BrightnessManager
import com.brightnesscontroller.app.manager.BrightnessPreset
import com.brightnesscontroller.app.manager.BrightnessResult
import com.brightnesscontroller.app.manager.OverlayManager
import com.brightnesscontroller.app.manager.OverlayResult
import com.brightnesscontroller.app.manager.OverlayStateHolder
import com.brightnesscontroller.app.manager.PermissionManager
import com.brightnesscontroller.app.manager.PermissionStatus
import com.brightnesscontroller.app.manager.PresetManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PermissionDialogType {
    WRITE_SETTINGS,
    OVERLAY
}

data class BrightnessUiState(
    val brightnessPercent: Int = 50,
    val rawBrightness: Int = 128,
    val isAutoBrightness: Boolean = false,
    val extraDimEnabled: Boolean = false,
    val overlayActuallyRunning: Boolean = false,
    val dimIntensityPercent: Int = 45,
    val activePresetId: String = "normal",
    val autoRestoreOverlay: Boolean = true,
    val permissionStatus: PermissionStatus = PermissionStatus(
        writeSettingsGranted = false,
        overlayGranted = false,
        notificationsGranted = true,
        foregroundServiceSupported = true,
        nativeExtraDimSettingsAvailable = false
    ),
    val presets: List<BrightnessPreset> = emptyList(),
    val statusMessage: String? = null,
    val pendingPermissionDialog: PermissionDialogType? = null
) {
    val isAtMaxBrightness: Boolean get() = brightnessPercent >= 99 && !extraDimEnabled
    val currentModeLabel: String
        get() = when {
            activePresetId == "night" -> "Night Mode"
            activePresetId == "reading" -> "Reading Mode"
            activePresetId == "extra_bright" -> "Extra Bright"
            activePresetId == "normal" -> "Normal Mode"
            extraDimEnabled -> "Extra Dim Active"
            else -> "Manual Mode"
        }
}

class BrightnessControllerViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    val permissionManager = PermissionManager(application)
    private val brightnessManager = BrightnessManager(application, permissionManager)
    private val overlayManager = OverlayManager(application, permissionManager)
    private val presetManager = PresetManager()

    private val _uiState = MutableStateFlow(
        BrightnessUiState(
            presets = presetManager.presets
        )
    )
    val uiState: StateFlow<BrightnessUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            OverlayStateHolder.state.collect { runtime ->
                _uiState.update { state ->
                    state.copy(
                        overlayActuallyRunning = runtime.isRunning,
                        statusMessage = runtime.lastError ?: state.statusMessage
                    )
                }
            }
        }
        refreshSystemState(attemptRestoreOverlay = true)
    }

    fun refreshSystemState(attemptRestoreOverlay: Boolean = false) {
        val perms = permissionManager.getStatus()
        val raw = brightnessManager.getCurrentBrightness()
        val percent = BrightnessManager.brightnessToPercent(raw)
        val isAuto = brightnessManager.isAutoBrightnessEnabled()
        val saved = settingsRepository.settings.value

        if (attemptRestoreOverlay &&
            saved.autoRestoreOverlay &&
            saved.extraDimEnabled &&
            perms.overlayGranted &&
            !OverlayStateHolder.state.value.isRunning
        ) {
            overlayManager.startOrUpdateOverlay(saved.dimIntensity)
        }

        // If overlay permission was revoked externally, disable the saved flag cleanly
        if (!perms.overlayGranted && saved.extraDimEnabled) {
            settingsRepository.setExtraDimEnabled(false)
            overlayManager.stopOverlay()
        }

        val currentSaved = settingsRepository.settings.value
        _uiState.update {
            it.copy(
                brightnessPercent = percent,
                rawBrightness = raw,
                isAutoBrightness = isAuto,
                extraDimEnabled = currentSaved.extraDimEnabled,
                dimIntensityPercent = currentSaved.dimIntensity,
                activePresetId = currentSaved.activePresetId,
                autoRestoreOverlay = currentSaved.autoRestoreOverlay,
                permissionStatus = perms,
                overlayActuallyRunning = OverlayStateHolder.state.value.isRunning
            )
        }
    }

    fun onBrightnessChanged(percent: Int, window: Window?) {
        val clamped = percent.coerceIn(1, 100)
        val raw = BrightnessManager.percentToBrightness(clamped)

        _uiState.update {
            it.copy(
                brightnessPercent = clamped,
                rawBrightness = raw,
                activePresetId = "manual"
            )
        }
        settingsRepository.setLastManualBrightness(raw)
        settingsRepository.setActivePresetId("manual")

        when (val result = brightnessManager.setSystemBrightness(raw)) {
            is BrightnessResult.Success -> {
                _uiState.update {
                    it.copy(
                        brightnessPercent = result.percent,
                        rawBrightness = result.brightnessValue,
                        isAutoBrightness = false
                    )
                }
                // Release window override when real system write works
                if (window != null) {
                    brightnessManager.applyWindowBrightness(window, null)
                }
            }
            is BrightnessResult.PermissionRequired -> {
                // Provide smooth in-app preview fallback while prompting clearly
                if (window != null) {
                    brightnessManager.applyWindowBrightness(window, clamped)
                }
                _uiState.update {
                    it.copy(statusMessage = "Preview mode: grant Modify system settings for system-wide brightness.")
                }
            }
            is BrightnessResult.Error -> {
                _uiState.update { it.copy(statusMessage = result.message) }
            }
        }
    }

    fun requestWriteSettingsDialog() {
        _uiState.update { it.copy(pendingPermissionDialog = PermissionDialogType.WRITE_SETTINGS) }
    }

    fun requestOverlayPermissionDialog() {
        _uiState.update { it.copy(pendingPermissionDialog = PermissionDialogType.OVERLAY) }
    }

    fun dismissPermissionDialog() {
        _uiState.update { it.copy(pendingPermissionDialog = null) }
    }

    fun confirmPermissionDialog() {
        val type = _uiState.value.pendingPermissionDialog
        _uiState.update { it.copy(pendingPermissionDialog = null) }
        when (type) {
            PermissionDialogType.WRITE_SETTINGS -> permissionManager.openWriteSettings()
            PermissionDialogType.OVERLAY -> permissionManager.openOverlayPermissionSettings()
            null -> Unit
        }
    }

    fun toggleExtraDim(enabled: Boolean) {
        if (!enabled) {
            overlayManager.stopOverlay()
            settingsRepository.setExtraDimEnabled(false)
            _uiState.update {
                it.copy(
                    extraDimEnabled = false,
                    overlayActuallyRunning = false,
                    activePresetId = if (it.activePresetId == "night" || it.activePresetId == "reading") {
                        "manual"
                    } else {
                        it.activePresetId
                    },
                    statusMessage = "Extra Dim overlay turned OFF."
                )
            }
            return
        }

        if (!permissionManager.canDrawOverlays()) {
            _uiState.update {
                it.copy(pendingPermissionDialog = PermissionDialogType.OVERLAY)
            }
            return
        }

        val intensity = _uiState.value.dimIntensityPercent.coerceIn(0, OverlayManager.MAX_OVERLAY_INTENSITY)
        when (val result = overlayManager.startOrUpdateOverlay(intensity)) {
            is OverlayResult.Success -> {
                settingsRepository.setExtraDimEnabled(true)
                _uiState.update {
                    it.copy(
                        extraDimEnabled = true,
                        overlayActuallyRunning = true,
                        statusMessage = "Extra Dim active at $intensity% (touch-through enabled)."
                    )
                }
            }
            is OverlayResult.PermissionRequired -> {
                _uiState.update {
                    it.copy(pendingPermissionDialog = PermissionDialogType.OVERLAY)
                }
            }
            is OverlayResult.Error -> {
                _uiState.update { it.copy(statusMessage = result.message) }
            }
        }
    }

    fun onDimIntensityChanged(intensityPercent: Int) {
        val clamped = intensityPercent.coerceIn(0, OverlayManager.MAX_OVERLAY_INTENSITY)
        settingsRepository.setDimIntensity(clamped)
        _uiState.update { it.copy(dimIntensityPercent = clamped) }
        if (_uiState.value.extraDimEnabled) {
            overlayManager.updateIntensityIfRunning(clamped)
        }
    }

    fun activatePureBlack() {
        if (!permissionManager.canDrawOverlays()) {
            _uiState.update {
                it.copy(pendingPermissionDialog = PermissionDialogType.OVERLAY)
            }
            return
        }

        when (val result = overlayManager.startOrUpdateOverlay(OverlayManager.MAX_OVERLAY_INTENSITY)) {
            is OverlayResult.Success -> {
                settingsRepository.setDimIntensity(OverlayManager.MAX_OVERLAY_INTENSITY)
                settingsRepository.setExtraDimEnabled(true)
                _uiState.update {
                    it.copy(
                        extraDimEnabled = true,
                        overlayActuallyRunning = true,
                        dimIntensityPercent = OverlayManager.MAX_OVERLAY_INTENSITY,
                        statusMessage = "Pure Black Screen (100%) active. Double-tap anywhere to exit."
                    )
                }
            }
            is OverlayResult.PermissionRequired -> {
                _uiState.update {
                    it.copy(pendingPermissionDialog = PermissionDialogType.OVERLAY)
                }
            }
            is OverlayResult.Error -> {
                _uiState.update { it.copy(statusMessage = result.message) }
            }
        }
    }

    fun activateExtraBright(window: Window?) {
        // Turn off overlay first so display reaches true maximum clarity
        if (_uiState.value.extraDimEnabled || OverlayStateHolder.state.value.isRunning) {
            overlayManager.stopOverlay()
            settingsRepository.setExtraDimEnabled(false)
        }

        settingsRepository.setActivePresetId("extra_bright")

        when (val result = brightnessManager.setExtraBright()) {
            is BrightnessResult.Success -> {
                if (window != null) {
                    brightnessManager.applyWindowBrightness(window, null)
                }
                _uiState.update {
                    it.copy(
                        brightnessPercent = result.percent,
                        rawBrightness = result.brightnessValue,
                        isAutoBrightness = false,
                        extraDimEnabled = false,
                        overlayActuallyRunning = false,
                        activePresetId = "extra_bright",
                        statusMessage = "Maximum permitted brightness set (100% / 255). Hardware caps apply."
                    )
                }
            }
            is BrightnessResult.PermissionRequired -> {
                if (window != null) {
                    brightnessManager.applyWindowBrightness(window, 100)
                }
                _uiState.update {
                    it.copy(
                        extraDimEnabled = false,
                        overlayActuallyRunning = false,
                        activePresetId = "extra_bright",
                        pendingPermissionDialog = PermissionDialogType.WRITE_SETTINGS,
                        statusMessage = result.message
                    )
                }
            }
            is BrightnessResult.Error -> {
                _uiState.update {
                    it.copy(
                        extraDimEnabled = false,
                        overlayActuallyRunning = false,
                        statusMessage = result.message
                    )
                }
            }
        }
    }

    fun applyPreset(preset: BrightnessPreset, window: Window?) {
        if (preset.id == "extra_bright") {
            activateExtraBright(window)
            return
        }

        settingsRepository.setActivePresetId(preset.id)
        settingsRepository.setDimIntensity(preset.dimIntensityPercent)

        val brightnessResult = brightnessManager.setSystemBrightnessPercent(preset.brightnessPercent)
        when (brightnessResult) {
            is BrightnessResult.Success -> {
                if (window != null) brightnessManager.applyWindowBrightness(window, null)
                _uiState.update {
                    it.copy(
                        brightnessPercent = brightnessResult.percent,
                        rawBrightness = brightnessResult.brightnessValue,
                        isAutoBrightness = false
                    )
                }
            }
            is BrightnessResult.PermissionRequired -> {
                if (window != null) brightnessManager.applyWindowBrightness(window, preset.brightnessPercent)
            }
            is BrightnessResult.Error -> Unit
        }

        if (preset.extraDimEnabled) {
            if (permissionManager.canDrawOverlays()) {
                overlayManager.startOrUpdateOverlay(preset.dimIntensityPercent)
                settingsRepository.setExtraDimEnabled(true)
                _uiState.update {
                    it.copy(
                        extraDimEnabled = true,
                        overlayActuallyRunning = true,
                        dimIntensityPercent = preset.dimIntensityPercent,
                        activePresetId = preset.id,
                        statusMessage = "${preset.title} applied."
                    )
                }
            } else {
                settingsRepository.setExtraDimEnabled(false)
                _uiState.update {
                    it.copy(
                        extraDimEnabled = false,
                        dimIntensityPercent = preset.dimIntensityPercent,
                        activePresetId = preset.id,
                        pendingPermissionDialog = PermissionDialogType.OVERLAY,
                        statusMessage = "Overlay permission needed to complete ${preset.title}."
                    )
                }
            }
        } else {
            overlayManager.stopOverlay()
            settingsRepository.setExtraDimEnabled(false)
            _uiState.update {
                it.copy(
                    extraDimEnabled = false,
                    overlayActuallyRunning = false,
                    dimIntensityPercent = preset.dimIntensityPercent,
                    activePresetId = preset.id,
                    statusMessage = "${preset.title} applied."
                )
            }
        }
    }

    fun setAutoRestoreOverlay(enabled: Boolean) {
        settingsRepository.setAutoRestoreOverlay(enabled)
        _uiState.update {
            it.copy(
                autoRestoreOverlay = enabled,
                statusMessage = if (enabled) "Overlay state will restore when reopened." else "Overlay auto-restore disabled."
            )
        }
    }

    fun resetDefaults(window: Window?) {
        overlayManager.stopOverlay()
        settingsRepository.resetAll()
        if (window != null) {
            brightnessManager.applyWindowBrightness(window, null)
        }
        val result = brightnessManager.setSystemBrightness(BrightnessManager.DEFAULT_BRIGHTNESS)
        val raw = if (result is BrightnessResult.Success) result.brightnessValue else brightnessManager.getCurrentBrightness()
        val percent = BrightnessManager.brightnessToPercent(raw)
        _uiState.update {
            it.copy(
                brightnessPercent = percent,
                rawBrightness = raw,
                extraDimEnabled = false,
                overlayActuallyRunning = false,
                dimIntensityPercent = 45,
                activePresetId = "normal",
                autoRestoreOverlay = true,
                statusMessage = "Reset to Normal (50% brightness, Extra Dim OFF)."
            )
        }
    }

    fun openNativeExtraDimSettings() {
        val opened = permissionManager.openNativeExtraDimSettings()
        if (!opened) {
            _uiState.update {
                it.copy(statusMessage = "Native Android Extra Dim settings screen is unavailable on this device.")
            }
        }
    }

    fun openDisplaySettings() {
        permissionManager.openDisplaySettings()
    }

    fun getHardwareLimitationNote(): String = brightnessManager.getHardwareLimitationNote()

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
