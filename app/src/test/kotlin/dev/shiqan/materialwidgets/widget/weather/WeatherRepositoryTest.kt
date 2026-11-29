package dev.shiqan.materialwidgets.widget.weather

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import dev.shiqan.materialwidgets.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherRepositoryTest {

    @Test
    fun iconForWeatherCodeMapsAllConditionGroups() {
        assertEquals(R.drawable.ic_weather_sunny, WeatherRepository.iconForWeatherCode(0))
        assertEquals(R.drawable.ic_weather_sunny, WeatherRepository.iconForWeatherCode(1))
        assertEquals(R.drawable.ic_weather_partly_cloudy, WeatherRepository.iconForWeatherCode(2))
        assertEquals(R.drawable.ic_weather_cloudy, WeatherRepository.iconForWeatherCode(3))
        assertEquals(R.drawable.ic_weather_foggy, WeatherRepository.iconForWeatherCode(45))
        assertEquals(R.drawable.ic_weather_foggy, WeatherRepository.iconForWeatherCode(48))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(51))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(56))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(63))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(65))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(66))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(80))
        assertEquals(R.drawable.ic_weather_rainy, WeatherRepository.iconForWeatherCode(82))
        assertEquals(R.drawable.ic_weather_snowy, WeatherRepository.iconForWeatherCode(71))
        assertEquals(R.drawable.ic_weather_snowy, WeatherRepository.iconForWeatherCode(77))
        assertEquals(R.drawable.ic_weather_snowy, WeatherRepository.iconForWeatherCode(85))
        assertEquals(R.drawable.ic_weather_snowy, WeatherRepository.iconForWeatherCode(86))
        assertEquals(R.drawable.ic_weather_thunderstorm, WeatherRepository.iconForWeatherCode(95))
        assertEquals(R.drawable.ic_weather_thunderstorm, WeatherRepository.iconForWeatherCode(99))
        assertEquals(R.drawable.ic_weather_partly_cloudy, WeatherRepository.iconForWeatherCode(999))
    }

    @Test
    fun conditionLabelForCodeMapsAllWmoGroupsAndFallback() {
        assertEquals("Clear Sky", WeatherRepository.conditionLabelForCode(0))
        assertEquals("Mostly Sunny", WeatherRepository.conditionLabelForCode(1))
        assertEquals("Partly Cloudy", WeatherRepository.conditionLabelForCode(2))
        assertEquals("Overcast", WeatherRepository.conditionLabelForCode(3))
        assertEquals("Foggy", WeatherRepository.conditionLabelForCode(45))
        assertEquals("Foggy", WeatherRepository.conditionLabelForCode(48))
        assertEquals("Light Drizzle", WeatherRepository.conditionLabelForCode(51))
        assertEquals("Freezing Drizzle", WeatherRepository.conditionLabelForCode(56))
        assertEquals("Light Rain", WeatherRepository.conditionLabelForCode(61))
        assertEquals("Heavy Rain", WeatherRepository.conditionLabelForCode(65))
        assertEquals("Freezing Rain", WeatherRepository.conditionLabelForCode(66))
        assertEquals("Snowfall", WeatherRepository.conditionLabelForCode(71))
        assertEquals("Rain Showers", WeatherRepository.conditionLabelForCode(80))
        assertEquals("Snow Showers", WeatherRepository.conditionLabelForCode(85))
        assertEquals("Thunderstorm", WeatherRepository.conditionLabelForCode(95))
        assertEquals("Partly Cloudy", WeatherRepository.conditionLabelForCode(-1))
    }

    @Test
    fun uvLabelCategorizesRangesCorrectly() {
        assertEquals("Low", WeatherRepository.uvLabel(0.0))
        assertEquals("Low", WeatherRepository.uvLabel(2.9))
        assertEquals("Mod", WeatherRepository.uvLabel(3.0))
        assertEquals("Mod", WeatherRepository.uvLabel(5.9))
        assertEquals("High", WeatherRepository.uvLabel(6.0))
        assertEquals("High", WeatherRepository.uvLabel(7.9))
        assertEquals("V.High", WeatherRepository.uvLabel(8.0))
        assertEquals("V.High", WeatherRepository.uvLabel(11.5))
    }

    @Test
    fun formatTempFormatsCelsiusAndFahrenheitWithRounding() {
        assertEquals("0°", formatTemp(0, useFahrenheit = false))
        assertEquals("-5°", formatTemp(-5, useFahrenheit = false))
        assertEquals("20°", formatTemp(20, useFahrenheit = false))

        assertEquals("32°", formatTemp(0, useFahrenheit = true))
        assertEquals("212°", formatTemp(100, useFahrenheit = true))
        assertEquals("-40°", formatTemp(-40, useFahrenheit = true))
        assertEquals("63°", formatTemp(17, useFahrenheit = true))
    }

    @Test
    fun serializeAndDeserializeForecastPreservesWeatherCodes() {
        val hours = listOf(
            HourlyForecast("12 PM", 18, 0),
            HourlyForecast("3 PM", 19, 2),
            HourlyForecast("6 PM", 15, 61),
            HourlyForecast("9 PM", 12, 95),
        )
        val encoded = WeatherRepository.serializeForecast(hours)
        val decoded = WeatherRepository.deserializeForecast(encoded)

        assertEquals(hours, decoded)
        assertEquals(R.drawable.ic_weather_sunny, decoded[0].iconRes)
        assertEquals(R.drawable.ic_weather_partly_cloudy, decoded[1].iconRes)
        assertEquals(R.drawable.ic_weather_rainy, decoded[2].iconRes)
        assertEquals(R.drawable.ic_weather_thunderstorm, decoded[3].iconRes)
    }

    @Test
    fun deserializeForecastSupportsLegacyTwoPartFormat() {
        val legacy = "12 PM=17|3 PM=18|6 PM=15|9 PM=13"
        val decoded = WeatherRepository.deserializeForecast(legacy, fallbackWeatherCode = 61)

        assertEquals(4, decoded.size)
        assertEquals(HourlyForecast("12 PM", 17, 61), decoded[0])
        assertEquals(R.drawable.ic_weather_rainy, decoded[0].iconRes)
    }

    @Test
    fun deserializeForecastHandlesBlankAndMalformedEntries() {
        assertTrue(WeatherRepository.deserializeForecast(null).isEmpty())
        assertTrue(WeatherRepository.deserializeForecast("").isEmpty())
        assertTrue(WeatherRepository.deserializeForecast("   ").isEmpty())

        val mixed = "12 PM=17=0|bad_entry|3 PM=not_a_num=1|6 PM=15=bad_code"
        val decoded = WeatherRepository.deserializeForecast(mixed, fallbackWeatherCode = 45)
        assertEquals(
            listOf(
                HourlyForecast("12 PM", 17, 0),
                HourlyForecast("6 PM", 15, 45),
            ),
            decoded,
        )
    }

    @Test
    fun resolveSnapshotFromPrefsFallsBackToFallbackSnapshotWhenEmpty() {
        val fallback = SAMPLE_WEATHER_STATES.first().copy(isLive = false)
        val resolved = WeatherRepository.resolveSnapshotFromPrefs(emptyPreferences(), fallback)

        assertEquals(fallback, resolved)
        assertFalse(resolved.isLive)
    }

    @Test
    fun resolveSnapshotFromPrefsOverridesFieldsAndMarksLive() {
        val fallback = SAMPLE_WEATHER_STATES.first()
        val forecast = listOf(
            HourlyForecast("1 PM", 25, 0),
            HourlyForecast("4 PM", 26, 1),
            HourlyForecast("7 PM", 21, 2),
            HourlyForecast("10 PM", 18, 3),
        )
        val prefs = preferencesOf(
            WeatherAppWidget.KEY_CITY to "Berlin",
            WeatherAppWidget.KEY_CONDITION to "Clear Sky",
            WeatherAppWidget.KEY_TEMP_C to 24,
            WeatherAppWidget.KEY_HIGH_C to 27,
            WeatherAppWidget.KEY_LOW_C to 16,
            WeatherAppWidget.KEY_HUMIDITY to 42,
            WeatherAppWidget.KEY_WIND_KMH to 9,
            WeatherAppWidget.KEY_UV_INDEX to "High",
            WeatherAppWidget.KEY_WEATHER_CODE to 0,
            WeatherAppWidget.KEY_FORECAST to WeatherRepository.serializeForecast(forecast),
            WeatherAppWidget.KEY_LAST_UPDATED to 1_700_000_000_000L,
        )

        val resolved = WeatherRepository.resolveSnapshotFromPrefs(prefs, fallback)
        assertEquals("Berlin", resolved.city)
        assertEquals("Clear Sky", resolved.condition)
        assertEquals(24, resolved.tempCelsius)
        assertEquals(27, resolved.highCelsius)
        assertEquals(16, resolved.lowCelsius)
        assertEquals(42, resolved.humidityPercent)
        assertEquals(9, resolved.windKmh)
        assertEquals("High", resolved.uvIndex)
        assertEquals(R.drawable.ic_weather_sunny, resolved.iconRes)
        assertEquals(forecast, resolved.forecastHours)
        assertTrue(resolved.isLive)
    }

    @Test
    fun resolveSnapshotFromPrefsKeepsFallbackForecastWhenSerializedForecastIsInvalid() {
        val fallback = SAMPLE_WEATHER_STATES[1]
        val prefs = preferencesOf(
            WeatherAppWidget.KEY_CITY to "Tokyo",
            WeatherAppWidget.KEY_FORECAST to "malformed",
        )

        val resolved = WeatherRepository.resolveSnapshotFromPrefs(prefs, fallback)
        assertEquals("Tokyo", resolved.city)
        assertEquals(fallback.forecastHours, resolved.forecastHours)
    }

    @Test
    fun sampleWeatherStatesProvideFourHourlyForecastItems() {
        for (sample in SAMPLE_WEATHER_STATES) {
            assertEquals(4, sample.forecastHours.size)
        }
    }
}
