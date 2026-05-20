package io.weather.app.data.repository

import io.weather.app.data.model.domain.WeatherBundle
import io.weather.app.data.model.domain.WeatherResult

interface WeatherRepository {
    suspend fun getWeatherByCity(
        city: String,
        saveToHistory: Boolean = true
    ): WeatherResult<WeatherBundle>
    suspend fun getWeatherByCoords(lat: Double, lon: Double): WeatherResult<WeatherBundle>
}