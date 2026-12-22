package com.brightnesscontroller.app.manager

data class BrightnessPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val brightnessPercent: Int,
    val extraDimEnabled: Boolean,
    val dimIntensityPercent: Int
)

class PresetManager {

    val presets: List<BrightnessPreset> = listOf(
        BrightnessPreset(
            id = "night",
            title = "Night Mode",
            subtitle = "Ultra low + 65% dim",
            brightnessPercent = 5,
            extraDimEnabled = true,
            dimIntensityPercent = 65
        ),
        BrightnessPreset(
            id = "reading",
            title = "Reading Mode",
            subtitle = "Soft 28% + 22% dim",
            brightnessPercent = 28,
            extraDimEnabled = true,
            dimIntensityPercent = 22
        ),
        BrightnessPreset(
            id = "normal",
            title = "Normal Mode",
            subtitle = "Balanced 55% clear",
            brightnessPercent = 55,
            extraDimEnabled = false,
            dimIntensityPercent = 0
        ),
        BrightnessPreset(
            id = "extra_bright",
            title = "Extra Bright",
            subtitle = "Max 100% hardware limit",
            brightnessPercent = 100,
            extraDimEnabled = false,
            dimIntensityPercent = 0
        )
    )

    fun findById(id: String): BrightnessPreset? = presets.firstOrNull { it.id == id }
}
