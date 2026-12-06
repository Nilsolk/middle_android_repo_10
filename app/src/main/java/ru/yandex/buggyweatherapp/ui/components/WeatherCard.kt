package ru.yandex.buggyweatherapp.ui.components

import android.widget.ImageView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.utils.ImageLoader
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper

/** Shows the detailed weather card. */
@Composable
fun DetailedWeatherCard(
    weather: WeatherData,
    onRefreshClick: () -> Unit,
    onShowSummary: () -> Unit
) {
    val context = LocalContext.current
    
    
    val imageView = remember { ImageView(context) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                }
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                
                AndroidView(
                    factory = { imageView },
                    modifier = Modifier.size(50.dp)
                )
                
                
                Text(
                    text = stringResource(R.string.temperature_value, weather.temperature),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            
            Text(
                text = weather.description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            
            WeatherDataRow(
                stringResource(R.string.feels_like_label),
                stringResource(R.string.temperature_value, weather.feelsLike)
            )
            WeatherDataRow(
                stringResource(R.string.temperature_range_label),
                stringResource(R.string.temperature_range, weather.minTemp, weather.maxTemp)
            )
            WeatherDataRow(
                stringResource(R.string.humidity_label),
                stringResource(R.string.humidity_value, weather.humidity)
            )
            WeatherDataRow(
                stringResource(R.string.pressure_label),
                stringResource(R.string.pressure_value, weather.pressure)
            )
            WeatherDataRow(
                stringResource(R.string.wind_label),
                stringResource(R.string.wind_value, weather.windSpeed)
            )
            WeatherDataRow(
                stringResource(R.string.sunrise_label),
                WeatherIconMapper.formatTimestamp(weather.sunriseTime, weather.timezone)
            )
            WeatherDataRow(
                stringResource(R.string.sunset_label),
                WeatherIconMapper.formatTimestamp(weather.sunsetTime, weather.timezone)
            )
            TextButton(
                onClick = onShowSummary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.weather_summary))
            }
        }
    }
    
    
    LaunchedEffect(weather.icon) {
        imageView.setImageDrawable(null)
        if (weather.icon.isNotBlank()) {
            val iconUrl = "https://openweathermap.org/img/wn/${weather.icon}@2x.png"
            imageView.setImageBitmap(ImageLoader.loadImage(iconUrl))
        }
    }
}

@Composable
private fun WeatherDataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
