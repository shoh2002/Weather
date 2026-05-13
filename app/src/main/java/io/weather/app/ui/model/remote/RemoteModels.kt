package io.weather.app.data.model.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ─── OpenWeatherMap ───────────────────────────────────────────────────────────

@Serializable
data class WeatherResponseDto(
    val name: String,
    val main: MainDataDto,
    val weather: List<WeatherDescDto>,
    val wind: WindDataDto,
    val coord: CoordDataDto
)

@Serializable
data class MainDataDto(
    val temp: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("temp_min") val tempMin: Double,
    @SerialName("temp_max") val tempMax: Double,
    val humidity: Int
)

@Serializable
data class WeatherDescDto(
    val description: String,
    val icon: String
)

@Serializable
data class WindDataDto(val speed: Double)

@Serializable
data class CoordDataDto(val lat: Double, val lon: Double)

@Serializable
data class ForecastResponseDto(val list: List<ForecastItemDto>)

@Serializable
data class ForecastItemDto(
    @SerialName("dt_txt") val dtTxt: String,
    val main: MainDataDto,
    val weather: List<WeatherDescDto>,
    @SerialName("pop") val pop: Double = 0.0
)

// ─── Open-Meteo ───────────────────────────────────────────────────────────────

@Serializable
data class OpenMeteoResponseDto(val hourly: HourlyDataDto)

@Serializable
data class HourlyDataDto(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature: List<Double>,
    @SerialName("weathercode") val weatherCode: List<Int>
)
