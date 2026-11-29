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
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.WidgetLaunchTrampolineActivity
import dev.shiqan.materialwidgets.widget.util.scallopedBackground

class WeatherTiltedPillAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherTiltedPillAppWidget()
}

class WeatherTiltedPillReverseAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherTiltedPillReverseAppWidget()
}

/**
 * Shared base for the Pixel-inspired 2x2 Tilted Weather Pill widgets (`-45°` or `+45°`).
 */
abstract class BaseWeatherTiltedPillAppWidget(
    private val reverseTilt: Boolean,
) : BaseWeatherAppWidget(
    previewSize = DpSize(160.dp, 160.dp),
    errorMessage = "Tilted weather pill error",
) {
    @Composable
    override fun WeatherContent(weather: WeatherSnapshot, useFahrenheit: Boolean) {
        WeatherTiltedPillWidgetContent(
            weather = weather,
            useFahrenheit = useFahrenheit,
            reverseTilt = reverseTilt,
        )
    }
}

class WeatherTiltedPillAppWidget : BaseWeatherTiltedPillAppWidget(reverseTilt = false)

class WeatherTiltedPillReverseAppWidget : BaseWeatherTiltedPillAppWidget(reverseTilt = true)

@Composable
fun WeatherTiltedPillWidgetContent(
    weather: WeatherSnapshot,
    useFahrenheit: Boolean = false,
    reverseTilt: Boolean = false,
) {
    val size = LocalSize.current
    val context = LocalContext.current
    val openWeatherAction = actionStartActivity(
        WidgetLaunchTrampolineActivity.createIntent(
            context = context,
            target = WidgetLaunchTrampolineActivity.TARGET_WEATHER,
        ),
    )
    val containerSize = size.width.coerceAtMost(size.height).coerceAtLeast(110.dp)
    val lobeInset = containerSize * 0.11f
    val lobeBoxSize = containerSize * 0.44f
    val iconSize = (containerSize * 0.30f).coerceIn(32.dp, 68.dp)
    val tempSp = (containerSize.value * 0.23f).coerceIn(24f, 50f).sp

    val pillBackground = if (reverseTilt) {
        R.drawable.bg_weather_tilted_pill_reverse
    } else {
        R.drawable.bg_weather_tilted_pill
    }
    val iconAlignment = if (reverseTilt) Alignment.TopStart else Alignment.TopEnd
    val iconPaddingModifier = if (reverseTilt) {
        GlanceModifier.padding(top = lobeInset, start = lobeInset)
    } else {
        GlanceModifier.padding(top = lobeInset, end = lobeInset)
    }
    val tempAlignment = if (reverseTilt) Alignment.BottomEnd else Alignment.BottomStart
    val tempPaddingModifier = if (reverseTilt) {
        GlanceModifier.padding(bottom = lobeInset, end = lobeInset)
    } else {
        GlanceModifier.padding(bottom = lobeInset, start = lobeInset)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier
                .size(containerSize)
                .appWidgetBackground()
                .scallopedBackground(
                    pillBackground,
                    GlanceTheme.colors.secondaryContainer,
                )
                .clickable(openWeatherAction),
        ) {
            // Upper tilted lobe: current weather icon
            Box(
                contentAlignment = iconAlignment,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .then(iconPaddingModifier),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier.size(lobeBoxSize),
                ) {
                    if (weather.iconRes == R.drawable.ic_weather_sunny) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_weather_sun_scalloped),
                            contentDescription = weather.condition,
                            modifier = GlanceModifier.size(iconSize),
                        )
                    } else {
                        Image(
                            provider = ImageProvider(weather.iconRes),
                            contentDescription = weather.condition,
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                            modifier = GlanceModifier.size(iconSize),
                        )
                    }
                }
            }

            // Lower tilted lobe: bold current temperature
            Box(
                contentAlignment = tempAlignment,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .then(tempPaddingModifier),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier.size(lobeBoxSize),
                ) {
                    Text(
                        text = formatTemp(weather.tempCelsius, useFahrenheit),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = tempSp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun WeatherTiltedPillWidgetPreview() {
    MaterialYouGlanceTheme {
        WeatherTiltedPillWidgetContent(
            weather = SAMPLE_WEATHER_STATES[1],
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun WeatherTiltedPillReverseWidgetPreview() {
    MaterialYouGlanceTheme {
        WeatherTiltedPillWidgetContent(
            weather = SAMPLE_WEATHER_STATES[1],
            reverseTilt = true,
        )
    }
}
