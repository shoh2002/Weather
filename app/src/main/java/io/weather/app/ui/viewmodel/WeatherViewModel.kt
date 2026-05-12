package io.weather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import io.weather.app.DayForecast
import io.weather.app.HourForecast
import io.weather.app.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cityName: String = "",
    val temp: Double = 0.0,
    val feelsLike: Double = 0.0,
    val tempMin: Double = 0.0,
    val tempMax: Double = 0.0,
    val humidity: Int = 0,
    val windSpeed: Double = 0.0,
    val description: String = "",
    val hourlyForecast: List<HourForecast> = emptyList(),
    val weekForecast: List<DayForecast> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val hasData: Boolean = false,
    val iconCode: String = "",
    val precipitation: Int = 0
)

class WeatherViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {
    val cityName = "Худжанд"
    private val _uiState = MutableStateFlow(WeatherUiState(cityName = cityName))
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        searchWeather(cityName)
    }

    fun searchWeather(city: String, location: LatLng? = null) {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = "") }
            try {
                val weatherResponse = repository.getCurrentWeather(trimmed)
                val forecastResponse = repository.getForecast(trimmed)
                val meteoResponse = repository.getHourlyForecast(
                    lat = weatherResponse.coord.lat,
                    lon = weatherResponse.coord.lon
                )
                val todayTemps = forecastResponse.list.take(8).map { it.main.temp }
                _uiState.update {
                    it.copy(
                        cityName = weatherResponse.name,
                        temp = weatherResponse.main.temp,
                        feelsLike = weatherResponse.main.feelsLike,
                        tempMin = todayTemps.min(),
                        tempMax = todayTemps.max(),
                        humidity = weatherResponse.main.humidity,
                        windSpeed = weatherResponse.wind.speed,
                        description = weatherResponse.weather.firstOrNull()?.description ?: "",
                        hourlyForecast = repository.buildHourlyForecast(meteoResponse),
                        weekForecast = repository.buildWeekForecast(forecastResponse),
                        isLoading = false,
                        hasData = true,
                        errorMessage = "",
                        iconCode = weatherResponse.weather.firstOrNull()?.icon ?: "",
                        precipitation = ((forecastResponse.list.firstOrNull()?.pop
                            ?: 0.0) * 100).toInt(),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ошибка: ${e.message}",
                        hasData = false
                    )
                }
            }
        }
    }
}
