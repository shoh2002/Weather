package io.weather.app.data.datasource

import io.weather.app.data.local.dao.SearchHistoryDao
import io.weather.app.data.local.dao.WeatherCacheDao
import io.weather.app.data.local.entity.SearchHistoryEntity
import io.weather.app.data.local.entity.WeatherCacheEntity
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс локального источника данных.
 * Repository работает через этот контракт — не знает про Room напрямую.
 */
interface WeatherLocalDataSource {

    // ── История поиска ──────────────────────────────────────────────────────
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>>
    suspend fun saveToHistory(city: SearchHistoryEntity)
    suspend fun deleteFromHistory(cityName: String)
    suspend fun clearHistory()

    // ── Кэш погоды ─────────────────────────────────────────────────────────
    suspend fun getCachedWeather(cityName: String): WeatherCacheEntity?
    suspend fun getCachedWeatherByCoords(lat: Double, lon: Double): WeatherCacheEntity?
    suspend fun saveWeatherToCache(weather: WeatherCacheEntity)
    suspend fun cleanOldCache()
}

/**
 * Реализация локального источника данных через Room DAO.
 * Только вызывает DAO-методы — никакой логики.
 */
class WeatherLocalDataSourceImpl(
    private val searchHistoryDao: SearchHistoryDao,
    private val weatherCacheDao: WeatherCacheDao
) : WeatherLocalDataSource {

    // ── История поиска ──────────────────────────────────────────────────────

    override fun getSearchHistory(): Flow<List<SearchHistoryEntity>> =
        searchHistoryDao.getRecentCities()

    override suspend fun saveToHistory(city: SearchHistoryEntity) {
        searchHistoryDao.insertCity(city)
        searchHistoryDao.keepOnlyLastFive() // сразу удаляем лишнее
    }

    override suspend fun deleteFromHistory(cityName: String) =
        searchHistoryDao.deleteCity(cityName)

    override suspend fun clearHistory() =
        searchHistoryDao.clearAll()

    // ── Кэш погоды ─────────────────────────────────────────────────────────

    override suspend fun getCachedWeather(cityName: String): WeatherCacheEntity? =
        weatherCacheDao.getCachedWeather(cityName)

    override suspend fun getCachedWeatherByCoords(lat: Double, lon: Double): WeatherCacheEntity? =
        weatherCacheDao.getCachedWeatherByCoords(lat, lon)

    override suspend fun saveWeatherToCache(weather: WeatherCacheEntity) =
        weatherCacheDao.cacheWeather(weather)

    override suspend fun cleanOldCache() {
        // Удаляем кэш старше 48 часов
        val fortyEightHoursAgo = System.currentTimeMillis() - 48 * 60 * 60 * 1000L
        weatherCacheDao.deleteOldCache(fortyEightHoursAgo)
    }
}
