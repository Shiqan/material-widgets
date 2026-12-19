package dev.shiqan.materialwidgets.widget.clock

import android.content.Context
import android.text.format.DateFormat
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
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
import dev.shiqan.materialwidgets.widget.util.clockAppIntent
import dev.shiqan.materialwidgets.widget.util.isPreviewPin
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class WorldClockCity(
    val label: String,
    val zoneId: String,
)

val WORLD_CLOCK_CITIES = listOf(
    WorldClockCity("Tokyo", "Asia/Tokyo"),
    WorldClockCity("New York", "America/New_York"),
    WorldClockCity("London", "Europe/London"),
    WorldClockCity("San Francisco", "America/Los_Angeles"),
    WorldClockCity("Sydney", "Australia/Sydney"),
    WorldClockCity("Paris", "Europe/Paris"),
    WorldClockCity("Seoul", "Asia/Seoul"),
    WorldClockCity("Singapore", "Asia/Singapore"),
)

class WorldClockPillAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WorldClockPillAppWidget()
}

/**
 * 4x1 / 4x2 Dual Timezone World Clock Pill:
 * - Left pill (`secondaryContainer`): Local city & live time (tap opens Clock/Alarms)
 * - Right pill (`tertiaryContainer`): Second world city, relative hour offset, & live time (tap cycles cities)
 */
class WorldClockPillAppWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(320.dp, 88.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val packageName = if (isPreviewPin(context, id)) null else context.packageName
        val default24Hour = DateFormat.is24HourFormat(context)

        provideContent {
            val prefs = currentState<Preferences>()
            val cityIndex = (prefs[KEY_CITY_INDEX] ?: 0).mod(WORLD_CLOCK_CITIES.size)
            val use24Hour = prefs[ClockAppWidget.KEY_USE_24_HOUR] ?: default24Hour
            MaterialYouGlanceTheme {
                WorldClockPillWidgetContent(
                    city = WORLD_CLOCK_CITIES[cityIndex],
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
                WorldClockPillWidgetContent(
                    city = WORLD_CLOCK_CITIES.first(),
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
        showWidgetErrorFallback(context, appWidgetId, "World clock widget error")
    }

    companion object {
        val KEY_CITY_INDEX = intPreferencesKey("world_clock_city_index")
    }
}

class CycleWorldClockCityAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[WorldClockPillAppWidget.KEY_CITY_INDEX] ?: 0
            prefs[WorldClockPillAppWidget.KEY_CITY_INDEX] = (current + 1) % WORLD_CLOCK_CITIES.size
        }
        WorldClockPillAppWidget().update(context, glanceId)
    }
}

@Composable
fun WorldClockPillWidgetContent(
    city: WorldClockCity = WORLD_CLOCK_CITIES.first(),
    use24Hour: Boolean = false,
    packageName: String? = null,
    now: ZonedDateTime = ZonedDateTime.now(),
) {
    val size = LocalSize.current
    val isTall = size.height >= 120.dp
    val pillRadius = if (isTall) 28.dp else (size.height / 2).coerceAtLeast(32.dp)

    val localZone = now.zone
    val localCityName = localZone.id.substringAfterLast('/').replace('_', ' ').uppercase()
    val targetZone = runCatching { ZoneId.of(city.zoneId) }.getOrElse { ZoneId.of("Asia/Tokyo") }
    val targetNow = now.withZoneSameInstant(targetZone)

    val localOffsetSeconds = localZone.rules.getOffset(now.toInstant()).totalSeconds
    val targetOffsetSeconds = targetZone.rules.getOffset(now.toInstant()).totalSeconds
    val diffHours = (targetOffsetSeconds - localOffsetSeconds) / 3600
    val diffLabel = when {
        diffHours > 0 -> "+${diffHours}h"
        diffHours < 0 -> "${diffHours}h"
        else -> "Same"
    }

    val timePattern = if (use24Hour) "HH:mm" else "h:mm"
    val localTimeText = now.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
    val targetTimeText = targetNow.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
    val localAmPm = if (use24Hour) "" else now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault())).uppercase()
    val targetAmPm = if (use24Hour) "" else targetNow.format(DateTimeFormatter.ofPattern("a", Locale.getDefault())).uppercase()
    val localDayText = now.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    val targetDayText = targetNow.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left Pill: Local Timezone
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(pillRadius)
                .clickable(actionStartActivity(clockAppIntent(LocalContext.current)))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = localCityName,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (packageName != null) {
                val localClock = RemoteViews(packageName, R.layout.widget_world_clock_time_local).apply {
                    setCharSequence(R.id.widget_world_clock_local, "setFormat12Hour", "h:mm a")
                    setCharSequence(R.id.widget_world_clock_local, "setFormat24Hour", "HH:mm")
                }
                AndroidRemoteViews(remoteViews = localClock)
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = localTimeText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = if (isTall) 30.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    if (localAmPm.isNotEmpty()) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = localAmPm,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSecondaryContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (isTall) {
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = localDayText,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = GlanceModifier.width(8.dp))

        // Right Pill: World City (tap cycles cities)
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
                .background(GlanceTheme.colors.tertiaryContainer)
                .cornerRadius(pillRadius)
                .clickable(actionRunCallback<CycleWorldClockCityAction>())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${city.label.uppercase()} • $diffLabel",
                style = TextStyle(
                    color = GlanceTheme.colors.onTertiaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (packageName != null) {
                val remoteClock = RemoteViews(packageName, R.layout.widget_world_clock_time_remote).apply {
                    setCharSequence(R.id.widget_world_clock_remote, "setFormat12Hour", "h:mm a")
                    setCharSequence(R.id.widget_world_clock_remote, "setFormat24Hour", "HH:mm")
                    setString(R.id.widget_world_clock_remote, "setTimeZone", targetZone.id)
                }
                AndroidRemoteViews(remoteViews = remoteClock)
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = targetTimeText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onTertiaryContainer,
                            fontSize = if (isTall) 30.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    if (targetAmPm.isNotEmpty()) {
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = targetAmPm,
                            style = TextStyle(
                                color = GlanceTheme.colors.onTertiaryContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (isTall) {
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = targetDayText,
                    style = TextStyle(
                        color = GlanceTheme.colors.onTertiaryContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 320, heightDp = 88)
@Composable
fun WorldClockPillPreview() {
    MaterialYouGlanceTheme {
        WorldClockPillWidgetContent(
            city = WORLD_CLOCK_CITIES.first(),
            use24Hour = false,
            packageName = null,
        )
    }
}
