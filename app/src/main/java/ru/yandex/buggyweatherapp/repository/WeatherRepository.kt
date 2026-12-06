package ru.yandex.buggyweatherapp.repository

import com.google.gson.JsonObject
import retrofit2.HttpException
import retrofit2.Response
import ru.yandex.buggyweatherapp.api.RetrofitInstance
import ru.yandex.buggyweatherapp.api.WeatherApiService
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData

/** Indicates that the OpenWeather API key is missing. */
class MissingWeatherApiKeyException : IllegalStateException()

/** Loads weather data. */
class WeatherRepository(
    private val weatherApi: WeatherApiService = RetrofitInstance.weatherApi,
    private val apiKey: String = WeatherApiService.configuredApiKey(),
    private val language: () -> String = { "en" }
) {
    /** Loads weather by coordinates. */
    suspend fun getWeatherData(location: Location): WeatherData {
        checkApiKey()
        val response = weatherApi.getCurrentWeather(
            location.latitude, location.longitude, apiKey, language = language()
        )
        return parseResponse(response)
    }

    /** Loads weather by city name. */
    suspend fun getWeatherByCity(cityName: String): WeatherData {
        checkApiKey()
        return parseResponse(weatherApi.getWeatherByCity(cityName, apiKey, language = language()))
    }

    private fun checkApiKey() {
        if (apiKey.isBlank()) throw MissingWeatherApiKeyException()
    }

    private fun parseResponse(response: Response<JsonObject>): WeatherData {
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw HttpException(response)
        }
        val json = checkNotNull(response.body()) { "Empty weather response" }
        val main = json.getAsJsonObject("main")
        val coord = json.getAsJsonObject("coord")
        val conditions = json.getAsJsonArray("weather").firstOrNull()?.asJsonObject
        val sys = json.getAsJsonObject("sys")
        val wind = json.getAsJsonObject("wind")

        return WeatherData(
            location = Location(coord.get("lat").asDouble, coord.get("lon").asDouble),
            cityName = json.get("name").asString,
            country = sys.get("country")?.asString.orEmpty(),
            temperature = main.get("temp").asDouble,
            feelsLike = main.get("feels_like").asDouble,
            minTemp = main.get("temp_min")?.asDouble ?: main.get("temp").asDouble,
            maxTemp = main.get("temp_max")?.asDouble ?: main.get("temp").asDouble,
            humidity = main.get("humidity").asInt,
            pressure = main.get("pressure").asInt,
            windSpeed = wind.get("speed").asDouble,
            windDirection = wind.get("deg")?.asInt ?: 0,
            description = conditions?.get("description")?.asString.orEmpty(),
            icon = conditions?.get("icon")?.asString.orEmpty(),
            cloudiness = json.getAsJsonObject("clouds").get("all").asInt,
            sunriseTime = sys.get("sunrise").asLong,
            sunsetTime = sys.get("sunset").asLong,
            timezone = json.get("timezone").asInt,
            timestamp = json.get("dt").asLong,
            rawApiData = json.toString(),
            rain = json.getAsJsonObject("rain")?.get("1h")?.asDouble,
            snow = json.getAsJsonObject("snow")?.get("1h")?.asDouble
        )
    }
}
