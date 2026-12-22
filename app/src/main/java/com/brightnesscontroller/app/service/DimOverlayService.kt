package com.brightnesscontroller.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.brightnesscontroller.app.MainActivity
import com.brightnesscontroller.app.R
import com.brightnesscontroller.app.data.SettingsRepository
import com.brightnesscontroller.app.manager.OverlayStateHolder
import kotlin.math.roundToInt

class DimOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private lateinit var settingsRepository: SettingsRepository
    private var currentIntensity: Int = 45
    private var lastWasPureBlack: Boolean = false

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(applicationContext)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action

        if (action == ACTION_STOP) {
            turnOffAndStop()
            return START_NOT_STICKY
        }

        val requestedIntensity = intent?.getIntExtra(
            EXTRA_INTENSITY,
            settingsRepository.settings.value.dimIntensity
        ) ?: settingsRepository.settings.value.dimIntensity

        currentIntensity = requestedIntensity.coerceIn(0, MAX_INTENSITY)

        if (!Settings.canDrawOverlays(this)) {
            settingsRepository.setExtraDimEnabled(false)
            OverlayStateHolder.reportError("Overlay permission is required for Extra Dim.")
            stopForegroundSafely()
            stopSelf()
            return START_NOT_STICKY
        }

        promoteToForegroundSafely(currentIntensity)

        val shown = showOrUpdateOverlay(currentIntensity)
        if (shown) {
            val isPureBlack = currentIntensity >= MAX_INTENSITY
            if (isPureBlack && !lastWasPureBlack) {
                Toast.makeText(
                    applicationContext,
                    "Pure Black Screen ON • Double-tap anywhere to exit",
                    Toast.LENGTH_SHORT
                ).show()
            }
            lastWasPureBlack = isPureBlack

            settingsRepository.setDimIntensity(currentIntensity)
            settingsRepository.setExtraDimEnabled(true)
            OverlayStateHolder.updateRunning(isRunning = true, intensityPercent = currentIntensity)
        } else {
            settingsRepository.setExtraDimEnabled(false)
            stopForegroundSafely()
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    override fun onDestroy() {
        removeOverlaySafely()
        OverlayStateHolder.updateRunning(isRunning = false, intensityPercent = 0)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun turnOffAndStop() {
        lastWasPureBlack = false
        settingsRepository.setExtraDimEnabled(false)
        removeOverlaySafely()
        stopForegroundSafely()
        OverlayStateHolder.updateRunning(isRunning = false, intensityPercent = 0)
        stopSelf()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showOrUpdateOverlay(intensityPercent: Int): Boolean {
        val wm = windowManager ?: return false
        val isPureBlack = intensityPercent >= MAX_INTENSITY
        val alpha = if (isPureBlack) {
            MAX_ALPHA
        } else {
            ((intensityPercent.coerceIn(0, MAX_INTENSITY) / 100f) * 255f)
                .roundToInt()
                .coerceIn(0, MAX_ALPHA)
        }
        val dimColor = Color.argb(alpha, 0, 0, 0)

        return try {
            val params = createOverlayLayoutParams(isPureBlack)
            val existing = overlayView
            if (existing == null) {
                val gestureDetector = GestureDetector(
                    applicationContext,
                    object : GestureDetector.SimpleOnGestureListener() {
                        override fun onDoubleTap(e: MotionEvent): Boolean {
                            if (currentIntensity >= MAX_INTENSITY) {
                                turnOffAndStop()
                                return true
                            }
                            return false
                        }
                    }
                )

                val view = View(applicationContext).apply {
                    setBackgroundColor(dimColor)
                    isClickable = isPureBlack
                    isFocusable = isPureBlack
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    setOnTouchListener { _, event ->
                        if (currentIntensity >= MAX_INTENSITY) {
                            gestureDetector.onTouchEvent(event)
                            true
                        } else {
                            false
                        }
                    }
                }
                wm.addView(view, params)
                overlayView = view
            } else {
                existing.setBackgroundColor(dimColor)
                existing.isClickable = isPureBlack
                existing.isFocusable = isPureBlack
                wm.updateViewLayout(existing, params)
            }
            true
        } catch (e: Exception) {
            OverlayStateHolder.reportError(
                e.localizedMessage ?: "Unable to display overlay on this device."
            )
            false
        }
    }

    private fun createOverlayLayoutParams(isPureBlack: Boolean): WindowManager.LayoutParams {
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
        }

        val flags = if (isPureBlack) {
            // Pure Black (100%): intercept double-tap to exit safely & apply min hardware backlight.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        } else {
            // 0–99%: fully touch-through so normal phone interactions are never blocked.
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        }

        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            windowType,
            flags,
            if (isPureBlack) PixelFormat.OPAQUE else PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            screenBrightness = if (isPureBlack) {
                0.0f
            } else {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun removeOverlaySafely() {
        val view = overlayView ?: return
        try {
            windowManager?.removeViewImmediate(view)
        } catch (_: Exception) {
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
                // Already detached
            }
        } finally {
            overlayView = null
        }
    }

    private fun promoteToForegroundSafely(intensityPercent: Int) {
        val notification = buildNotification(intensityPercent)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            try {
                startForeground(NOTIFICATION_ID, notification)
            } catch (_: Exception) {
                // Non-fatal fallback
            }
        }
    }

    private fun stopForegroundSafely() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    private fun buildNotification(intensityPercent: Int): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, DimOverlayService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText = if (intensityPercent >= MAX_INTENSITY) {
            "Pure Black Screen (100%) • Double-tap screen or tap Turn OFF"
        } else {
            "Overlay intensity: $intensityPercent% • Touch-through active"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dim_notification)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(contentText)
            .setContentIntent(openAppPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                R.drawable.ic_dim_notification,
                getString(R.string.notification_action_off),
                stopPendingIntent
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START_OR_UPDATE = "com.brightnesscontroller.app.action.START_OR_UPDATE"
        const val ACTION_UPDATE_INTENSITY = "com.brightnesscontroller.app.action.UPDATE_INTENSITY"
        const val ACTION_STOP = "com.brightnesscontroller.app.action.STOP"
        const val EXTRA_INTENSITY = "extra_intensity"

        private const val CHANNEL_ID = "extra_dim_overlay_channel"
        private const val NOTIFICATION_ID = 1042
        private const val MAX_INTENSITY = 100
        private const val MAX_ALPHA = 255 // 100% pure #000000 black screen
    }
}
