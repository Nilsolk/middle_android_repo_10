package ru.yandex.buggyweatherapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone

/** Formats local times for weather cards. */
object WeatherIconMapper {
    
    
    /** Formats a timestamp using the given UTC offset. */
    fun formatTimestamp(timestamp: Long, timezoneOffsetSeconds: Int): String {
        val date = Date(timestamp * 1000)
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.timeZone = SimpleTimeZone(timezoneOffsetSeconds * 1000, "Weather location")
        return sdf.format(date)
    }
}
