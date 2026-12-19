package dev.shiqan.materialwidgets.widget.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings

/**
 * Transparent trampoline activity launched via `actionStartActivity` from widgets.
 * Using an Activity PendingIntent avoids Android 12+ Background Activity Launch restrictions
 * while letting us fall back across OEM-specific app/settings intents (Weather, Spotify/Music,
 * Battery, and Notification Access).
 */
class WidgetLaunchTrampolineActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val target = intent?.getStringExtra(EXTRA_TARGET)
            ?: intent?.data?.host
            ?: TARGET_WEATHER
        val preferredPackage = intent?.getStringExtra(EXTRA_PACKAGE_NAME)

        val candidates = when (target) {
            TARGET_CLOCK -> clockAppIntents()
            TARGET_WEATHER -> weatherAppIntents()
            TARGET_MUSIC -> musicAppIntents(preferredPackage)
            TARGET_BATTERY -> batterySettingsIntents()
            TARGET_NOTIFICATION_ACCESS -> notificationAccessIntents()
            else -> emptyList()
        }

        for (candidate in candidates) {
            val launched = try {
                startActivity(candidate)
                true
            } catch (_: Exception) {
                false
            }
            if (launched) break
        }

        finish()
    }

    private fun clockAppIntents(): List<Intent> = buildList {
        add(newTaskIntent(AlarmClock.ACTION_SHOW_ALARMS))
        for (pkg in CLOCK_PACKAGES) {
            packageManager.getLaunchIntentForPackage(pkg)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                add(it)
            }
        }
        add(newTaskIntent(AlarmClock.ACTION_SHOW_TIMERS))
        add(newTaskIntent(AlarmClock.ACTION_SET_ALARM))
    }

    private fun weatherAppIntents(): List<Intent> = buildList {
        add(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory("android.intent.category.APP_WEATHER")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
        )
        for (pkg in WEATHER_PACKAGES) {
            packageManager.getLaunchIntentForPackage(pkg)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                add(it)
            }
        }
        add(
            Intent(Intent.ACTION_VIEW, Uri.parse("dynact://velour/weather/ProxyActivity")).apply {
                setPackage("com.google.android.googlequicksearchbox")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
        )
        add(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=weather")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
        )
    }

    private fun musicAppIntents(preferredPackage: String?): List<Intent> = buildList {
        val packages = buildList {
            if (!preferredPackage.isNullOrBlank()) add(preferredPackage)
            add("com.spotify.music")
        }.distinct()

        for (pkg in packages) {
            packageManager.getLaunchIntentForPackage(pkg)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                add(it)
            }
        }
        add(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MUSIC)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
        )
    }

    private fun batterySettingsIntents(): List<Intent> = listOf(
        newTaskIntent(Intent.ACTION_POWER_USAGE_SUMMARY),
        newTaskIntent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
        newTaskIntent(Settings.ACTION_SETTINGS),
    )

    private fun notificationAccessIntents(): List<Intent> = listOf(
        newTaskIntent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
        newTaskIntent(Settings.ACTION_SETTINGS),
    )

    companion object {
        const val EXTRA_TARGET = "widget_launch_target"
        const val EXTRA_PACKAGE_NAME = "widget_launch_package"

        const val TARGET_CLOCK = "clock"
        const val TARGET_WEATHER = "weather"
        const val TARGET_MUSIC = "music"
        const val TARGET_BATTERY = "battery"
        const val TARGET_NOTIFICATION_ACCESS = "notification_access"

        internal val CLOCK_PACKAGES = listOf(
            "com.google.android.deskclock",
            "com.android.deskclock",
            "com.sec.android.app.clockpackage",
            "com.oneplus.deskclock",
            "com.coloros.alarmclock",
            "com.oplus.alarmclock",
            "com.android.BBKClock",
            "com.vivo.clock",
            "com.huawei.deskclock",
            "com.hihonor.deskclock",
            "com.asus.deskclock",
            "com.sonyericsson.organizer",
            "com.htc.android.worldclock",
            "com.lge.clock",
            "com.lenovo.deskclock",
            "cn.nubia.deskclock.preset",
            "com.amdroidalarmclock.amdroid",
            "com.urbandroid.sleep",
        )

        private val WEATHER_PACKAGES = listOf(
            "com.google.android.apps.weather",
            "com.sec.android.daemonapp",
            "org.breezyweather",
            "com.miui.weather2",
        )

        fun createIntent(
            context: Context,
            target: String,
            packageName: String? = null,
        ): Intent = Intent(context, WidgetLaunchTrampolineActivity::class.java).apply {
            val encodedPkg = packageName?.takeIf { it.isNotBlank() }?.let { "/$it" }.orEmpty()
            data = Uri.parse("materialwidgets://$target$encodedPkg")
            putExtra(EXTRA_TARGET, target)
            if (!packageName.isNullOrBlank()) {
                putExtra(EXTRA_PACKAGE_NAME, packageName)
            }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }
}
