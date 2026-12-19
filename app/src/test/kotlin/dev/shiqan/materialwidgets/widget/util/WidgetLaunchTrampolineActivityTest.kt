package dev.shiqan.materialwidgets.widget.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLaunchTrampolineActivityTest {

    @Test
    fun `clock target constant is clock`() {
        assertEquals("clock", WidgetLaunchTrampolineActivity.TARGET_CLOCK)
    }

    @Test
    fun `clock packages include major OEM skins`() {
        val packages = WidgetLaunchTrampolineActivity.CLOCK_PACKAGES
        assertTrue(packages.contains("com.google.android.deskclock"))
        assertTrue(packages.contains("com.android.deskclock"))
        assertTrue(packages.contains("com.sec.android.app.clockpackage"))
        assertTrue(packages.contains("com.oneplus.deskclock"))
        assertTrue(packages.contains("com.coloros.alarmclock"))
        assertTrue(packages.contains("com.oplus.alarmclock"))
    }
}
