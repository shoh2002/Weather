package io.weather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.weather.app.data.model.domain.DayForecast
import io.weather.app.data.model.domain.HourForecast
import io.weather.app.data.model.domain.WeatherResult
import io.weather.app.data.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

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
    val precipitation: Int = 0,
    val lastUpdated: String = ""   // ← время последнего обновления
)

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        searchWeather("Худжанд")
    }

    // ── Поиск по названию города ────────────────────────────────────────────

    fun searchWeather(city: String) {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = "") }
            when (val result = repository.getWeatherByCity(trimmed)) {
                is WeatherResult.Success -> applyBundle(result.data)
                is WeatherResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ошибка: ${result.message}",
                        hasData = false
                    )
                }
                is WeatherResult.Loading -> Unit
            }
        }
    }

    // ── Поиск по координатам (карта / Places) ───────────────────────────────

    fun searchWeatherByLocation(lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = "") }
            when (val result = repository.getWeatherByCoords(lat, lon)) {
                is WeatherResult.Success -> applyBundle(result.data)
                is WeatherResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ошибка: ${result.message}",
                        hasData = false
                    )
                }

                is WeatherResult.Loading -> Unit
            }
        }
    }

    // ── Принудительное обновление (минуя кэш) ───────────────────────────────

    fun refresh() {
        val city = _uiState.value.cityName
        if (city.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = "") }
            val repo = repository as? io.weather.app.data.repository.WeatherRepositoryImpl
            if (repo != null) {
                when (val result = repo.forceRefreshByCity(city)) {
                    is WeatherResult.Success -> applyBundle(result.data)
                    is WeatherResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = "Ошибка: ${result.message}")
                    }

                    is WeatherResult.Loading -> Unit
                }
            }
        }
    }

    // ── Приватный хелпер: бандл → UiState ──────────────────────────────────

    private fun applyBundle(bundle: io.weather.app.data.model.domain.WeatherBundle) {
        val formatted = bundle.loadedAt
            ?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
            ?: ""
        _uiState.update {
            it.copy(
                cityName = bundle.current.cityName,
                temp = bundle.current.temp,
                feelsLike = bundle.current.feelsLike,
                tempMin = bundle.current.tempMin,
                tempMax = bundle.current.tempMax,
                humidity = bundle.current.humidity,
                windSpeed = bundle.current.windSpeed,
                description = bundle.current.description,
                iconCode = bundle.current.iconCode,
                hourlyForecast = bundle.hourlyForecast,
                weekForecast = bundle.weekForecast,
                precipitation = bundle.precipitation,
                isLoading = false,
                hasData = true,
                errorMessage = "",
                lastUpdated = formatted
            )
        }
    }
}