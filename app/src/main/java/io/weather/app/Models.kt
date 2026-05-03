package io.weather.app

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val API_KEY = "e45fc41e8957c71c8de6c3b0263fc9e3"

val client = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

// --- Data классы для UI ---

data class HourForecast(
    val time: String,
    val temp: Double,
    val icon: String
)

data class DayForecast(
    val date: String,
    val tempMax: Double,
    val tempMin: Double,
    val description: String
)

// --- OpenWeatherMap ---

@Serializable
data class WeatherResponse(
    val name: String,
    val main: MainData,
    val weather: List<WeatherDesc>,
    val wind: WindData,
    val coord: CoordData
)

@Serializable
data class MainData(
    val temp: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("temp_min") val tempMin: Double,
    @SerialName("temp_max") val tempMax: Double,
    val humidity: Int
)

@Serializable
data class WeatherDesc(
    val description: String,
    val icon: String
)

@Serializable
data class WindData(val speed: Double)

@Serializable
data class CoordData(val lat: Double, val lon: Double)

@Serializable
data class ForecastResponse(val list: List<ForecastItem>)

@Serializable
data class ForecastItem(
    @SerialName("dt_txt") val dtTxt: String,
    val main: MainData,
    val weather: List<WeatherDesc>
)

// --- Open-Meteo ---

@Serializable
data class OpenMeteoResponse(val hourly: HourlyData)

@Serializable
data class HourlyData(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature: List<Double>,
    @SerialName("weathercode") val weatherCode: List<Int>
)

// --- Иконки погоды ---

fun weatherCodeToIcon(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2, 3 -> "⛅"
    45, 48 -> "🌫️"
    51, 53, 55 -> "🌦️"
    61, 63, 65 -> "🌧️"
    71, 73, 75 -> "❄️"
    80, 81, 82 -> "🌧️"
    95 -> "⛈️"
    else -> "🌡️"
}