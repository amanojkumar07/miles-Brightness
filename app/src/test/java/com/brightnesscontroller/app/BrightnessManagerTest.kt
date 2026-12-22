package com.brightnesscontroller.app

import com.brightnesscontroller.app.manager.BrightnessManager
import com.brightnesscontroller.app.manager.PresetManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrightnessManagerTest {

    @Test
    fun brightnessConversion_boundsAndMidpoints() {
        assertEquals(0, BrightnessManager.brightnessToPercent(0))
        assertEquals(50, BrightnessManager.brightnessToPercent(128))
        assertEquals(100, BrightnessManager.brightnessToPercent(255))
        assertEquals(100, BrightnessManager.brightnessToPercent(300))

        assertEquals(1, BrightnessManager.percentToBrightness(0))
        assertEquals(128, BrightnessManager.percentToBrightness(50))
        assertEquals(255, BrightnessManager.percentToBrightness(100))
    }

    @Test
    fun presets_containRequiredModesAndSafeDimCaps() {
        val manager = PresetManager()
        val ids = manager.presets.map { it.id }
        assertTrue(ids.contains("night"))
        assertTrue(ids.contains("reading"))
        assertTrue(ids.contains("normal"))
        assertTrue(ids.contains("extra_bright"))

        manager.presets.forEach { preset ->
            assertTrue("Dim intensity must be <= 100%", preset.dimIntensityPercent in 0..100)
            assertTrue("Brightness must be 1..100%", preset.brightnessPercent in 1..100)
        }
    }
}
