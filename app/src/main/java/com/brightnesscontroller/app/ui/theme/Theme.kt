package com.brightnesscontroller.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BrightnessColorScheme = darkColorScheme(
    primary = PrimaryViolet,
    onPrimary = TextPrimary,
    primaryContainer = PrimaryVioletSoft,
    onPrimaryContainer = TextPrimary,
    secondary = SecondarySky,
    onSecondary = BackgroundDark,
    secondaryContainer = SecondarySkySoft,
    onSecondaryContainer = TextPrimary,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardElevatedDark,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = StatusDanger,
    onError = TextPrimary
)

@Composable
fun BrightnessControllerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BrightnessColorScheme,
        typography = AppTypography,
        content = content
    )
}
