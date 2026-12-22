package com.brightnesscontroller.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brightnesscontroller.app.ui.state.PermissionDialogType
import com.brightnesscontroller.app.ui.theme.BorderSubtle
import com.brightnesscontroller.app.ui.theme.CardDark
import com.brightnesscontroller.app.ui.theme.CardElevatedDark
import com.brightnesscontroller.app.ui.theme.PrimaryViolet
import com.brightnesscontroller.app.ui.theme.StatusSuccess
import com.brightnesscontroller.app.ui.theme.StatusSuccessSoft
import com.brightnesscontroller.app.ui.theme.StatusWarning
import com.brightnesscontroller.app.ui.theme.StatusWarningSoft
import com.brightnesscontroller.app.ui.theme.TextPrimary
import com.brightnesscontroller.app.ui.theme.TextSecondary

@Composable
fun DashboardCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSubtle,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    backgroundColor: Color,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = color,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
fun PermissionRowItem(
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardElevatedDark)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (granted) StatusSuccess else StatusWarning,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (granted) {
            StatusPill(
                text = "Granted",
                color = StatusSuccess,
                backgroundColor = StatusSuccessSoft
            )
        } else {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(10.dp),
                color = StatusWarningSoft,
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.5f))
            ) {
                Text(
                    text = actionLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = StatusWarning,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun PermissionExplanationDialog(
    type: PermissionDialogType,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val (title, body, buttonText) = when (type) {
        PermissionDialogType.WRITE_SETTINGS -> Triple(
            "Allow System Brightness Access",
            "Brightness Controller needs Android's 'Modify system settings' (WRITE_SETTINGS) permission to read and change your phone's real display brightness slider.\n\nNo personal data is accessed. On the next screen, toggle 'Allow modifying system settings' ON.",
            "Open Settings"
        )
        PermissionDialogType.OVERLAY -> Triple(
            "Allow Extra Dim Overlay",
            "To dim your display darker than Android's minimum hardware brightness, Brightness Controller draws a touch-through translucent black overlay using 'Display over other apps' (SYSTEM_ALERT_WINDOW).\n\nAll touches pass directly through to apps underneath, and a notification provides an instant Turn OFF button.",
            "Open Settings"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(buttonText, color = TextPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not now", color = TextSecondary)
            }
        }
    )
}
