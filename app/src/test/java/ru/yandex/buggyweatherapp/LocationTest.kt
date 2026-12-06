package ru.yandex.buggyweatherapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.yandex.buggyweatherapp.model.Location

class LocationTest {
    @Test
    fun sameCoordinatesWithDifferentNamesMatchInAHashSet() {
        val savedLocation = Location(51.5, -0.12, "London")
        val refreshedLocation = Location(51.5, -0.12)
        val locations = hashSetOf(savedLocation)

        assertEquals(savedLocation, refreshedLocation)
        assertTrue(locations.contains(refreshedLocation))
    }

    @Test
    fun positiveAndNegativeZeroCoordinatesHaveTheSameHash() {
        val firstLocation = Location(0.0, -0.0)
        val secondLocation = Location(-0.0, 0.0)

        assertEquals(firstLocation, secondLocation)
        assertEquals(firstLocation.hashCode(), secondLocation.hashCode())
    }
}
