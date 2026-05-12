package io.weather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    // ─── Поиск по названию города (старый метод — не трогаем) ──────────────

    fun searchWeather(city: String) {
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
                applyResponses(weatherResponse, forecastResponse, meteoResponse)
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

    // ─── НОВЫЙ метод: поиск по координатам (вызывается из MapScreen) ────────
    //
    // Когда пользователь нажимает "Выбрать" на карте, MapScreen вызывает этот метод.
    // Мы передаём lat/lon напрямую в API, минуя поиск по названию города.

    fun searchWeatherByLocation(lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = "") }
            try {
                // Запрашиваем текущую погоду и прогноз сразу по координатам
                val weatherResponse = repository.getCurrentWeatherByCoords(lat, lon)
                val forecastResponse = repository.getForecastByCoords(lat, lon)
                val meteoResponse = repository.getHourlyForecast(lat, lon)

                applyResponses(weatherResponse, forecastResponse, meteoResponse)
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

    // ─── Общий хелпер: применяет три ответа API к uiState ──────────────────
    //
    // Вынесено отдельно, чтобы не дублировать код между searchWeather и searchWeatherByLocation

    private fun applyResponses(
        weatherResponse: io.weather.app.WeatherResponse,
        forecastResponse: io.weather.app.ForecastResponse,
        meteoResponse: io.weather.app.OpenMeteoResponse
    ) {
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
                precipitation = ((forecastResponse.list.firstOrNull()?.pop ?: 0.0) * 100).toInt()
            )
        }
    }
}