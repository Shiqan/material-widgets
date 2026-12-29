# Material You Widgets

[![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)](#prerequisites)
[![Target SDK](https://img.shields.io/badge/targetSdk-36-3DDC84?logo=android&logoColor=white)](#prerequisites)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3%2B-7F52FF?logo=kotlin&logoColor=white)](#tech-stack--architecture)
[![Jetpack Glance](https://img.shields.io/badge/Jetpack-Glance-4285F4?logo=jetpackcompose&logoColor=white)](#tech-stack--architecture)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A modern, native Android widget pack built with **Kotlin**, **Jetpack Compose**, and **Jetpack Glance (`glance-material3`)**. Inspired by Material 3 Expressive design principles, all widgets dynamically inherit the system wallpaper color scheme (Monet) on Android 12+ and automatically adapt to **Light** and **Dark** themes.

<a href="https://play.google.com/store/apps/details?id=dev.shiqan.materialwidgets">
  <img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="72" />
</a>

[Features & Widgets](#features--widgets) · [Widget Gallery](#widget-gallery) · [Using the App](#using-the-app--permissions) · [Getting Started](#getting-started)

---

## Features & Widgets

- **Dynamic Material You Theming (`MaterialYouGlanceTheme`)**
  - Uses `GlanceTheme.colors` on Android 12+ (API 31+) to pull live system dynamic colors (`primaryContainer`, `secondaryContainer`, `tertiaryContainer`, `surfaceVariant`, etc.).
  - Provides a full Material 3 Light/Dark fallback palette (`ColorProviders`) for Android 8.0–11 (API 26–30).
  - Automatically responds to system light/dark mode toggles without manual reconfiguration.
- **Clock & Calendar Widgets**
  - Expressive scalloped / 4-sided cookie, 8-petal flower, squircle, circle, analog, dual-timezone world clock, and pill layout variations (`ClockAppWidget`, `AnalogClockAppWidget`, `FlowerAnalogClockAppWidget`, `SquircleClockAppWidget`, `WorldClockPillAppWidget`, `CircleClockAppWidget`, `CalendarCardAppWidget`, `WeekCalendarAppWidget`, `MonthCalendarAppWidget`, `DatePillAppWidget`, `DateClockPillAppWidget`, `ClockBatteryPillAppWidget`, `VerticalClockPillAppWidget`).
  - Responsive sizing (`SizeMode.Exact`) from compact `2x1` pills to `2x2` scalloped cookies, `4x1` week strips, and `4x3`+ monthly calendar grids.
  - Tap to launch the system Clock / Alarm or Calendar app.
- **Material You Weather Widgets**
  - Current temperature, condition icon, location, high/low range, sunrise/sunset, 4-day outlook, and interactive refresh/condition cycling (`WeatherAppWidget`, `WeatherForecastAppWidget`, `WeatherPillAppWidget`, `WeatherTiltedPillAppWidget`, `WeatherTiltedPillReverseAppWidget`).
  - Adapts across `2x2` (compact summary) and `4x2`+ (hourly / multi-day forecast & multi-metric pills for humidity, wind, UV, and sunrise/sunset).
- **Material You Music / Media Widgets**
  - Expressive album art header (and circular vinyl disc) with Material You tinted controls, track title, artist, progress indicator, and interactive Play/Pause, Next, Previous, and Favorite actions powered by `MediaSessionListenerService`, Glance `ActionCallback`, and `DataStore` (`MusicAppWidget`, `MusicPillAppWidget`, `MusicMinimalPillAppWidget`, `MusicMinimalPillReverseAppWidget`, `VinylMusicAppWidget`).
- **Battery & System Widgets**
  - Live battery status, circular progress ring gauge, storage, and RAM usage cards and pills (`BatteryAppWidget`, `BatteryRingAppWidget`, `StorageRamAppWidget`, `StoragePillAppWidget`, `RamPillAppWidget`).
- **Quick Buttons / Toggles**
  - One-tap home screen controls for **Wi-Fi**, **Mobile Data**, **Flashlight**, **Auto-Rotate**, **Bluetooth**, and **Ringer Mode** (**Ring**, **Vibrate**, **Mute**), plus a `2x2` **Quick Settings Bento** grid (`QuickToggleAppWidgets`, `QuickBentoAppWidget`, and `QuickSettingsTrampolineActivity`).

---

## Widget Gallery

All screenshots below are rendered in [`.github/screenshots/`](.github/screenshots) using Android 15's default **Material You** dynamic palette in both **Light** and **Dark** modes.

> [!NOTE]
> These colors are only from the emulator theme used to capture the gallery. On your device, every widget automatically inherits your own wallpaper's **Material You** color palette and adapts to **Light** and **Dark** mode (with a built-in Material 3 fallback on Android 8.0–11).

### Clock & Calendar
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Clock** | <img src=".github/screenshots/clock.png" alt="Clock (Light)" width="150" /> | <img src=".github/screenshots/clock-dark.png" alt="Clock (Dark)" width="150" /> |
| **Analog Clock** | <img src=".github/screenshots/analog-clock.png" alt="Analog Clock (Light)" width="150" /> | <img src=".github/screenshots/analog-clock-dark.png" alt="Analog Clock (Dark)" width="150" /> |
| **Flower Analog Clock** | <img src=".github/screenshots/flower-analog-clock.png" alt="Flower Analog Clock (Light)" width="150" /> | <img src=".github/screenshots/flower-analog-clock-dark.png" alt="Flower Analog Clock (Dark)" width="150" /> |
| **Squircle Clock** | <img src=".github/screenshots/squircle-clock.png" alt="Squircle Clock (Light)" width="150" /> | <img src=".github/screenshots/squircle-clock-dark.png" alt="Squircle Clock (Dark)" width="150" /> |
| **World Clock Pill** | <img src=".github/screenshots/world-clock-pill.png" alt="World Clock Pill (Light)" width="280" /> | <img src=".github/screenshots/world-clock-pill-dark.png" alt="World Clock Pill (Dark)" width="280" /> |
| **Circle Clock** | <img src=".github/screenshots/circle-clock.png" alt="Circle Clock (Light)" width="150" /> | <img src=".github/screenshots/circle-clock-dark.png" alt="Circle Clock (Dark)" width="150" /> |
| **Date Card** | <img src=".github/screenshots/calendar-card.png" alt="Date Card (Light)" width="150" /> | <img src=".github/screenshots/calendar-card-dark.png" alt="Date Card (Dark)" width="150" /> |
| **Week Calendar** | <img src=".github/screenshots/week-calendar.png" alt="Week Calendar (Light)" width="280" /> | <img src=".github/screenshots/week-calendar-dark.png" alt="Week Calendar (Dark)" width="280" /> |
| **Month Calendar** | <img src=".github/screenshots/month-calendar.png" alt="Month Calendar (Light)" width="280" /> | <img src=".github/screenshots/month-calendar-dark.png" alt="Month Calendar (Dark)" width="280" /> |
| **Clock & Battery Pill** | <img src=".github/screenshots/clock-battery-pill.png" alt="Clock and Battery Pill (Light)" width="210" /> | <img src=".github/screenshots/clock-battery-pill-dark.png" alt="Clock and Battery Pill (Dark)" width="210" /> |
| **Date Pill** | <img src=".github/screenshots/date-pill.png" alt="Date Pill (Light)" width="180" /> | <img src=".github/screenshots/date-pill-dark.png" alt="Date Pill (Dark)" width="180" /> |
| **Date & Clock Pill** | <img src=".github/screenshots/date-clock-pill.png" alt="Date and Clock Pill (Light)" width="280" /> | <img src=".github/screenshots/date-clock-pill-dark.png" alt="Date and Clock Pill (Dark)" width="280" /> |
| **Vertical Clock Pill** | <img src=".github/screenshots/vertical-clock-pill.png" alt="Vertical Clock Pill (Light)" width="150" /> | <img src=".github/screenshots/vertical-clock-pill-dark.png" alt="Vertical Clock Pill (Dark)" width="150" /> |

### Weather
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Weather** | <img src=".github/screenshots/weather.png" alt="Weather (Light)" width="150" /> | <img src=".github/screenshots/weather-dark.png" alt="Weather (Dark)" width="150" /> |
| **Weather Forecast** | <img src=".github/screenshots/weather-forecast.png" alt="Weather Forecast (Light)" width="280" /> | <img src=".github/screenshots/weather-forecast-dark.png" alt="Weather Forecast (Dark)" width="280" /> |
| **Tilted Weather Pill** | <img src=".github/screenshots/weather-tilted-pill.png" alt="Tilted Weather Pill (Light)" width="150" /> | <img src=".github/screenshots/weather-tilted-pill-dark.png" alt="Tilted Weather Pill (Dark)" width="150" /> |
| **Tilted Weather Pill (Reverse)** | <img src=".github/screenshots/weather-tilted-pill-reverse.png" alt="Tilted Weather Pill (Reverse, Light)" width="150" /> | <img src=".github/screenshots/weather-tilted-pill-reverse-dark.png" alt="Tilted Weather Pill (Reverse, Dark)" width="150" /> |
| **Weather Pill** | <img src=".github/screenshots/weather-pill.png" alt="Weather Pill (Light)" width="240" /> | <img src=".github/screenshots/weather-pill-dark.png" alt="Weather Pill (Dark)" width="240" /> |

### Music
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Music** | <img src=".github/screenshots/music.png" alt="Music (Light)" width="300" /> | <img src=".github/screenshots/music-dark.png" alt="Music (Dark)" width="300" /> |
| **Music Pill** | <img src=".github/screenshots/music-pill.png" alt="Music Pill (Light)" width="300" /> | <img src=".github/screenshots/music-pill-dark.png" alt="Music Pill (Dark)" width="300" /> |
| **Minimal Music Pill** | <img src=".github/screenshots/music-minimal-pill.png" alt="Minimal Music Pill (Light)" width="175" /> | <img src=".github/screenshots/music-minimal-pill-dark.png" alt="Minimal Music Pill (Dark)" width="175" /> |
| **Minimal Music Pill (Reverse)** | <img src=".github/screenshots/music-minimal-pill-reverse.png" alt="Minimal Music Pill (Reverse, Light)" width="175" /> | <img src=".github/screenshots/music-minimal-pill-reverse-dark.png" alt="Minimal Music Pill (Reverse, Dark)" width="175" /> |
| **Vinyl Music** | <img src=".github/screenshots/vinyl-music.png" alt="Vinyl Music (Light)" width="150" /> | <img src=".github/screenshots/vinyl-music-dark.png" alt="Vinyl Music (Dark)" width="150" /> |

### Battery & System
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Battery & Power** | <img src=".github/screenshots/battery.png" alt="Battery and Power (Light)" width="150" /> | <img src=".github/screenshots/battery-dark.png" alt="Battery and Power (Dark)" width="150" /> |
| **Battery Ring** | <img src=".github/screenshots/battery-ring.png" alt="Battery Ring (Light)" width="150" /> | <img src=".github/screenshots/battery-ring-dark.png" alt="Battery Ring (Dark)" width="150" /> |
| **Storage & RAM** | <img src=".github/screenshots/storage-ram.png" alt="Storage and RAM (Light)" width="150" /> | <img src=".github/screenshots/storage-ram-dark.png" alt="Storage and RAM (Dark)" width="150" /> |
| **Storage Pill** | <img src=".github/screenshots/storage-pill.png" alt="Storage Pill (Light)" width="175" /> | <img src=".github/screenshots/storage-pill-dark.png" alt="Storage Pill (Dark)" width="175" /> |
| **RAM Pill** | <img src=".github/screenshots/ram-pill.png" alt="RAM Pill (Light)" width="175" /> | <img src=".github/screenshots/ram-pill-dark.png" alt="RAM Pill (Dark)" width="175" /> |

### Quick Buttons

**Connectivity & Hardware**
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Wi-Fi** | <img src=".github/screenshots/wifi-toggle.png" alt="Quick Button: Wi-Fi (Light)" width="76" /> | <img src=".github/screenshots/wifi-toggle-dark.png" alt="Quick Button: Wi-Fi (Dark)" width="76" /> |
| **Mobile Data** | <img src=".github/screenshots/data-toggle.png" alt="Quick Button: Mobile Data (Light)" width="76" /> | <img src=".github/screenshots/data-toggle-dark.png" alt="Quick Button: Mobile Data (Dark)" width="76" /> |
| **Flashlight** | <img src=".github/screenshots/flashlight-toggle.png" alt="Quick Button: Flashlight (Light)" width="76" /> | <img src=".github/screenshots/flashlight-toggle-dark.png" alt="Quick Button: Flashlight (Dark)" width="76" /> |
| **Auto-Rotate** | <img src=".github/screenshots/rotate-toggle.png" alt="Quick Button: Auto-Rotate (Light)" width="76" /> | <img src=".github/screenshots/rotate-toggle-dark.png" alt="Quick Button: Auto-Rotate (Dark)" width="76" /> |
| **Bluetooth** | <img src=".github/screenshots/bluetooth-toggle.png" alt="Quick Button: Bluetooth (Light)" width="76" /> | <img src=".github/screenshots/bluetooth-toggle-dark.png" alt="Quick Button: Bluetooth (Dark)" width="76" /> |

**Sound & Ringer**
| Widget | Light | Dark |
| :--- | :---: | :---: |
| **Ringer Mode** | <img src=".github/screenshots/ringer-toggle.png" alt="Quick Button: Ringer Mode (Light)" width="76" /> | <img src=".github/screenshots/ringer-toggle-dark.png" alt="Quick Button: Ringer Mode (Dark)" width="76" /> |
| **Mute** | <img src=".github/screenshots/mute-toggle.png" alt="Quick Button: Mute (Light)" width="76" /> | <img src=".github/screenshots/mute-toggle-dark.png" alt="Quick Button: Mute (Dark)" width="76" /> |
| **Vibrate** | <img src=".github/screenshots/vibrate-toggle.png" alt="Quick Button: Vibrate (Light)" width="76" /> | <img src=".github/screenshots/vibrate-toggle-dark.png" alt="Quick Button: Vibrate (Dark)" width="76" /> |
| **Ring** | <img src=".github/screenshots/ring-toggle.png" alt="Quick Button: Ring (Light)" width="76" /> | <img src=".github/screenshots/ring-toggle-dark.png" alt="Quick Button: Ring (Dark)" width="76" /> |
| **Quick Settings Bento** | <img src=".github/screenshots/quick-bento.png" alt="Quick Settings Bento (Light)" width="150" /> | <img src=".github/screenshots/quick-bento-dark.png" alt="Quick Settings Bento (Dark)" width="150" /> |

---

## Using the App & Permissions

1. **Add widgets to your home screen**: Open the **Material You Widgets** companion app (`MainActivity`) to browse previews and pin widgets directly, or add them from your launcher's widget picker.
2. **Music / Media controls**: Grant **Notification Access** when prompted so `MediaSessionListenerService` can read active media metadata, album art, and playback state.
3. **Ringer & DND toggles**: Grant **Do Not Disturb Access** (`ACCESS_NOTIFICATION_POLICY`) if prompted when switching between Ring, Vibrate, and Mute modes.
4. **Weather updates**: Requires network access (`INTERNET` / `ACCESS_NETWORK_STATE`) to fetch live forecasts for your configured city.

### Permissions Breakdown

Material Widgets does **not** request Location, Advertising ID (`AD_ID`), Contacts, Storage, or any tracking permissions. Below is every permission present in the final release bundle, where it comes from, and why it is needed:

| Permission | Source | Why it is needed |
| :--- | :--- | :--- |
| `android.permission.INTERNET` | App manifest | Fetches live weather forecasts over HTTPS from [Open-Meteo](https://open-meteo.com/) for your manually configured city. |
| `android.permission.ACCESS_NETWORK_STATE` | App manifest | Checks whether the device has an active network connection before syncing weather data. |
| `android.permission.ACCESS_WIFI_STATE` | App manifest | Reads the current Wi-Fi enabled state for the Wi-Fi quick toggle and Quick Settings Bento widgets. |
| `android.permission.ACCESS_NOTIFICATION_POLICY` | App manifest (Optional) | Allows the Ringer Mode quick-toggle widgets to switch between Ring, Vibrate, and Silent/DND modes when tapped. |
| `android.permission.FOREGROUND_SERVICE` | Jetpack WorkManager | Merged by `androidx.work:work-runtime-ktx` to support expedited/long-running background widget sync workers when required by the OS. |
| `android.permission.RECEIVE_BOOT_COMPLETED` | Jetpack WorkManager | Merged by `androidx.work:work-runtime-ktx` so scheduled periodic widget updates (e.g., weather/Glance state) are rescheduled after a device reboot. |
| `android.permission.WAKE_LOCK` | Jetpack WorkManager | Merged by `androidx.work:work-runtime-ktx` to keep the CPU awake briefly while a background `CoroutineWorker` finishes updating widget state. |
| `dev.shiqan.materialwidgets.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | AndroidX Core | Auto-generated signature-level permission used by `androidx.core` on Android 13+ to keep internal dynamic broadcast receivers unexported from other apps. |
| `com.android.vending.CHECK_LICENSE` | Google Play Store | Not declared in the app source; automatically injected by Google Play during store distribution for Play Integrity / license verification. |

---

## Tech Stack & Architecture

- **Language:** Kotlin 2.3+ (`jvmToolchain(17)`)
- **Widget Framework:** [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance) (`androidx.glance:glance-appwidget` & `androidx.glance:glance-material3`)
- **In-App UI:** Jetpack Compose with Material 3 (`dynamicLightColorScheme` / `dynamicDarkColorScheme`)
- **State Persistence:** Jetpack DataStore Preferences (`PreferencesGlanceStateDefinition`)
- **Background Sync & Actions:** WorkManager (`CoroutineWorker`) & Glance `ActionCallback`
- **Memory Safety:** Two-stage `BitmapFactory` downsampling and `FileProvider` URI caching to stay well within Android's `RemoteViews` bitmap memory cap (`6 * W * H` bytes).

---

## Getting Started

### Prerequisites
- **Android Studio** Ladybug / Meerkat or newer (AGP 9.0+) or **[Android CLI](https://developer.android.com/tools/agents/android-cli)**
- **JDK 17** or newer
- **Android SDK** Platform 36 (`minSdk = 26`, `targetSdk = 36`)

### Create & Manage the Emulator (Android CLI)
The VS Code workspace tasks (`.vscode/tasks.json`) are configured to use the `medium_phone` Android Virtual Device (AVD). You can create and manage it using the `android` CLI:

```bash
# List available hardware profiles (optional)
android emulator create --list-profiles

# Create the default medium_phone AVD
android emulator create medium_phone

# Verify the AVD is created
android emulator list

# Start / stop the emulator from the terminal (or via VS Code Tasks)
android emulator start medium_phone
android emulator stop medium_phone
```

### Build & Run
Clone the repository and build the debug APK using the Gradle wrapper:

```bash
git clone https://github.com/Shiqan/material-widgets.git
cd material-widgets

# Assemble Debug APK
./gradlew assembleDebug

# Run Unit Tests
./gradlew testDebugUnitTest
```

On Windows PowerShell:
```powershell
.\gradlew.bat assembleDebug
```

---

## Contributing & Screenshots

- When adding a new widget, register its receiver and preview size in [`WidgetPreviewRegistry.kt`](app/src/main/kotlin/dev/shiqan/materialwidgets/widget/util/WidgetPreviewRegistry.kt) so it appears in the companion app and gallery tooling.
- Gallery screenshots in [`.github/screenshots/`](.github/screenshots) are rendered transparently against the Material You Light and Dark palettes; keep them in sync when updating widget visuals.

---

## License

This project is licensed under the [MIT License](LICENSE).
