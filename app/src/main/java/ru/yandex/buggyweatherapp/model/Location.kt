package ru.yandex.buggyweatherapp.model

/** Holds a place's coordinates and name. */
data class Location(
    val latitude: Double,
    val longitude: Double,
    val name: String? = null
) {
    
    /** Returns a text representation of the location. */
    override fun toString(): String {
        var result = ""
        result += "Latitude: $latitude, "
        result += "Longitude: $longitude"
        name?.let {
            result += ", Name: $it"
        }
        return result
    }
    
    
    /** Compares locations by coordinates. */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is Location && latitude == other.latitude && longitude == other.longitude
    }

    /** Computes a hash code from the coordinates. */
    override fun hashCode(): Int {
        val latitudeHash = if (latitude == 0.0) 0 else latitude.hashCode()
        val longitudeHash = if (longitude == 0.0) 0 else longitude.hashCode()
        return 31 * latitudeHash + longitudeHash
    }
}
