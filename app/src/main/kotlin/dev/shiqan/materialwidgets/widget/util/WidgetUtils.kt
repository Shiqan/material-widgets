package dev.shiqan.materialwidgets.widget.util

import android.appwidget.AppWidgetManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.annotation.DrawableRes
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.background
import androidx.glance.unit.ColorProvider

/**
 * Returns true when [id] represents a launcher pin-preview rather than a placed widget instance.
 */
suspend fun isPreviewPin(context: Context, id: GlanceId): Boolean = runCatching {
    GlanceAppWidgetManager(context).getAppWidgetId(id) == AppWidgetManager.INVALID_APPWIDGET_ID
}.getOrDefault(false)

/**
 * Builds a [Intent.ACTION_VIEW] intent targeting the system Calendar at the current time.
 */
fun calendarViewIntent(): Intent = Intent(Intent.ACTION_VIEW).apply {
    data = ContentUris.withAppendedId(
        CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(),
        System.currentTimeMillis(),
    )
    flags = Intent.FLAG_ACTIVITY_NEW_TASK
}

/**
 * Builds an intent to open the device's Clock app via [WidgetLaunchTrampolineActivity],
 * falling back across standard AlarmClock actions and OEM-specific clock packages.
 */
fun clockAppIntent(context: Context): Intent = WidgetLaunchTrampolineActivity.createIntent(
    context = context,
    target = WidgetLaunchTrampolineActivity.TARGET_CLOCK,
)

/**
 * Builds an [Intent] with [Intent.FLAG_ACTIVITY_NEW_TASK] for [action].
 */
fun newTaskIntent(action: String): Intent = Intent(action).apply {
    flags = Intent.FLAG_ACTIVITY_NEW_TASK
}

/**
 * Best-effort launch of an activity [action] in a new task, ignoring missing activity handlers.
 */
fun launchNewTaskActivity(context: Context, action: String) {
    try {
        context.startActivity(newTaskIntent(action))
    } catch (_: Exception) {
    }
}

/**
 * Applies a tinted scalloped vector drawable as the Glance background.
 */
fun GlanceModifier.scallopedBackground(
    @DrawableRes drawableRes: Int,
    color: ColorProvider,
): GlanceModifier = background(
    imageProvider = ImageProvider(drawableRes),
    colorFilter = ColorFilter.tint(color),
)
