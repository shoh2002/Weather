package io.weather.app.data.repository

import io.weather.app.data.datasource.WeatherRemoteDataSource
import io.weather.app.data.model.domain.WeatherBundle
import io.weather.app.data.model.domain.WeatherResult
import io.weather.app.data.model.mapper.WeatherMapper
import java.util.Calendar

class WeatherRepositoryImpl(
    private val remoteDataSource: WeatherRemoteDataSource
) : WeatherRepository {

    override suspend fun getWeatherByCity(city: String): WeatherResult<WeatherBundle> =
        safeCall {
            val weatherDto = remoteDataSource.getCurrentWeatherByCity(city)
            val forecastDto = remoteDataSource.getForecastByCity(city)
            val meteoDto = remoteDataSource.getHourlyForecast(
                lat = weatherDto.coord.lat,
                lon = weatherDto.coord.lon
            )
            buildBundle(weatherDto, forecastDto, meteoDto)
        }

    override suspend fun getWeatherByCoords(
        lat: Double,
        lon: Double
    ): WeatherResult<WeatherBundle> =
        safeCall {
            val weatherDto = remoteDataSource.getCurrentWeatherByCoords(lat, lon)
            val forecastDto = remoteDataSource.getForecastByCoords(lat, lon)
            val meteoDto = remoteDataSource.getHourlyForecast(lat, lon)
            buildBundle(weatherDto, forecastDto, meteoDto)
        }

    // ─── Приватные хелперы ──────────────────────────────────────────────────

    private fun buildBundle(
        weatherDto: io.weather.app.data.model.remote.WeatherResponseDto,
        forecastDto: io.weather.app.data.model.remote.ForecastResponseDto,
        meteoDto: io.weather.app.data.model.remote.OpenMeteoResponseDto
    ): WeatherBundle {
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        // Переопределяем tempMin/tempMax по данным прогноза на сегодня (8 слотов по 3 ч = 24 ч)
        val todayTemps = forecastDto.list.take(8).map { it.main.temp }
        val current = WeatherMapper.toCurrentWeather(weatherDto).copy(
            tempMin = if (todayTemps.isNotEmpty()) todayTemps.min() else weatherDto.main.tempMin,
            tempMax = if (todayTemps.isNotEmpty()) todayTemps.max() else weatherDto.main.tempMax
        )

        return WeatherBundle(
            current = current,
            hourlyForecast = WeatherMapper.toHourlyForecast(meteoDto, nowHour),
            weekForecast = WeatherMapper.toWeekForecast(forecastDto),
            precipitation = WeatherMapper.extractPrecipitation(forecastDto)
        )
    }

    private suspend fun <T> safeCall(block: suspend () -> T): WeatherResult<T> = try {
        WeatherResult.Success(block())
    } catch (e: Exception) {
        WeatherResult.Error(
            message = e.message ?: "Неизвестная ошибка",
            cause = e
        )
    }
}
