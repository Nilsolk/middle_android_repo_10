package ru.yandex.buggyweatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.ui.components.DetailedWeatherCard
import ru.yandex.buggyweatherapp.ui.components.LocationSearch
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper
import ru.yandex.buggyweatherapp.viewmodel.WeatherUiState
import ru.yandex.buggyweatherapp.viewmodel.WeatherViewModel

/** Shows the weather screen. */
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onLocationRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.observeAsState(WeatherUiState())
    var showDetails by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LocationSearch(
            onCitySearch = viewModel::searchWeatherByCity,
            onLocationRequest = onLocationRequest
        )

        Spacer(modifier = Modifier.height(16.dp))


        if (state.isLoading) {
            Text(stringResource(R.string.loading))
        }


        state.error?.let {
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }

        state.weather?.let { weather ->
            if (showDetails) {
                DetailedWeatherCard(
                    weather = weather,
                    onRefreshClick = viewModel::refreshWeather,
                    onShowSummary = { showDetails = false }
                )
            } else {
                WeatherCard(
                    weather = weather,
                    onRefreshClick = viewModel::refreshWeather,
                    onShowDetails = { showDetails = true }
                )
            }
        }
    }
}

/** Shows the weather summary card. */
@Composable
fun WeatherCard(
    weather: WeatherData,
    onRefreshClick: () -> Unit,
    onShowDetails: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = weather.cityName,
                    style = MaterialTheme.typography.headlineMedium
                )
                
                IconButton(onClick = onRefreshClick) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            
            Text(
                text = stringResource(R.string.temperature, weather.temperature),
                style = MaterialTheme.typography.bodyLarge
            )
            
            Text(
                text = stringResource(R.string.feels_like, weather.feelsLike),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = stringResource(R.string.description, weather.description.replaceFirstChar { it.uppercase() }),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = stringResource(R.string.humidity, weather.humidity),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = stringResource(R.string.wind, weather.windSpeed),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                
                Text(
                    text = stringResource(
                        R.string.sunrise,
                        WeatherIconMapper.formatTimestamp(weather.sunriseTime, weather.timezone)
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                
                Text(
                    text = stringResource(
                        R.string.sunset,
                        WeatherIconMapper.formatTimestamp(weather.sunsetTime, weather.timezone)
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(
                onClick = onShowDetails,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.weather_details))
            }
        }
    }
}
