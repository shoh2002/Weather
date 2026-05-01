package io.weather.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val client = HttpClient(Android) {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }
        )
    }
}

const val API_KEY = ""

@Serializable
data class WeatherResponse(
    val coord: Coord,
    val weather: List<Weather>,
    val base: String,
    val main: Main,
    val visibility: Int,
    val wind: Wind,
    val clouds: Clouds,
    val dt: Long,
    val sys: Sys,
    val timezone: Int,
    val id: Int,
    val name: String,
    val cod: Int
)

@Serializable
data class Coord(
    val lon: Double,
    val lat: Double
)

@Serializable
data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

@Serializable
data class Main(
    val temp: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("temp_min") val tempMin: Double,
    @SerialName("temp_max") val tempMax: Double,
    val pressure: Int,
    val humidity: Int,
    @SerialName("sea_level") val seaLevel: Int? = null,
    @SerialName("grnd_level") val grndLevel: Int? = null
)

@Serializable
data class Wind(
    val speed: Double,
    val deg: Int
)

@Serializable
data class Clouds(
    val all: Int
)

@Serializable
data class Sys(
    val type: Int? = null,
    val id: Int? = null,
    val country: String,
    val sunrise: Long,
    val sunset: Long
)

@Serializable
data class ForecastResponse(
    val list: List<ForecastItem>
)

@Serializable
data class ForecastItem(
    val main: Main,
    val dt: Long,
    @SerialName("dt_txt") val dtTxt: String,
    val weather: List<Weather>
)

@Serializable
data class OpenMeteoResponse(
    val hourly: HourlyData
)

@Serializable
data class HourlyData(
    val time: List<String>,                  // "2025-04-26T15:00"
    @SerialName("temperature_2m")
    val temperature: List<Double>,           // температура по часам
    @SerialName("weathercode")
    val weatherCode: List<Int>               // код погоды по часам
)

data class HourForecast(
    val time: String,        // "15:00"
    val temp: Double,        // температура
    val icon: String         // эмодзи иконка погоды
)

data class DayForecast(
    val date: String,
    val tempMax: Double,
    val tempMin: Double,
    val description: String
)

fun weatherCodeToIcon(code: Int): String = when (code) {
    0 -> "☀️"           // ясно
    1, 2 -> "🌤️"       // преимущественно ясно
    3 -> "☁️"           // пасмурно
    45, 48 -> "🌫️"     // туман
    51, 53, 55 -> "🌦️" // морось
    61, 63, 65 -> "🌧️" // дождь
    71, 73, 75 -> "❄️"  // снег
    80, 81, 82 -> "🌧️" // ливень
    95 -> "⛈️"          // гроза
    96, 99 -> "⛈️"      // гроза с градом
    else -> "🌡️"
}
