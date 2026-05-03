package io.weather.app.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.weather.app.ui.components.HourlyForecastCard
import io.weather.app.ui.components.SearchBar
import io.weather.app.ui.components.WeatherCard
import io.weather.app.ui.components.WeekForecastCard
import io.weather.app.ui.viewmodel.WeatherViewModel

@Composable
fun WeatherScreen(
    onOpenMap: () -> Unit,
    viewModel: WeatherViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                TextButton(onClick = onOpenMap) {
                    Text("Карта")
                }
            }
            item {
                SearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { viewModel.searchWeather(query) }
                )
            }
            item {
                if (uiState.errorMessage.isNotEmpty()) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            item {
                if (uiState.hasData) {
                    WeatherCard(
                        name = uiState.cityName,
                        temp = uiState.temp,
                        feelsLike = uiState.feelsLike,
                        tempMin = uiState.tempMin,
                        tempMax = uiState.tempMax,
                        humidity = uiState.humidity,
                        windSpeed = uiState.windSpeed,
                        description = uiState.description
                    )
                }
            }
            item {
                if (uiState.hourlyForecast.isNotEmpty()) {
                    HourlyForecastCard(hours = uiState.hourlyForecast)
                }
            }
            item {
                if (uiState.weekForecast.isNotEmpty()) {
                    WeekForecastCard(days = uiState.weekForecast)
                }
            }
        }
    }
}
