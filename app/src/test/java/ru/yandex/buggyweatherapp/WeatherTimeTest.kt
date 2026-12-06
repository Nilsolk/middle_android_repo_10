package ru.yandex.buggyweatherapp

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper
import java.util.Locale
import java.util.TimeZone

class WeatherTimeTest {
    @Test
    fun displaysWeatherLocationTimeAcrossMidnightRegardlessOfDeviceTimeZone() {
        val originalTimeZone = TimeZone.getDefault()
        val originalLocale = Locale.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("GMT-08:00"))
            Locale.setDefault(Locale.US)

            assertEquals("01:30", WeatherIconMapper.formatTimestamp(72_000L, 19_800))
            assertEquals("20:30", WeatherIconMapper.formatTimestamp(5_400L, -18_000))
        } finally {
            TimeZone.setDefault(originalTimeZone)
            Locale.setDefault(originalLocale)
        }
    }
}
