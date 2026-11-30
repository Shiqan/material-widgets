package dev.shiqan.materialwidgets.widget.clock

import android.content.Context
import android.text.format.DateFormat
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.calendarViewIntent
import dev.shiqan.materialwidgets.widget.util.isPreviewPin
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class SquircleClockAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SquircleClockAppWidget()
}

/**
 * 2x2 Expressive Squircle Digital Clock Widget:
 * - Soft superellipse squircle (`primaryContainer`, 38dp corner radius)
 * - Oversized stacked Hours (`onPrimaryContainer`) & Minutes (`primary`)
 * - Compact date pill at bottom-right (tap opens Calendar; tap time toggles 12/24h)
 */
class SquircleClockAppWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val packageName = if (isPreviewPin(context, id)) null else context.packageName
        val default24Hour = DateFormat.is24HourFormat(context)

        provideContent {
            val prefs = currentState<Preferences>()
            val use24Hour = prefs[ClockAppWidget.KEY_USE_24_HOUR] ?: default24Hour
            MaterialYouGlanceTheme {
                SquircleClockWidgetContent(
                    use24Hour = use24Hour,
                    packageName = packageName,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val default24Hour = DateFormat.is24HourFormat(context)
        provideContent {
            MaterialYouGlanceTheme {
                SquircleClockWidgetContent(
                    use24Hour = default24Hour,
                    packageName = null,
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
        showWidgetErrorFallback(context, appWidgetId, "Squircle clock error")
    }
}

class ToggleSquircleClockFormatAction : BaseToggleClockFormatAction(::SquircleClockAppWidget)

@Composable
fun SquircleClockWidgetContent(
    use24Hour: Boolean = false,
    packageName: String? = null,
    now: LocalDateTime = LocalDateTime.now(),
) {
    val size = LocalSize.current
    val cardSize = size.width.coerceAtMost(size.height)
    val hourPattern = if (use24Hour) "HH" else "hh"
    val hourText = now.format(DateTimeFormatter.ofPattern(hourPattern, Locale.getDefault()))
    val minuteText = now.format(DateTimeFormatter.ofPattern("mm", Locale.getDefault()))
    val dateText = now.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())).uppercase()

    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Column(
            modifier = GlanceModifier
                .size(cardSize)
                .appWidgetBackground()
                .background(GlanceTheme.colors.primaryContainer)
                .cornerRadius(38.dp)
                .clickable(actionRunCallback<ToggleSquircleClockFormatAction>())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (packageName != null) {
                val hourViews = RemoteViews(packageName, R.layout.widget_date_clock_pill_hour).apply {
                    setCharSequence(R.id.widget_text_clock_hour, "setFormat12Hour", hourPattern)
                    setCharSequence(R.id.widget_text_clock_hour, "setFormat24Hour", hourPattern)
                    setTextViewTextSize(R.id.widget_text_clock_hour, TypedValue.COMPLEX_UNIT_SP, 44f)
                }
                val minuteViews = RemoteViews(packageName, R.layout.widget_date_clock_pill_minute).apply {
                    setTextViewTextSize(R.id.widget_text_clock_minute, TypedValue.COMPLEX_UNIT_SP, 44f)
                }
                AndroidRemoteViews(remoteViews = hourViews)
                AndroidRemoteViews(remoteViews = minuteViews)
            } else {
                Text(
                    text = hourText,
                    style = TextStyle(
                        color = GlanceTheme.colors.onPrimaryContainer,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = minuteText,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            Row(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.surface)
                    .cornerRadius(12.dp)
                    .clickable(actionStartActivity(calendarViewIntent()))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = dateText,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun SquircleClockWidgetPreview() {
    MaterialYouGlanceTheme {
        SquircleClockWidgetContent()
    }
}
