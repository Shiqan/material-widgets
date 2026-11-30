package dev.shiqan.materialwidgets.widget.toggles

import android.bluetooth.BluetoothManager
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.launchNewTaskActivity
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback

class QuickBentoAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickBentoAppWidget()
}

/**
 * 2x2 Quick Settings Bento Grid Widget:
 * - Rounded card (`secondaryContainer`) housing 4 chunky Material You toggle tiles:
 *   Wi-Fi, Bluetooth, Flashlight, and Ringer Mode.
 */
class QuickBentoAppWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val systemWifi = readWifi(context)
        val systemBt = readBluetooth(context)
        val systemRinger = readRinger(context)

        provideContent {
            val prefs = currentState<Preferences>()
            val wifiOn = prefs[KEY_BENTO_WIFI] ?: systemWifi
            val btOn = prefs[KEY_BENTO_BT] ?: systemBt
            val torchOn = prefs[KEY_BENTO_TORCH] ?: false
            val ringerMode = prefs[KEY_BENTO_RINGER] ?: systemRinger

            MaterialYouGlanceTheme {
                QuickBentoWidgetContent(
                    wifiOn = wifiOn,
                    btOn = btOn,
                    torchOn = torchOn,
                    ringerMode = ringerMode,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent {
            MaterialYouGlanceTheme {
                QuickBentoWidgetContent(
                    wifiOn = true,
                    btOn = true,
                    torchOn = false,
                    ringerMode = AudioManager.RINGER_MODE_NORMAL,
                )
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        showWidgetErrorFallback(context, appWidgetId, "Quick bento error")
    }

    private fun readWifi(context: Context): Boolean = try {
        context.applicationContext.getSystemService(WifiManager::class.java)?.isWifiEnabled ?: true
    } catch (_: Exception) {
        true
    }

    private fun readBluetooth(context: Context): Boolean = try {
        context.getSystemService(BluetoothManager::class.java)?.adapter?.isEnabled ?: true
    } catch (_: Exception) {
        true
    }

    private fun readRinger(context: Context): Int = try {
        context.getSystemService(AudioManager::class.java)?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
    } catch (_: Exception) {
        AudioManager.RINGER_MODE_NORMAL
    }

    companion object {
        val KEY_BENTO_WIFI = booleanPreferencesKey("bento_wifi_on")
        val KEY_BENTO_BT = booleanPreferencesKey("bento_bt_on")
        val KEY_BENTO_TORCH = booleanPreferencesKey("bento_torch_on")
        val KEY_BENTO_RINGER = intPreferencesKey("bento_ringer_mode")
    }
}

class BentoWifiAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[QuickBentoAppWidget.KEY_BENTO_WIFI] = !(prefs[QuickBentoAppWidget.KEY_BENTO_WIFI] ?: true)
        }
        launchNewTaskActivity(context, Settings.Panel.ACTION_WIFI)
        QuickBentoAppWidget().update(context, glanceId)
    }
}

class BentoBluetoothAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[QuickBentoAppWidget.KEY_BENTO_BT] = !(prefs[QuickBentoAppWidget.KEY_BENTO_BT] ?: true)
        }
        launchNewTaskActivity(context, Settings.ACTION_BLUETOOTH_SETTINGS)
        QuickBentoAppWidget().update(context, glanceId)
    }
}

class BentoTorchAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        var nextState = true
        updateAppWidgetState(context, glanceId) { prefs ->
            nextState = !(prefs[QuickBentoAppWidget.KEY_BENTO_TORCH] ?: false)
            prefs[QuickBentoAppWidget.KEY_BENTO_TORCH] = nextState
        }
        try {
            val cameraManager = context.getSystemService(CameraManager::class.java)
            val cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, nextState)
            }
        } catch (_: Exception) {
        }
        QuickBentoAppWidget().update(context, glanceId)
    }
}

class BentoRingerAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val audioManager = context.getSystemService(AudioManager::class.java)
        val currentSystemMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        var nextMode = AudioManager.RINGER_MODE_VIBRATE
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[QuickBentoAppWidget.KEY_BENTO_RINGER] ?: currentSystemMode
            nextMode = when (current) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            prefs[QuickBentoAppWidget.KEY_BENTO_RINGER] = nextMode
        }
        try {
            audioManager?.ringerMode = nextMode
        } catch (_: Exception) {
        }
        QuickBentoAppWidget().update(context, glanceId)
    }
}

@Composable
fun QuickBentoWidgetContent(
    wifiOn: Boolean = true,
    btOn: Boolean = true,
    torchOn: Boolean = false,
    ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
) {
    val size = LocalSize.current
    val cardSize = size.width.coerceAtMost(size.height)

    val (ringerIcon, ringerActive) = when (ringerMode) {
        AudioManager.RINGER_MODE_VIBRATE -> R.drawable.ic_toggle_ringer_vibrate to true
        AudioManager.RINGER_MODE_SILENT -> R.drawable.ic_toggle_ringer_silent to false
        else -> R.drawable.ic_toggle_ringer_normal to true
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Column(
            modifier = GlanceModifier
                .size(cardSize)
                .appWidgetBackground()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(28.dp)
                .padding(10.dp),
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
            ) {
                BentoTile(
                    iconRes = R.drawable.ic_toggle_wifi,
                    contentDescription = "Wi-Fi",
                    isActive = wifiOn,
                    onClick = actionRunCallback<BentoWifiAction>(),
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                BentoTile(
                    iconRes = R.drawable.ic_toggle_bluetooth,
                    contentDescription = "Bluetooth",
                    isActive = btOn,
                    onClick = actionRunCallback<BentoBluetoothAction>(),
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
            ) {
                BentoTile(
                    iconRes = R.drawable.ic_toggle_flashlight,
                    contentDescription = "Flashlight",
                    isActive = torchOn,
                    onClick = actionRunCallback<BentoTorchAction>(),
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                BentoTile(
                    iconRes = ringerIcon,
                    contentDescription = "Ringer Mode",
                    isActive = ringerActive,
                    onClick = actionRunCallback<BentoRingerAction>(),
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun BentoTile(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    isActive: Boolean,
    onClick: Action,
    modifier: GlanceModifier = GlanceModifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(
                if (isActive) GlanceTheme.colors.primaryContainer else GlanceTheme.colors.surface,
            )
            .cornerRadius(20.dp)
            .clickable(onClick),
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(
                if (isActive) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurfaceVariant,
            ),
            modifier = GlanceModifier.size(26.dp),
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun QuickBentoWidgetPreview() {
    MaterialYouGlanceTheme {
        QuickBentoWidgetContent()
    }
}
