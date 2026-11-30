package dev.shiqan.materialwidgets.widget.calendar

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.calendarViewIntent
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

class WeekCalendarAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekCalendarAppWidget()
}

/**
 * 4x1 / 4x2 Week Calendar Grid Widget:
 * - Rounded card (`secondaryContainer`)
 * - Month + Year header (and week number when tall)
 * - 7-column Mon–Sun (or locale firstDayOfWeek) strip with Today highlighted in a `primary` pill
 */
class WeekCalendarAppWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(320.dp, 120.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            MaterialYouGlanceTheme {
                WeekCalendarWidgetContent()
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent {
            MaterialYouGlanceTheme {
                WeekCalendarWidgetContent()
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        showWidgetErrorFallback(context, appWidgetId, "Week calendar error")
    }
}

@Composable
fun WeekCalendarWidgetContent(today: LocalDate = LocalDate.now()) {
    val size = LocalSize.current
    val isCompact = size.height < 100.dp

    val locale = Locale.getDefault()
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
    val weekDays = (0L until 7L).map { weekStart.plusDays(it) }
    val weekOfYear = today.get(WeekFields.of(locale).weekOfWeekBasedYear())

    val monthYearText = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    val dayShortFormatter = DateTimeFormatter.ofPattern("EEEEE", locale)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.secondaryContainer)
            .cornerRadius(28.dp)
            .clickable(actionStartActivity(calendarViewIntent()))
            .padding(horizontal = 16.dp, vertical = if (isCompact) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthYearText,
                style = TextStyle(
                    color = GlanceTheme.colors.onSecondaryContainer,
                    fontSize = if (isCompact) 13.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1,
            )
            Text(
                text = "W$weekOfYear",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }

        Spacer(modifier = GlanceModifier.height(if (isCompact) 6.dp else 10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (date in weekDays) {
                val isToday = date == today
                val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
                val dayInitial = date.format(dayShortFormatter).uppercase(locale)
                val dayNum = date.dayOfMonth.toString()

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .then(
                            if (isToday) {
                                GlanceModifier
                                    .background(GlanceTheme.colors.primary)
                                    .cornerRadius(16.dp)
                            } else {
                                GlanceModifier
                            },
                        )
                        .padding(vertical = if (isCompact) 4.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = dayInitial,
                        style = TextStyle(
                            color = when {
                                isToday -> GlanceTheme.colors.onPrimary
                                isWeekend -> GlanceTheme.colors.primary
                                else -> GlanceTheme.colors.onSecondaryContainer
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = dayNum,
                        style = TextStyle(
                            color = if (isToday) {
                                GlanceTheme.colors.onPrimary
                            } else {
                                GlanceTheme.colors.onSecondaryContainer
                            },
                            fontSize = if (isCompact) 14.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 320, heightDp = 120)
@Composable
fun WeekCalendarWidgetPreview() {
    MaterialYouGlanceTheme {
        WeekCalendarWidgetContent()
    }
}
