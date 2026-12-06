package ru.yandex.buggyweatherapp

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Call
import retrofit2.HttpException
import retrofit2.Response
import ru.yandex.buggyweatherapp.api.WeatherApiService
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.repository.MissingWeatherApiKeyException
import ru.yandex.buggyweatherapp.repository.WeatherRepository

class WeatherRepositoryTest {
    @Test
    fun citySearchReturnsApiCoordinatesAndAcceptsEmptyConditions() = runBlocking {
        val response = Response.success(
            Gson().fromJson(
                """
                {
                    "coord": {"lat": 51.51, "lon": -0.13},
                    "name": "London",
                    "main": {"temp": 10.5, "feels_like": 9.4, "humidity": 81, "pressure": 1012},
                    "weather": [],
                    "wind": {"speed": 4.1},
                    "clouds": {"all": 90},
                    "sys": {"sunrise": 1485762037, "sunset": 1485794875},
                    "timezone": 0,
                    "dt": 1485789600
                }
                """.trimIndent(),
                JsonObject::class.java
            )
        )
        val service = FakeWeatherApi(response)
        val weather = WeatherRepository(service, "test-key", language = { "ru" }).getWeatherByCity("London,GB")

        assertEquals("London,GB", service.cityQuery)
        assertEquals("ru", service.languageQuery)
        assertEquals("London", weather.cityName)
        assertEquals(Location(51.51, -0.13), weather.location)
        assertEquals(10.5, weather.temperature, 0.0)
        assertEquals("", weather.description)
        assertEquals(10.5, weather.minTemp, 0.0)
    }

    @Test
    fun refreshUsesRequestedCoordinatesAndPreservesHttpStatus() {
        val errorBody = "{}".toResponseBody("application/json".toMediaType())
        val service = FakeWeatherApi(Response.error(429, errorBody))
        val repository = WeatherRepository(service, "test-key")
        val location = Location(-33.87, 151.21)

        val exception = assertThrows(HttpException::class.java) {
            runBlocking { repository.getWeatherData(location) }
        }

        assertEquals(429, exception.code())
        assertEquals(location, service.coordinateQuery)
        assertEquals("en", service.languageQuery)
    }

    @Test
    fun missingKeyIsReportedBeforeContactingApi() {
        val service = FakeWeatherApi(Response.success(JsonObject()))

        assertThrows(MissingWeatherApiKeyException::class.java) {
            runBlocking { WeatherRepository(service, "").getWeatherByCity("London") }
        }

        assertNull(service.cityQuery)
    }

    private class FakeWeatherApi(private val response: Response<JsonObject>) : WeatherApiService {
        var cityQuery: String? = null
        var coordinateQuery: Location? = null
        var languageQuery: String? = null

        override suspend fun getCurrentWeather(
            latitude: Double,
            longitude: Double,
            apiKey: String,
            units: String,
            language: String
        ): Response<JsonObject> {
            coordinateQuery = Location(latitude, longitude)
            languageQuery = language
            return response
        }

        override suspend fun getWeatherByCity(
            cityName: String,
            apiKey: String,
            units: String,
            language: String
        ): Response<JsonObject> {
            cityQuery = cityName
            languageQuery = language
            return response
        }

        override fun getForecast(
            latitude: Double,
            longitude: Double,
            apiKey: String,
            units: String
        ): Call<JsonObject> = error("Forecast is outside this test")
    }
}
