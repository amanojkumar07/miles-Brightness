# Brightness Controller

A complete **Android application** (Kotlin, Jetpack Compose, Material 3) paired with a **React + Vite website** ready for **Firebase Hosting**.

## Features

- **Extra Dim Overlay (0–95%)**: Uses Android `WindowManager` with touch-through flags (`FLAG_NOT_FOCUSABLE`, `FLAG_NOT_TOUCHABLE`) and a foreground service (`DimOverlayService`) so normal phone touches pass directly underneath while dimming below the minimum hardware brightness.
- **Extra Bright Mode**: Disables any active overlay and sets `Settings.System.SCREEN_BRIGHTNESS` to the maximum permitted value (`255` / `100%`), with honest notes about hardware/HBM limits.
- **Manual Brightness Control**: Real-time slider with percentage and raw (`1–255`) display.
- **Quick Presets**: One-tap profiles for **Night Mode**, **Reading Mode**, **Normal Mode**, and **Extra Bright**.
- **Permission Management**: Clear explanation dialogs before opening Android Settings for `WRITE_SETTINGS`, `SYSTEM_ALERT_WINDOW`, and `POST_NOTIFICATIONS`.
- **Web Dashboard**: Responsive 6-page React + Vite site matching the app's dark palette (`#080B14`, `#151A28`, `#8B5CF6`, `#38BDF8`) with an interactive phone preview and APK download page.

## Project Structure

```
.
├── app/                              # Native Android app (Kotlin + Compose)
│   ├── build.gradle.kts
│   └── src/main/java/com/brightnesscontroller/app/
│       ├── MainActivity.kt
│       ├── data/SettingsRepository.kt
│       ├── manager/
│       │   ├── BrightnessManager.kt
│       │   ├── OverlayManager.kt
│       │   ├── PermissionManager.kt
│       │   └── PresetManager.kt
│       ├── service/DimOverlayService.kt
│       └── ui/
│           ├── components/CommonComponents.kt
│           ├── screens/
│           │   ├── AboutScreen.kt
│           │   ├── DashboardScreen.kt
│           │   └── SettingsScreen.kt
│           ├── state/BrightnessUiState.kt
│           └── theme/
├── gradle/                           # Version catalog & wrapper config
├── website/                          # React + Vite Firebase-ready site
│   ├── firebase.json
│   ├── .firebaserc
│   ├── vite.config.js
│   ├── public/downloads/             # Place app-debug.apk here
│   └── src/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Build Android App

```powershell
# Using Android Studio's embedded JDK if JAVA_HOME is not set globally:
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

Expected APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Build & Deploy Website (Firebase Hosting)

```powershell
cd website
npm install
npm run build
firebase login
firebase init hosting   # Choose your Firebase project; set public directory to "dist"
firebase deploy --only hosting
```

To enable live APK downloads on the website, copy the built APK into `website/public/downloads/app-debug.apk` and run `npm run build` again before deploying.

## Required Android Permissions

- `WRITE_SETTINGS` — Read and adjust real system brightness.
- `SYSTEM_ALERT_WINDOW` — Display the touch-through Extra Dim overlay above other apps.
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` — Keep the overlay service reliable while switching apps.
- `POST_NOTIFICATIONS` (Android 13+) — Ongoing notification with a quick **Turn OFF** button.

## Known Limitations

- Standard Android apps cannot exceed the hardware backlight ceiling (`255`). Peak outdoor boost (High Brightness Mode) is controlled solely by the device manufacturer's firmware.
- Third-party apps cannot directly toggle Android 12+'s built-in system Extra Dim switch; our overlay operates independently and provides a shortcut to the native screen when available.
