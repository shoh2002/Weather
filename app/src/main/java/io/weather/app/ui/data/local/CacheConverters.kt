package io.weather.app.data.local

import io.weather.app.data.local.entity.WeatherCacheEntity
import io.weather.app.data.model.domain.CurrentWeather
import io.weather.app.data.model.domain.DayForecast
import io.weather.app.data.model.domain.HourForecast
import io.weather.app.data.model.domain.WeatherBundle
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class HourForecastJson(
    val time: String,
    val temp: Double,
    val iconCode: Int
)

@Serializable
data class DayForecastJson(
    val date: String,
    val tempMax: Double,
    val tempMin: Double,
    val description: String,
    val iconCode: Int
)

private val json = Json { ignoreUnknownKeys = true }

// ── Конвертеры HourForecast ─────────────────────────────────────────────────

fun List<HourForecast>.toHourlyJson(): String = json.encodeToString(
    map { HourForecastJson(it.time, it.temp, it.iconCode) }
)

fun String.toHourForecastList(): List<HourForecast> = try {
    json.decodeFromString<List<HourForecastJson>>(this)
        .map { HourForecast(it.time, it.temp, it.iconCode) }
} catch (e: Exception) {
    emptyList()
}

// ── Конвертеры DayForecast ──────────────────────────────────────────────────

fun List<DayForecast>.toWeeklyJson(): String = json.encodeToString(
    map { DayForecastJson(it.date, it.tempMax, it.tempMin, it.description, it.iconCode) }
)

fun String.toDayForecastList(): List<DayForecast> = try {
    json.decodeFromString<List<DayForecastJson>>(this)
        .map { DayForecast(it.date, it.tempMax, it.tempMin, it.description, it.iconCode) }
} catch (e: Exception) {
    emptyList()
}

// ── WeatherBundle → WeatherCacheEntity ─────────────────────────────────────

fun WeatherBundle.toCacheEntity(): WeatherCacheEntity = WeatherCacheEntity(
    cityName = current.cityName,
    temp = current.temp,
    feelsLike = current.feelsLike,
    tempMin = current.tempMin,
    tempMax = current.tempMax,
    humidity = current.humidity,
    windSpeed = current.windSpeed,
    description = current.description,
    iconCode = current.iconCode,
    precipitation = precipitation,
    lat = current.lat,
    lon = current.lon,
    hourlyJson = hourlyForecast.toHourlyJson(),
    weeklyJson = weekForecast.toWeeklyJson()
)

// ── WeatherCacheEntity → WeatherBundle ─────────────────────────────────────

fun WeatherCacheEntity.toWeatherBundle(): WeatherBundle {
    val current = CurrentWeather(
        cityName = cityName,
        lat = lat,
        lon = lon,
        temp = temp,
        feelsLike = feelsLike,
        tempMin = tempMin,
        tempMax = tempMax,
        humidity = humidity,
        windSpeed = windSpeed,
        description = description,
        iconCode = iconCode
    )
    return WeatherBundle(
        current = current,
        hourlyForecast = hourlyJson.toHourForecastList(),
        weekForecast = weeklyJson.toDayForecastList(),
        precipitation = precipitation,
        loadedAt = formatTime(cachedAt)

    )
}