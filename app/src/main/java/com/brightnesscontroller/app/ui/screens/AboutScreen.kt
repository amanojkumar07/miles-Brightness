package com.brightnesscontroller.app.ui.screens

import android.os.Build
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brightnesscontroller.app.BuildConfig
import com.brightnesscontroller.app.ui.components.DashboardCard
import com.brightnesscontroller.app.ui.theme.BackgroundDark
import com.brightnesscontroller.app.ui.theme.CardElevatedDark
import com.brightnesscontroller.app.ui.theme.PrimaryViolet
import com.brightnesscontroller.app.ui.theme.SecondarySky
import com.brightnesscontroller.app.ui.theme.TextPrimary

@Composable
fun AboutScreen(
    hardwareLimitationNote: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
            Text(
                text = "About",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        DashboardCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(listOf(PrimaryViolet, SecondarySky))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrightnessHigh,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column {
                    Text(
                        text = "Brightness Controller",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME} • API ${Build.VERSION.SDK_INT}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Brightness Controller helps you protect your eyes in dark rooms with a safe, touch-through Extra Dim overlay (0–95%) and quickly jump to maximum permitted screen brightness using official Android APIs.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        DashboardCard {
            Text(
                text = "Privacy & Permissions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• No internet access permission required.\n" +
                    "• No analytics, tracking, or ads.\n" +
                    "• Preferences are stored locally on your device.\n" +
                    "• Overlay never captures touches, screenshots, or keyboard input.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        DashboardCard {
            Text(
                text = "Known Android Limitations",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = hardwareLimitationNote + "\n\n" +
                    "Android also restricts third-party apps from toggling the built-in system Extra Dim feature directly. Our overlay provides a safe, independent dimming layer capped at 95% opacity so your screen never turns completely unreadable.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
