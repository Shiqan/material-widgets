package dev.shiqan.materialwidgets.widget.util

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.emptyPreferences
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.CalendarCardAppWidget
import dev.shiqan.materialwidgets.widget.calendar.CalendarCardAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.CircleClockAppWidget
import dev.shiqan.materialwidgets.widget.calendar.CircleClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.DateClockPillAppWidget
import dev.shiqan.materialwidgets.widget.calendar.DateClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.DatePillAppWidget
import dev.shiqan.materialwidgets.widget.calendar.DatePillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.MonthCalendarAppWidget
import dev.shiqan.materialwidgets.widget.calendar.MonthCalendarAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.WeekCalendarAppWidget
import dev.shiqan.materialwidgets.widget.calendar.WeekCalendarAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.AnalogClockAppWidget
import dev.shiqan.materialwidgets.widget.clock.AnalogClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.ClockAppWidget
import dev.shiqan.materialwidgets.widget.clock.ClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.ClockBatteryPillAppWidget
import dev.shiqan.materialwidgets.widget.clock.ClockBatteryPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.FlowerAnalogClockAppWidget
import dev.shiqan.materialwidgets.widget.clock.FlowerAnalogClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.SquircleClockAppWidget
import dev.shiqan.materialwidgets.widget.clock.SquircleClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.VerticalClockPillAppWidget
import dev.shiqan.materialwidgets.widget.clock.VerticalClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.WorldClockPillAppWidget
import dev.shiqan.materialwidgets.widget.clock.WorldClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicAppWidget
import dev.shiqan.materialwidgets.widget.music.MusicAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillAppWidget
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillReverseAppWidget
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillReverseAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicPillAppWidget
import dev.shiqan.materialwidgets.widget.music.MusicPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.VinylMusicAppWidget
import dev.shiqan.materialwidgets.widget.music.VinylMusicAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.BatteryAppWidget
import dev.shiqan.materialwidgets.widget.system.BatteryAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.BatteryRingAppWidget
import dev.shiqan.materialwidgets.widget.system.BatteryRingAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.RamPillAppWidget
import dev.shiqan.materialwidgets.widget.system.RamPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.StoragePillAppWidget
import dev.shiqan.materialwidgets.widget.system.StoragePillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.StorageRamAppWidget
import dev.shiqan.materialwidgets.widget.system.StorageRamAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.BluetoothToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.BluetoothToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.DataToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.DataToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.FlashlightToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.FlashlightToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.MuteToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.MuteToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.QuickBentoAppWidget
import dev.shiqan.materialwidgets.widget.toggles.QuickBentoAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RingToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.RingToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RingerToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.RingerToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RotateToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.RotateToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.VibrateToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.VibrateToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.WifiToggleAppWidget
import dev.shiqan.materialwidgets.widget.toggles.WifiToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherAppWidget
import dev.shiqan.materialwidgets.widget.weather.WeatherAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherForecastAppWidget
import dev.shiqan.materialwidgets.widget.weather.WeatherForecastAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherPillAppWidget
import dev.shiqan.materialwidgets.widget.weather.WeatherPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillAppWidget
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillReverseAppWidget
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillReverseAppWidgetReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.reflect.KClass

data class WidgetPreviewSpec(
    val receiverClass: Class<out GlanceAppWidgetReceiver>,
    val previewSize: DpSize,
    val createWidget: () -> GlanceAppWidget,
)

object WidgetPreviewRegistry {
    val specs: List<WidgetPreviewSpec> = listOf(
        WidgetPreviewSpec(ClockAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { ClockAppWidget() },
        WidgetPreviewSpec(ClockBatteryPillAppWidgetReceiver::class.java, DpSize(240.dp, 140.dp)) { ClockBatteryPillAppWidget() },
        WidgetPreviewSpec(VerticalClockPillAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { VerticalClockPillAppWidget() },
        WidgetPreviewSpec(AnalogClockAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { AnalogClockAppWidget() },
        WidgetPreviewSpec(FlowerAnalogClockAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { FlowerAnalogClockAppWidget() },
        WidgetPreviewSpec(SquircleClockAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { SquircleClockAppWidget() },
        WidgetPreviewSpec(WorldClockPillAppWidgetReceiver::class.java, DpSize(320.dp, 88.dp)) { WorldClockPillAppWidget() },
        WidgetPreviewSpec(CalendarCardAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { CalendarCardAppWidget() },
        WidgetPreviewSpec(WeekCalendarAppWidgetReceiver::class.java, DpSize(320.dp, 120.dp)) { WeekCalendarAppWidget() },
        WidgetPreviewSpec(MonthCalendarAppWidgetReceiver::class.java, DpSize(320.dp, 240.dp)) { MonthCalendarAppWidget() },
        WidgetPreviewSpec(DateClockPillAppWidgetReceiver::class.java, DpSize(320.dp, 76.dp)) { DateClockPillAppWidget() },
        WidgetPreviewSpec(DatePillAppWidgetReceiver::class.java, DpSize(190.dp, 76.dp)) { DatePillAppWidget() },
        WidgetPreviewSpec(CircleClockAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { CircleClockAppWidget() },
        WidgetPreviewSpec(WeatherAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { WeatherAppWidget() },
        WidgetPreviewSpec(WeatherForecastAppWidgetReceiver::class.java, DpSize(320.dp, 150.dp)) { WeatherForecastAppWidget() },
        WidgetPreviewSpec(WeatherPillAppWidgetReceiver::class.java, DpSize(280.dp, 130.dp)) { WeatherPillAppWidget() },
        WidgetPreviewSpec(WeatherTiltedPillAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { WeatherTiltedPillAppWidget() },
        WidgetPreviewSpec(WeatherTiltedPillReverseAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { WeatherTiltedPillReverseAppWidget() },
        WidgetPreviewSpec(MusicAppWidgetReceiver::class.java, DpSize(280.dp, 140.dp)) { MusicAppWidget() },
        WidgetPreviewSpec(MusicPillAppWidgetReceiver::class.java, DpSize(320.dp, 64.dp)) { MusicPillAppWidget() },
        WidgetPreviewSpec(MusicMinimalPillAppWidgetReceiver::class.java, DpSize(190.dp, 76.dp)) { MusicMinimalPillAppWidget() },
        WidgetPreviewSpec(MusicMinimalPillReverseAppWidgetReceiver::class.java, DpSize(190.dp, 76.dp)) { MusicMinimalPillReverseAppWidget() },
        WidgetPreviewSpec(VinylMusicAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { VinylMusicAppWidget() },
        WidgetPreviewSpec(BatteryAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { BatteryAppWidget() },
        WidgetPreviewSpec(BatteryRingAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { BatteryRingAppWidget() },
        WidgetPreviewSpec(StorageRamAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { StorageRamAppWidget() },
        WidgetPreviewSpec(StoragePillAppWidgetReceiver::class.java, DpSize(190.dp, 76.dp)) { StoragePillAppWidget() },
        WidgetPreviewSpec(RamPillAppWidgetReceiver::class.java, DpSize(190.dp, 76.dp)) { RamPillAppWidget() },
        WidgetPreviewSpec(WifiToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { WifiToggleAppWidget() },
        WidgetPreviewSpec(DataToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { DataToggleAppWidget() },
        WidgetPreviewSpec(FlashlightToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { FlashlightToggleAppWidget() },
        WidgetPreviewSpec(RotateToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { RotateToggleAppWidget() },
        WidgetPreviewSpec(BluetoothToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { BluetoothToggleAppWidget() },
        WidgetPreviewSpec(RingerToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { RingerToggleAppWidget() },
        WidgetPreviewSpec(MuteToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { MuteToggleAppWidget() },
        WidgetPreviewSpec(VibrateToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { VibrateToggleAppWidget() },
        WidgetPreviewSpec(RingToggleAppWidgetReceiver::class.java, DpSize(76.dp, 76.dp)) { RingToggleAppWidget() },
        WidgetPreviewSpec(QuickBentoAppWidgetReceiver::class.java, DpSize(160.dp, 160.dp)) { QuickBentoAppWidget() },
    )

    private val specsByReceiver: Map<Class<out GlanceAppWidgetReceiver>, WidgetPreviewSpec> =
        specs.associateBy { it.receiverClass }

    fun specFor(receiverClass: Class<out GlanceAppWidgetReceiver>): WidgetPreviewSpec? =
        specsByReceiver[receiverClass]
}

/**
 * Requests the system launcher to pin [receiverClass], supplying a live Glance-composed
 * [RemoteViews] preview in [AppWidgetManager.EXTRA_APPWIDGET_PREVIEW] so the confirmation
 * sheet renders the actual widget instead of a generic placeholder.
 */
suspend fun requestPinGlanceWidget(
    context: Context,
    receiverClass: Class<out GlanceAppWidgetReceiver>,
): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appWidgetManager = AppWidgetManager.getInstance(context)
    if (!appWidgetManager.isRequestPinAppWidgetSupported) return false

    val spec = WidgetPreviewRegistry.specFor(receiverClass)
    if (spec != null) {
        val pinnedWithPreview = runCatching {
            val widget = spec.createWidget()
            val previewState = if (widget.stateDefinition != null) emptyPreferences() else null
            withContext(Dispatchers.Default) {
                GlanceAppWidgetManager(context).requestPinGlanceAppWidget(
                    receiver = receiverClass,
                    preview = widget,
                    previewSize = spec.previewSize,
                    previewState = previewState,
                )
            }
        }.getOrNull()
        if (pinnedWithPreview != null) return pinnedWithPreview
    }

    return appWidgetManager.requestPinAppWidget(ComponentName(context, receiverClass), null, null)
}

/**
 * Registers generated Glance widget previews with [GlanceAppWidgetManager] on Android 15+ (API 35+)
 * so the system widget picker shows live, widget-specific previews instead of placeholders.
 */
suspend fun publishAllWidgetPreviews(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    withContext(Dispatchers.Default) {
        val manager = GlanceAppWidgetManager(context)
        for (spec in WidgetPreviewRegistry.specs) {
            runCatching {
                manager.setWidgetPreviews(spec.receiverClass.kotlin)
            }
        }
    }
}

/**
 * Refreshes the generated launcher picker preview for a single widget receiver on Android 15+.
 */
suspend fun refreshWidgetPreview(
    context: Context,
    receiverClass: KClass<out GlanceAppWidgetReceiver>,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
    withContext(Dispatchers.Default) {
        runCatching {
            GlanceAppWidgetManager(context).setWidgetPreviews(receiverClass)
        }
    }
}
