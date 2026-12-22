package com.brightnesscontroller.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brightnesscontroller.app.manager.BrightnessPreset
import com.brightnesscontroller.app.ui.components.DashboardCard
import com.brightnesscontroller.app.ui.components.StatusPill
import com.brightnesscontroller.app.ui.state.BrightnessUiState
import com.brightnesscontroller.app.ui.theme.BackgroundDark
import com.brightnesscontroller.app.ui.theme.BorderSubtle
import com.brightnesscontroller.app.ui.theme.CardElevatedDark
import com.brightnesscontroller.app.ui.theme.PrimaryViolet
import com.brightnesscontroller.app.ui.theme.PrimaryVioletSoft
import com.brightnesscontroller.app.ui.theme.SecondarySky
import com.brightnesscontroller.app.ui.theme.SecondarySkySoft
import com.brightnesscontroller.app.ui.theme.StatusDanger
import com.brightnesscontroller.app.ui.theme.StatusDangerSoft
import com.brightnesscontroller.app.ui.theme.StatusSuccess
import com.brightnesscontroller.app.ui.theme.StatusSuccessSoft
import com.brightnesscontroller.app.ui.theme.StatusWarning
import com.brightnesscontroller.app.ui.theme.StatusWarningSoft
import com.brightnesscontroller.app.ui.theme.TextMuted
import com.brightnesscontroller.app.ui.theme.TextPrimary
import com.brightnesscontroller.app.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    state: BrightnessUiState,
    hardwareLimitationNote: String,
    onBrightnessChange: (Int) -> Unit,
    onToggleExtraDim: (Boolean) -> Unit,
    onDimIntensityChange: (Int) -> Unit,
    onPureBlackClick: () -> Unit,
    onExtraBrightClick: () -> Unit,
    onPresetClick: (BrightnessPreset) -> Unit,
    onResetClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenNativeExtraDim: () -> Unit,
    onRequestWritePermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PrimaryViolet, SecondarySky)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.BrightnessHigh,
                    contentDescription = "Brightness Controller",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Brightness Controller",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Precision Display & Extra Dim",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardElevatedDark)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = TextPrimary
                )
            }
        }

        // Current Mode Indicator Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = "Mode: ${state.currentModeLabel}",
                color = SecondarySky,
                backgroundColor = SecondarySkySoft,
                icon = Icons.Rounded.Tune
            )
            if (state.overlayActuallyRunning) {
                StatusPill(
                    text = "Overlay ${state.dimIntensityPercent}%",
                    color = PrimaryViolet,
                    backgroundColor = PrimaryVioletSoft,
                    icon = Icons.Rounded.DarkMode
                )
            } else if (state.isAtMaxBrightness) {
                StatusPill(
                    text = "Max Level",
                    color = StatusSuccess,
                    backgroundColor = StatusSuccessSoft,
                    icon = Icons.Rounded.Bolt
                )
            }
        }

        // Main Brightness Card
        DashboardCard(
            borderColor = if (state.isAtMaxBrightness) SecondarySky.copy(alpha = 0.5f) else BorderSubtle
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "SYSTEM BRIGHTNESS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SecondarySky,
                            letterSpacing = 1.1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${state.brightnessPercent}%",
                        style = MaterialTheme.typography.displayLarge
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Raw: ${state.rawBrightness} / 255",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.isAutoBrightness) {
                        StatusPill(
                            text = "Adaptive ON",
                            color = StatusWarning,
                            backgroundColor = StatusWarningSoft
                        )
                    } else {
                        StatusPill(
                            text = "Manual",
                            color = StatusSuccess,
                            backgroundColor = StatusSuccessSoft
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = state.brightnessPercent.toFloat(),
                onValueChange = { onBrightnessChange(it.toInt()) },
                valueRange = 1f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = SecondarySky,
                    activeTrackColor = SecondarySky,
                    inactiveTrackColor = CardElevatedDark
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrightnessLow,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Min 1%", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Max 100%", style = MaterialTheme.typography.bodySmall)
                    Icon(
                        imageVector = Icons.Rounded.BrightnessHigh,
                        contentDescription = null,
                        tint = SecondarySky,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (!state.permissionStatus.writeSettingsGranted) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    onClick = onRequestWritePermission,
                    shape = RoundedCornerShape(12.dp),
                    color = StatusWarningSoft,
                    border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = StatusWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tap to grant 'Modify system settings' for real system-wide brightness control.",
                            style = MaterialTheme.typography.bodySmall.copy(color = StatusWarning),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Extra Dim Card (Highest Priority Feature)
        val dimBorder by animateColorAsState(
            targetValue = if (state.extraDimEnabled) PrimaryViolet.copy(alpha = 0.8f) else BorderSubtle,
            label = "dimBorder"
        )
        DashboardCard(borderColor = dimBorder) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (state.extraDimEnabled) PrimaryVioletSoft else CardElevatedDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = if (state.extraDimEnabled) PrimaryViolet else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Extra Dim Overlay",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (state.overlayActuallyRunning) {
                            "Active • Touch-through black filter"
                        } else {
                            "Dim below minimum hardware brightness"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = state.extraDimEnabled,
                    onCheckedChange = onToggleExtraDim,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryViolet,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = CardElevatedDark,
                        uncheckedBorderColor = BorderSubtle
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Overlay Intensity",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${state.dimIntensityPercent}%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = if (state.extraDimEnabled) PrimaryViolet else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Slider(
                value = state.dimIntensityPercent.toFloat(),
                onValueChange = { onDimIntensityChange(it.toInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryViolet,
                    activeTrackColor = PrimaryViolet,
                    inactiveTrackColor = CardElevatedDark
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0% (Clear)", style = MaterialTheme.typography.bodySmall)
                Text("100% (Pure Black)", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onPureBlackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = TextPrimary
                ),
                border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.DarkMode,
                    contentDescription = null,
                    tint = PrimaryViolet,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Black Screen (100% • Double-tap to exit)",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onToggleExtraDim(false) },
                    enabled = state.extraDimEnabled || state.overlayActuallyRunning,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (state.extraDimEnabled) StatusDanger.copy(alpha = 0.7f) else BorderSubtle
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (state.extraDimEnabled) StatusDangerSoft else Color.Transparent,
                        contentColor = if (state.extraDimEnabled) StatusDanger else TextMuted
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Turn OFF")
                }

                if (state.permissionStatus.nativeExtraDimSettingsAvailable) {
                    OutlinedButton(
                        onClick = onOpenNativeExtraDim,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("Android Native", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            if (!state.permissionStatus.overlayGranted) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onRequestOverlayPermission,
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryVioletSoft,
                    border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Requires 'Display over other apps' permission. Tap to review and allow.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                    )
                }
            }
        }

        // Extra Bright Card
        DashboardCard(
            borderColor = if (state.isAtMaxBrightness) SecondarySky else BorderSubtle
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Extra Bright",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (state.isAtMaxBrightness) {
                            "Display is at maximum permitted level (100%)"
                        } else {
                            "Disables dim overlay & jumps to 100% brightness"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (state.isAtMaxBrightness) {
                    StatusPill(
                        text = "MAX ON",
                        color = StatusSuccess,
                        backgroundColor = StatusSuccessSoft
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onExtraBrightClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isAtMaxBrightness) SecondarySky else PrimaryViolet,
                    contentColor = if (state.isAtMaxBrightness) BackgroundDark else TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isAtMaxBrightness) "Maximum Brightness Active" else "Activate Extra Bright (Max)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (state.isAtMaxBrightness) BackgroundDark else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(14.dp)
                )
                Text(
                    text = hardwareLimitationNote,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Quick Presets Grid
        DashboardCard {
            Text(
                text = "Quick Presets",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "One-tap profiles combining system brightness and overlay dim.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))

            val chunked = state.presets.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chunked.forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            PresetTile(
                                preset = preset,
                                selected = state.activePresetId == preset.id,
                                onClick = { onPresetClick(preset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Permission Status Summary
        DashboardCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Permission Status",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Manage",
                    style = MaterialTheme.typography.labelLarge.copy(color = SecondarySky),
                    modifier = Modifier.clickable(onClick = onOpenSettings)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactPermissionChip(
                    label = "Write Settings",
                    granted = state.permissionStatus.writeSettingsGranted,
                    onClick = onRequestWritePermission,
                    modifier = Modifier.weight(1f)
                )
                CompactPermissionChip(
                    label = "Overlay",
                    granted = state.permissionStatus.overlayGranted,
                    onClick = onRequestOverlayPermission,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Footer Controls: Reset & About
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onResetClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
            OutlinedButton(
                onClick = onOpenAbout,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("About")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PresetTile(
    preset: BrightnessPreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (preset.id) {
        "night" -> Icons.Rounded.NightsStay
        "reading" -> Icons.Rounded.MenuBook
        "normal" -> Icons.Rounded.LightMode
        "extra_bright" -> Icons.Rounded.AutoAwesome
        else -> Icons.Rounded.Tune
    }

    val accentColor = when (preset.id) {
        "night" -> PrimaryViolet
        "extra_bright" -> SecondarySky
        else -> if (selected) SecondarySky else TextSecondary
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) PrimaryVioletSoft else CardElevatedDark,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else BorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = preset.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
            )
        }
    }
}

@Composable
private fun CompactPermissionChip(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (granted) StatusSuccessSoft else StatusWarningSoft,
        border = BorderStroke(
            1.dp,
            if (granted) StatusSuccess.copy(alpha = 0.4f) else StatusWarning.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (granted) StatusSuccess else StatusWarning)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = if (granted) "Granted" else "Tap to allow",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        color = if (granted) StatusSuccess else StatusWarning
                    )
                )
            }
        }
    }
}
