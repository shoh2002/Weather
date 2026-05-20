package io.weather.app.data.model.domain

import java.time.LocalDateTime

/**
 * Доменные модели — чистые Kotlin-классы без аннотаций сериализации.
 * ViewModel и UI работают только с этими моделями.
 * Маппинг из DTO → Domain находится в mapper-слое.
 */

data class CurrentWeather(
    val cityName: String,
    val lat: Double,
    val lon: Double,
    val temp: Double,
    val feelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val windSpeed: Double,
    val description: String,
    val iconCode: String
)

data class HourForecast(
    val time: String,
    val temp: Double,
    val iconCode: Int
)

data class DayForecast(
    val date: String,
    val tempMax: Double,
    val tempMin: Double,
    val description: String,
    val iconCode: Int
)

data class WeatherBundle(
    val current: CurrentWeather,
    val hourlyForecast: List<HourForecast>,
    val weekForecast: List<DayForecast>,
    val precipitation: Int,
    val loadedAt: LocalDateTime
)

/**
 * Обёртка результата операции — заменяет throws/try-catch во ViewModel.
 */
sealed class WeatherResult<out T> {
    data class Success<T>(val data: T) : WeatherResult<T>()
    data class Error(val message: String, val cause: Throwable? = null) : WeatherResult<Nothing>()
    data object Loading : WeatherResult<Nothing>()
}
