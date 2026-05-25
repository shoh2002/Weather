package io.weather.app.data.repository

//import io.weather.app.data.local.CacheConverters.toWeatherBundle
//import io.weather.app.data.local.CacheConverters.toCacheEntity
import io.weather.app.data.datasource.WeatherLocalDataSource
import io.weather.app.data.datasource.WeatherRemoteDataSource
import io.weather.app.data.local.entity.SearchHistoryEntity
import io.weather.app.data.local.toCacheEntity
import io.weather.app.data.local.toWeatherBundle
import io.weather.app.data.model.domain.WeatherBundle
import io.weather.app.data.model.domain.WeatherResult
import io.weather.app.data.model.mapper.WeatherMapper
import java.util.Calendar

/**
 * Обновлённый репозиторий с поддержкой кэша и истории поиска.
 *
 * Логика работы:
 * 1. Проверяем кэш — если данные свежие (< 12ч) — возвращаем кэш
 * 2. Если кэш устарел или нет — идём в интернет
 * 3. Если интернета нет — возвращаем кэш даже устаревший
 * 4. После успешного запроса — сохраняем в кэш и историю
 */
class WeatherRepositoryImpl(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val localDataSource: WeatherLocalDataSource
) : WeatherRepository {

    // ── История поиска (Flow — автообновление UI) ───────────────────────────

    fun getSearchHistory() = localDataSource.getSearchHistory()

    suspend fun deleteFromHistory(cityName: String) =
        localDataSource.deleteFromHistory(cityName)

    suspend fun clearHistory() = localDataSource.clearHistory()

    // ── Поиск по городу ─────────────────────────────────────────────────────

    override suspend fun getWeatherByCity(
        city: String,
        saveToHistory: Boolean   // false — при автозагрузке на старте
    ): WeatherResult<WeatherBundle> {
        val cached = localDataSource.getCachedWeather(city)
        if (cached != null && cached.isFresh()) {
            // Сохраняем в историю только если пользователь сам искал
            if (saveToHistory) saveToHistory(cached.toWeatherBundle())
            return WeatherResult.Success(cached.toWeatherBundle())
        }

        return try {
            val bundle = fetchFromRemoteByCity(city)
            if (saveToHistory) {
                saveToLocalStorage(bundle)   // кэш + история
            } else {
                localDataSource.saveWeatherToCache(bundle.toCacheEntity()) // только кэш
                localDataSource.cleanOldCache()
            }
            WeatherResult.Success(bundle)
        } catch (e: Exception) {
            if (cached != null) {
                if (saveToHistory) saveToHistory(cached.toWeatherBundle())
                WeatherResult.Success(cached.toWeatherBundle())
            } else {
                WeatherResult.Error("Нет подключения к интернету", e)
            }
        }
    }

    // ── Поиск по координатам ────────────────────────────────────────────────

    override suspend fun getWeatherByCoords(
        lat: Double,
        lon: Double
    ): WeatherResult<WeatherBundle> {
        // Шаг 1: проверяем кэш по координатам
        val cached = localDataSource.getCachedWeatherByCoords(lat, lon)
        if (cached != null && cached.isFresh()) {
            return WeatherResult.Success(cached.toWeatherBundle())
        }

        // Шаг 2: идём в интернет
        return try {
            val bundle = fetchFromRemoteByCoords(lat, lon)
            // Шаг 3: сохраняем
            saveToLocalStorage(bundle)
            WeatherResult.Success(bundle)
        } catch (e: Exception) {
            if (cached != null) {
                WeatherResult.Success(cached.toWeatherBundle())
            } else {
                WeatherResult.Error("Нет подключения к интернету", e)
            }
        }
    }

    // ── Принудительное обновление (минуя кэш) ───────────────────────────────

    suspend fun forceRefreshByCity(city: String): WeatherResult<WeatherBundle> {
        return try {
            val bundle = fetchFromRemoteByCity(city)
            localDataSource.saveWeatherToCache(bundle.toCacheEntity())
            localDataSource.cleanOldCache()
            WeatherResult.Success(bundle)
        } catch (e: Exception) {
            WeatherResult.Error("Нет подключения к интернету", e)
        }
    }

    // ── Приватные методы ────────────────────────────────────────────────────

    private suspend fun fetchFromRemoteByCity(city: String): WeatherBundle {
        val weatherDto = remoteDataSource.getCurrentWeatherByCity(city)
        val forecastDto = remoteDataSource.getForecastByCity(city)
        val meteoDto = remoteDataSource.getHourlyForecast(
            lat = weatherDto.coord.lat,
            lon = weatherDto.coord.lon
        )
        return buildBundle(weatherDto, forecastDto, meteoDto)
    }

    private suspend fun fetchFromRemoteByCoords(lat: Double, lon: Double): WeatherBundle {
        val weatherDto = remoteDataSource.getCurrentWeatherByCoords(lat, lon)
        val forecastDto = remoteDataSource.getForecastByCoords(lat, lon)
        val meteoDto = remoteDataSource.getHourlyForecast(lat, lon)
        return buildBundle(weatherDto, forecastDto, meteoDto)
    }

    private fun buildBundle(
        weatherDto: io.weather.app.data.model.remote.WeatherResponseDto,
        forecastDto: io.weather.app.data.model.remote.ForecastResponseDto,
        meteoDto: io.weather.app.data.model.remote.OpenMeteoResponseDto
    ): WeatherBundle {
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val todayTemps = forecastDto.list.take(8).map { it.main.temp }
        val current = WeatherMapper.toCurrentWeather(weatherDto).copy(
            tempMin = if (todayTemps.isNotEmpty()) todayTemps.min() else weatherDto.main.tempMin,
            tempMax = if (todayTemps.isNotEmpty()) todayTemps.max() else weatherDto.main.tempMax
        )
        return WeatherBundle(
            current = current,
            hourlyForecast = WeatherMapper.toHourlyForecast(meteoDto, nowHour),
            weekForecast = WeatherMapper.toWeekForecast(forecastDto),
            precipitation = WeatherMapper.extractPrecipitation(forecastDto),
            loadedAt = java.time.LocalDateTime.now()
        )
    }

    /**
     * Сохраняет погоду в кэш И историю поиска.
     * Вызывается когда пользователь сам нашёл город.
     */
    private suspend fun saveToLocalStorage(bundle: WeatherBundle) {
        localDataSource.saveWeatherToCache(bundle.toCacheEntity())
        saveToHistory(bundle)
        localDataSource.cleanOldCache()
    }

    /**
     * Сохраняет только в историю поиска (без обновления кэша).
     * Вызывается когда кэш свежий, но пользователь явно выбрал город.
     */
    private suspend fun saveToHistory(bundle: WeatherBundle) {
        localDataSource.saveToHistory(
            SearchHistoryEntity(
                cityName = bundle.current.cityName,
                country = "",
                temp = bundle.current.temp,
                tempMax = bundle.current.tempMax,
                tempMin = bundle.current.tempMin,
                description = bundle.current.description,
                iconCode = bundle.current.iconCode,
                lat = bundle.current.lat,
                lon = bundle.current.lon
            )
        )
    }
}