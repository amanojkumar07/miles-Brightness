package com.brightnesscontroller.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.brightnesscontroller.app.ui.components.PermissionExplanationDialog
import com.brightnesscontroller.app.ui.screens.AboutScreen
import com.brightnesscontroller.app.ui.screens.DashboardScreen
import com.brightnesscontroller.app.ui.screens.SettingsScreen
import com.brightnesscontroller.app.ui.state.BrightnessControllerViewModel
import com.brightnesscontroller.app.ui.theme.BackgroundDark
import com.brightnesscontroller.app.ui.theme.CardElevatedDark
import com.brightnesscontroller.app.ui.theme.PrimaryViolet
import com.brightnesscontroller.app.ui.theme.TextPrimary
import com.brightnesscontroller.app.ui.theme.BrightnessControllerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BrightnessControllerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BrightnessControllerTheme {
                BrightnessControllerApp(
                    viewModel = viewModel,
                    activity = this
                )
            }
        }
    }
}

private object Routes {
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

@Composable
private fun BrightnessControllerApp(
    viewModel: BrightnessControllerViewModel,
    activity: ComponentActivity
) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshSystemState()
    }

    // Refresh real system brightness & permission status whenever user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemState(attemptRestoreOverlay = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.statusMessage) {
        val message = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearStatusMessage()
    }

    state.pendingPermissionDialog?.let { dialogType ->
        PermissionExplanationDialog(
            type = dialogType,
            onConfirm = { viewModel.confirmPermissionDialog() },
            onDismiss = { viewModel.dismissPermissionDialog() }
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CardElevatedDark,
                    contentColor = TextPrimary,
                    actionColor = PrimaryViolet
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.DASHBOARD
            ) {
                composable(Routes.DASHBOARD) {
                    DashboardScreen(
                        state = state,
                        hardwareLimitationNote = viewModel.getHardwareLimitationNote(),
                        onBrightnessChange = { percent ->
                            viewModel.onBrightnessChanged(percent, activity.window)
                        },
                        onToggleExtraDim = { enabled ->
                            viewModel.toggleExtraDim(enabled)
                        },
                        onDimIntensityChange = { intensity ->
                            viewModel.onDimIntensityChanged(intensity)
                        },
                        onPureBlackClick = {
                            viewModel.activatePureBlack()
                        },
                        onExtraBrightClick = {
                            viewModel.activateExtraBright(activity.window)
                        },
                        onPresetClick = { preset ->
                            viewModel.applyPreset(preset, activity.window)
                        },
                        onResetClick = {
                            viewModel.resetDefaults(activity.window)
                        },
                        onOpenSettings = {
                            navController.navigate(Routes.SETTINGS)
                        },
                        onOpenAbout = {
                            navController.navigate(Routes.ABOUT)
                        },
                        onOpenNativeExtraDim = {
                            viewModel.openNativeExtraDimSettings()
                        },
                        onRequestWritePermission = {
                            viewModel.requestWriteSettingsDialog()
                        },
                        onRequestOverlayPermission = {
                            viewModel.requestOverlayPermissionDialog()
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onRequestWritePermission = {
                            viewModel.requestWriteSettingsDialog()
                        },
                        onRequestOverlayPermission = {
                            viewModel.requestOverlayPermissionDialog()
                        },
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onToggleAutoRestore = { enabled ->
                            viewModel.setAutoRestoreOverlay(enabled)
                        },
                        onOpenNativeExtraDim = {
                            viewModel.openNativeExtraDimSettings()
                        },
                        onOpenDisplaySettings = {
                            viewModel.openDisplaySettings()
                        },
                        onResetDefaults = {
                            viewModel.resetDefaults(activity.window)
                        }
                    )
                }

                composable(Routes.ABOUT) {
                    AboutScreen(
                        hardwareLimitationNote = viewModel.getHardwareLimitationNote(),
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
