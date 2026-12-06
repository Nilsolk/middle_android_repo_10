package ru.yandex.buggyweatherapp.repository

import android.content.Context
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.utils.LocationTracker

/** Provides the device's location. */
class LocationRepository(context: Context) {
    private val tracker = LocationTracker(context)

    /** Returns the device's current coordinates. */
    suspend fun getCurrentLocation(): Location? =
        tracker.getCurrentLocation()?.let { Location(it.latitude, it.longitude) }
}
