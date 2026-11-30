package dev.shiqan.materialwidgets.widget.util

import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import dev.shiqan.materialwidgets.widget.calendar.CalendarCardAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.CircleClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.DateClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.DatePillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.MonthCalendarAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.calendar.WeekCalendarAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.AnalogClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.ClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.ClockBatteryPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.FlowerAnalogClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.SquircleClockAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.VerticalClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.clock.WorldClockPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicMinimalPillReverseAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.MusicPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.music.VinylMusicAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.BatteryAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.BatteryRingAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.RamPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.StoragePillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.system.StorageRamAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.BluetoothToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.DataToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.FlashlightToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.MuteToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.QuickBentoAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RingToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RingerToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.RotateToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.VibrateToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.toggles.WifiToggleAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherForecastAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillAppWidgetReceiver
import dev.shiqan.materialwidgets.widget.weather.WeatherTiltedPillReverseAppWidgetReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetPreviewRegistryTest {

    private val expectedReceivers: Set<Class<out GlanceAppWidgetReceiver>> = setOf(
        ClockAppWidgetReceiver::class.java,
        ClockBatteryPillAppWidgetReceiver::class.java,
        VerticalClockPillAppWidgetReceiver::class.java,
        AnalogClockAppWidgetReceiver::class.java,
        FlowerAnalogClockAppWidgetReceiver::class.java,
        SquircleClockAppWidgetReceiver::class.java,
        WorldClockPillAppWidgetReceiver::class.java,
        CalendarCardAppWidgetReceiver::class.java,
        WeekCalendarAppWidgetReceiver::class.java,
        MonthCalendarAppWidgetReceiver::class.java,
        DateClockPillAppWidgetReceiver::class.java,
        DatePillAppWidgetReceiver::class.java,
        CircleClockAppWidgetReceiver::class.java,
        WeatherAppWidgetReceiver::class.java,
        WeatherForecastAppWidgetReceiver::class.java,
        WeatherPillAppWidgetReceiver::class.java,
        WeatherTiltedPillAppWidgetReceiver::class.java,
        WeatherTiltedPillReverseAppWidgetReceiver::class.java,
        MusicAppWidgetReceiver::class.java,
        MusicPillAppWidgetReceiver::class.java,
        MusicMinimalPillAppWidgetReceiver::class.java,
        MusicMinimalPillReverseAppWidgetReceiver::class.java,
        VinylMusicAppWidgetReceiver::class.java,
        BatteryAppWidgetReceiver::class.java,
        BatteryRingAppWidgetReceiver::class.java,
        StorageRamAppWidgetReceiver::class.java,
        StoragePillAppWidgetReceiver::class.java,
        RamPillAppWidgetReceiver::class.java,
        WifiToggleAppWidgetReceiver::class.java,
        DataToggleAppWidgetReceiver::class.java,
        FlashlightToggleAppWidgetReceiver::class.java,
        RotateToggleAppWidgetReceiver::class.java,
        BluetoothToggleAppWidgetReceiver::class.java,
        RingerToggleAppWidgetReceiver::class.java,
        MuteToggleAppWidgetReceiver::class.java,
        VibrateToggleAppWidgetReceiver::class.java,
        RingToggleAppWidgetReceiver::class.java,
        QuickBentoAppWidgetReceiver::class.java,
    )

    @Test
    fun registryCoversAllWidgetsWithoutDuplicates() {
        val registered = WidgetPreviewRegistry.specs.map { it.receiverClass }
        assertEquals(expectedReceivers.size, registered.size)
        assertEquals(expectedReceivers, registered.toSet())
    }

    @Test
    fun specLookupReturnsMatchingSpecForEveryRegisteredReceiver() {
        for (spec in WidgetPreviewRegistry.specs) {
            assertEquals(spec, WidgetPreviewRegistry.specFor(spec.receiverClass))
            assertTrue(spec.previewSize.width > 0.dp)
            assertTrue(spec.previewSize.height > 0.dp)
        }
        assertNull(WidgetPreviewRegistry.specFor(GlanceAppWidgetReceiver::class.java))
    }

    @Test
    fun everyWidgetConfiguresResponsivePreviewSizeModeMatchingItsRegistrySize() {
        for (spec in WidgetPreviewRegistry.specs) {
            val widget = spec.createWidget()
            assertNotNull(widget)
            val previewMode = widget.previewSizeMode as? SizeMode.Responsive
            assertNotNull(
                "Expected SizeMode.Responsive previewSizeMode for ${spec.receiverClass.simpleName}",
                previewMode,
            )
            assertTrue(
                "Expected previewSize ${spec.previewSize} in ${spec.receiverClass.simpleName}.previewSizeMode",
                previewMode!!.sizes.contains(spec.previewSize),
            )
            assertEquals(SizeMode.Exact, widget.sizeMode)
        }
    }

    @Test
    fun everyReceiverCreatesMatchingWidgetClass() {
        for (spec in WidgetPreviewRegistry.specs) {
            val receiver = spec.receiverClass.getDeclaredConstructor().newInstance()
            val expectedWidgetClass = spec.createWidget()::class.java
            assertEquals(expectedWidgetClass, receiver.glanceAppWidget::class.java)
        }
    }
}
