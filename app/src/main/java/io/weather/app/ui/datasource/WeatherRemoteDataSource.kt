package io.weather.app.data.datasource

import io.weather.app.data.model.remote.ForecastResponseDto
import io.weather.app.data.model.remote.OpenMeteoResponseDto
import io.weather.app.data.model.remote.WeatherResponseDto

/**
 * Интерфейс удалённого источника данных.
 * Repository зависит от абстракции — легко мокируется в тестах.
 */
interface WeatherRemoteDataSource {

    // ── По названию города ──────────────────────────────────────────────────
    suspend fun getCurrentWeatherByCity(city: String): WeatherResponseDto
    suspend fun getForecastByCity(city: String): ForecastResponseDto

    // ── По координатам ──────────────────────────────────────────────────────
    suspend fun getCurrentWeatherByCoords(lat: Double, lon: Double): WeatherResponseDto
    suspend fun getForecastByCoords(lat: Double, lon: Double): ForecastResponseDto

    // ── Open-Meteo (почасовой, всегда по координатам) ───────────────────────
    suspend fun getHourlyForecast(lat: Double, lon: Double): OpenMeteoResponseDto
}
