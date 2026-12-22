package com.brightnesscontroller.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brightnesscontroller.app.ui.components.DashboardCard
import com.brightnesscontroller.app.ui.components.PermissionRowItem
import com.brightnesscontroller.app.ui.state.BrightnessUiState
import com.brightnesscontroller.app.ui.theme.BackgroundDark
import com.brightnesscontroller.app.ui.theme.BorderSubtle
import com.brightnesscontroller.app.ui.theme.CardElevatedDark
import com.brightnesscontroller.app.ui.theme.PrimaryViolet
import com.brightnesscontroller.app.ui.theme.StatusDanger
import com.brightnesscontroller.app.ui.theme.TextPrimary
import com.brightnesscontroller.app.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: BrightnessUiState,
    onBack: () -> Unit,
    onRequestWritePermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onToggleAutoRestore: (Boolean) -> Unit,
    onOpenNativeExtraDim: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onResetDefaults: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardElevatedDark)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Permissions, overlay & system controls",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Permissions Section
        DashboardCard {
            Text(
                text = "Required Android Permissions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Brightness Controller uses official Android permissions only. Tap any pending item to view why it is needed.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionRowItem(
                    title = "Modify System Settings",
                    description = "WRITE_SETTINGS • Real system brightness control",
                    granted = state.permissionStatus.writeSettingsGranted,
                    actionLabel = "Allow",
                    onActionClick = onRequestWritePermission
                )
                PermissionRowItem(
                    title = "Display Over Other Apps",
                    description = "SYSTEM_ALERT_WINDOW • Extra Dim overlay",
                    granted = state.permissionStatus.overlayGranted,
                    actionLabel = "Allow",
                    onActionClick = onRequestOverlayPermission
                )
                PermissionRowItem(
                    title = "Notifications",
                    description = "POST_NOTIFICATIONS • Quick Turn OFF control",
                    granted = state.permissionStatus.notificationsGranted,
                    actionLabel = "Allow",
                    onActionClick = onRequestNotificationPermission
                )
            }
        }

        // Behavior Section
        DashboardCard {
            Text(
                text = "Overlay Behavior",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Auto-restore Extra Dim",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Restore your previous overlay intensity when reopening the app.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = state.autoRestoreOverlay,
                    onCheckedChange = onToggleAutoRestore,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = PrimaryViolet,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = CardElevatedDark,
                        uncheckedBorderColor = BorderSubtle
                    )
                )
            }
        }

        // Native System Shortcuts
        DashboardCard {
            Text(
                text = "System Display Shortcuts",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Note: Third-party apps cannot toggle Android's built-in Extra Dim switch directly via public APIs. This overlay runs independently, and you can jump to Android's native settings below when supported.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (state.permissionStatus.nativeExtraDimSettingsAvailable) {
                OutlinedButton(
                    onClick = onOpenNativeExtraDim,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Text("Open Android Native Extra Dim")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = onOpenDisplaySettings,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Text("Open Android Display Settings")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Reset Section
        DashboardCard {
            Text(
                text = "Reset App Preferences",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Stops the Extra Dim overlay, resets intensity to 45%, and restores Normal mode (50% brightness).",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset All to Defaults")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
