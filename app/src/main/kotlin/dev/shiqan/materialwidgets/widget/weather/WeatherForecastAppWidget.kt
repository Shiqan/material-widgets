package dev.shiqan.materialwidgets.widget.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.WidgetLaunchTrampolineActivity

class WeatherForecastAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherForecastAppWidget()
}

/**
 * 4x2 Multi-Day Forecast & Sun/Moon Weather Card:
 * - Left pane: City, current temperature, condition icon, and Sunrise / Sunset times
 * - Right pane: 4-day forecast strip in a contrasting `primaryContainer` pill
 */
class WeatherForecastAppWidget : BaseWeatherAppWidget(
    previewSize = DpSize(320.dp, 150.dp),
    errorMessage = "Weather forecast error",
) {
    @Composable
    override fun WeatherContent(weather: WeatherSnapshot, useFahrenheit: Boolean) {
        WeatherForecastWidgetContent(weather = weather, useFahrenheit = useFahrenheit)
    }
}

@Composable
fun WeatherForecastWidgetContent(
    weather: WeatherSnapshot = SAMPLE_WEATHER_STATES.first(),
    useFahrenheit: Boolean = false,
) {
    val context = LocalContext.current
    val launchIntent = WidgetLaunchTrampolineActivity.createIntent(
        context = context,
        target = WidgetLaunchTrampolineActivity.TARGET_WEATHER,
    )

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.secondaryContainer)
            .cornerRadius(28.dp)
            .clickable(actionStartActivity(launchIntent))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left: Current weather + Sunrise/Sunset
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = weather.city,
                style = TextStyle(
                    color = GlanceTheme.colors.onSecondaryContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    provider = ImageProvider(weather.iconRes),
                    contentDescription = weather.condition,
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                    modifier = GlanceModifier.size(34.dp),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = formatTemp(weather.tempCelsius, useFahrenheit),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = weather.condition,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )

            Spacer(modifier = GlanceModifier.height(6.dp))

            Row(
                modifier = GlanceModifier
                    .background(GlanceTheme.colors.surface)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "↑${weather.sunrise}  ↓${weather.sunset}",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }

        // Right: 4-Day Forecast Strip
        Row(
            modifier = GlanceModifier
                .fillMaxHeight()
                .background(GlanceTheme.colors.primaryContainer)
                .cornerRadius(22.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val days = weather.dailyForecast.take(4)
            days.forEachIndexed { index, day ->
                if (index > 0) {
                    Spacer(modifier = GlanceModifier.width(6.dp))
                }
                Column(
                    modifier = GlanceModifier
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = day.dayLabel,
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Image(
                        provider = ImageProvider(day.iconRes),
                        contentDescription = day.dayLabel,
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                        modifier = GlanceModifier.size(22.dp),
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = formatTemp(day.highCelsius, useFahrenheit),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = formatTemp(day.lowCelsius, useFahrenheit),
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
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
@Preview(widthDp = 320, heightDp = 150)
@Composable
fun WeatherForecastWidgetPreview() {
    MaterialYouGlanceTheme {
        WeatherForecastWidgetContent()
    }
}
