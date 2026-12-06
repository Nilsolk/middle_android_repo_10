package ru.yandex.buggyweatherapp.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.MissingWeatherApiKeyException
import ru.yandex.buggyweatherapp.repository.WeatherRepository
import java.io.IOException

/** Holds the weather screen state. */
data class WeatherUiState(
    val weather: WeatherData? = null,
    val isLoading: Boolean = false,
    @StringRes val error: Int? = null
)

/** Manages weather data and screen state. */
class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val weatherRepository = WeatherRepository(
        language = { application.getString(R.string.weather_api_language) }
    )
    private val locationRepository = LocationRepository(application)

    private var request: Job? = null
    private var initialLocationRequested = false

    private val _uiState = MutableLiveData(WeatherUiState())
    val uiState: LiveData<WeatherUiState> = _uiState

    private val state: WeatherUiState
        get() = requireNotNull(_uiState.value)

    /** Starts the initial weather load for the current location. */
    fun loadInitialLocation() {
        if (initialLocationRequested || request != null) return
        requestCurrentLocation()
    }

    /** Loads weather for the current location. */
    fun requestCurrentLocation() {
        initialLocationRequested = true
        loadWeather {
            val location = try {
                locationRepository.getCurrentLocation()
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                throw LocationUnavailableException()
            } catch (_: RuntimeException) {
                throw LocationUnavailableException()
            } ?: throw LocationUnavailableException()
            weatherRepository.getWeatherData(location)
        }
    }

    /** Reports that location permission was denied. */
    fun showLocationPermissionDenied() {
        _uiState.value = state.copy(error = R.string.location_permission_denied)
    }

    /** Searches for weather by city name. */
    fun searchWeatherByCity(city: String) {
        val query = city.trim()
        if (query.isBlank()) {
            _uiState.value = state.copy(error = R.string.city_required)
            return
        }
        loadWeather { weatherRepository.getWeatherByCity(query) }
    }

    /** Refreshes weather for the selected location. */
    fun refreshWeather() {
        if (state.isLoading) return
        val location = state.weather?.location ?: return
        loadWeather { weatherRepository.getWeatherData(location) }
    }

    private fun loadWeather(load: suspend () -> WeatherData) {
        request?.cancel()
        _uiState.value = state.copy(isLoading = true, error = null)
        request = viewModelScope.launch {
            try {
                val weather = load()
                ensureActive()
                _uiState.value = WeatherUiState(weather = weather)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _uiState.value = state.copy(isLoading = false, error = messageFor(e))
            }
        }
    }

    @StringRes
    private fun messageFor(error: Exception): Int = when (error) {
        is MissingWeatherApiKeyException -> R.string.weather_key_missing
        is LocationUnavailableException -> R.string.location_unavailable
        is HttpException -> when (error.code()) {
            401, 403 -> R.string.weather_key_rejected
            404 -> R.string.weather_city_not_found
            429 -> R.string.weather_rate_limited
            else -> R.string.weather_load_error
        }

        is IOException -> R.string.network_error
        else -> R.string.weather_load_error
    }

    /** Indicates that the location is unavailable. */
    private class LocationUnavailableException : Exception()

    /** Holds the automatic refresh interval. */
    companion object {
        const val REFRESH_INTERVAL_MS = 60_000L
    }
}
