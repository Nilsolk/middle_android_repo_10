package ru.yandex.buggyweatherapp.api

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import ru.yandex.buggyweatherapp.BuildConfig

/** Defines the OpenWeather API endpoints. */
interface WeatherApiService {
    /** Holds the API base URL. */
    companion object {
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

        /** Returns the configured OpenWeather API key. */
        internal fun configuredApiKey(): String = BuildConfig.OPEN_WEATHER_API_KEY
    }

    /** Fetches current weather by coordinates. */
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") language: String = "en"
    ): Response<JsonObject>

    /** Fetches current weather by city name. */
    @GET("weather")
    suspend fun getWeatherByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") language: String = "en"
    ): Response<JsonObject>

    /** Creates a forecast request for the given coordinates. */
    @GET("forecast")
    fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = configuredApiKey(),
        @Query("units") units: String = "metric"
    ): Call<JsonObject>
}
