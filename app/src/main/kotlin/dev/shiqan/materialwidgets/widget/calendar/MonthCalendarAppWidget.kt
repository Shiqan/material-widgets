package dev.shiqan.materialwidgets.widget.calendar

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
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
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

class MonthCalendarAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthCalendarAppWidget()
}

/**
 * 4x3 / 4x4 Monthly Calendar Grid Widget:
 * - Rounded card (`secondaryContainer`)
 * - Month & Year header
 * - 7-column weekday header + 5–6 week rows with Today highlighted in a `primary` circle
 */
class MonthCalendarAppWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(320.dp, 240.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            MaterialYouGlanceTheme {
                MonthCalendarWidgetContent()
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent {
            MaterialYouGlanceTheme {
                MonthCalendarWidgetContent()
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        showWidgetErrorFallback(context, appWidgetId, "Month calendar error")
    }
}

@Composable
fun MonthCalendarWidgetContent(today: LocalDate = LocalDate.now()) {
    val locale = Locale.getDefault()
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val yearMonth = YearMonth.from(today)
    val firstOfMonth = yearMonth.atDay(1)
    val lastOfMonth = yearMonth.atEndOfMonth()

    val gridStart = firstOfMonth.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
    val gridEnd = lastOfMonth.with(TemporalAdjusters.nextOrSame(firstDayOfWeek.plus(6)))

    val allDates = mutableListOf<LocalDate>()
    var cursor = gridStart
    while (!cursor.isAfter(gridEnd)) {
        allDates.add(cursor)
        cursor = cursor.plusDays(1)
    }
    val weeks = allDates.chunked(7)

    val monthText = today.format(DateTimeFormatter.ofPattern("MMMM", locale))
    val yearText = today.format(DateTimeFormatter.ofPattern("yyyy", locale))
    val dayHeaderFormatter = DateTimeFormatter.ofPattern("EEEEE", locale)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.secondaryContainer)
            .cornerRadius(28.dp)
            .clickable(actionStartActivity(calendarViewIntent()))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        // Header: Month + Year
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthText,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1,
            )
            Text(
                text = yearText,
                style = TextStyle(
                    color = GlanceTheme.colors.onSecondaryContainer,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // Weekday header row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (dayOffset in 0L until 7L) {
                val sampleDate = gridStart.plusDays(dayOffset)
                val isWeekend = sampleDate.dayOfWeek == DayOfWeek.SATURDAY || sampleDate.dayOfWeek == DayOfWeek.SUNDAY
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = sampleDate.format(dayHeaderFormatter).uppercase(locale),
                        style = TextStyle(
                            color = if (isWeekend) GlanceTheme.colors.primary else GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        // Week rows
        for (week in weeks) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (date in week) {
                    val isCurrentMonth = date.month == today.month
                    val isToday = date == today
                    val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY

                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(28.dp)
                                .then(
                                    if (isToday) {
                                        GlanceModifier
                                            .background(GlanceTheme.colors.primary)
                                            .cornerRadius(14.dp)
                                    } else {
                                        GlanceModifier
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = TextStyle(
                                    color = when {
                                        isToday -> GlanceTheme.colors.onPrimary
                                        !isCurrentMonth -> GlanceTheme.colors.outline
                                        isWeekend -> GlanceTheme.colors.primary
                                        else -> GlanceTheme.colors.onSecondaryContainer
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 320, heightDp = 240)
@Composable
fun MonthCalendarWidgetPreview() {
    MaterialYouGlanceTheme {
        MonthCalendarWidgetContent()
    }
}
