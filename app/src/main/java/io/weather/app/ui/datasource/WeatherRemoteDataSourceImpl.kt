package io.weather.app.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.weather.app.data.model.remote.ForecastResponseDto
import io.weather.app.data.model.remote.OpenMeteoResponseDto
import io.weather.app.data.model.remote.WeatherResponseDto

private const val OWM_BASE_URL = "https://api.openweathermap.org/data/2.5"
private const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/v1"

class WeatherRemoteDataSourceImpl(
    private val httpClient: HttpClient,
    private val apiKey: String
) : WeatherRemoteDataSource {

    // ── По названию города ──────────────────────────────────────────────────

    override suspend fun getCurrentWeatherByCity(city: String): WeatherResponseDto =
        httpClient.get("$OWM_BASE_URL/weather") {
            parameter("q", city)
            parameter("units", "metric")
            parameter("appid", apiKey)
            parameter("lang", "ru")
        }.body()

    override suspend fun getForecastByCity(city: String): ForecastResponseDto =
        httpClient.get("$OWM_BASE_URL/forecast") {
            parameter("q", city)
            parameter("units", "metric")
            parameter("appid", apiKey)
            parameter("lang", "ru")
        }.body()

    // ── По координатам ──────────────────────────────────────────────────────

    override suspend fun getCurrentWeatherByCoords(lat: Double, lon: Double): WeatherResponseDto =
        httpClient.get("$OWM_BASE_URL/weather") {
            parameter("lat", lat)
            parameter("lon", lon)
            parameter("units", "metric")
            parameter("appid", apiKey)
            parameter("lang", "ru")
        }.body()

    override suspend fun getForecastByCoords(lat: Double, lon: Double): ForecastResponseDto =
        httpClient.get("$OWM_BASE_URL/forecast") {
            parameter("lat", lat)
            parameter("lon", lon)
            parameter("units", "metric")
            parameter("appid", apiKey)
            parameter("lang", "ru")
        }.body()

    // ── Open-Meteo ──────────────────────────────────────────────────────────

    override suspend fun getHourlyForecast(lat: Double, lon: Double): OpenMeteoResponseDto =
        httpClient.get("$OPEN_METEO_BASE_URL/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("hourly", "temperature_2m,weathercode")
            parameter("timezone", "auto")
            parameter("forecast_days", "2")
        }.body()
}
