# Privacy Policy — Material Widgets

**Effective date:** November 29, 2026

**Material Widgets** (`dev.shiqan.materialwidgets`) is an open-source Android home screen widget pack. Your privacy is respected by design: the app has **no ads, no analytics, no tracking SDKs, and no user accounts**.

## 1. Data Stored on Your Device
- Widget preferences (such as your configured weather city, widget styles, and cached widget state) are stored **locally on your device** using Android Jetpack DataStore.
- Cached media album artwork used for Music widgets is stored temporarily in the app's private cache directory and shared only with the Android system launcher via `FileProvider`.

## 2. Network Requests (Weather Widgets)
- Material Widgets does **not** request Android location permissions (`ACCESS_FINE_LOCATION` or `ACCESS_COARSE_LOCATION`).
- When you use a Weather widget, the app sends only the city name you enter (or the coordinates resolved from it) over **HTTPS** to the [Open-Meteo](https://open-meteo.com/) Geocoding and Forecast APIs (`geocoding-api.open-meteo.com` and `api.open-meteo.com`) to retrieve current conditions and hourly forecasts.
- No device identifiers, advertising IDs, or personal information are included in these requests.

## 3. Optional System Permissions & Special Access
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`)**: Optional. Used solely by `MediaSessionListenerService` to read active media playback state, track title/artist, and album art locally on your device so the Music widgets can display and control playback. Notification content is never transmitted off-device or stored in a database.
- **Do Not Disturb Access (`ACCESS_NOTIFICATION_POLICY`)**: Optional. Used solely by the Ringer Mode quick-toggle widgets to switch your device between Ring, Vibrate, and Silent modes when tapped.
- **Wi-Fi / Network State (`ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`)**: Used to display connectivity state and check network availability before fetching weather updates.

## 4. Data Sharing
Material Widgets does not sell, rent, or share your personal data with third parties. The only external network communication is the HTTPS weather request to Open-Meteo described above.

## 5. Contact
If you have questions about this privacy policy or the app's behavior, you can open an issue on the project repository:
https://github.com/Shiqan/material-widgets/issues
