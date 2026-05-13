package io.weather.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.weather.app.data.local.entity.WeatherCacheEntity


@Dao
interface WeatherCacheDao {


    @Query("SELECT * FROM weather_cache WHERE cityName = :cityName LIMIT 1")
    suspend fun getCachedWeather(cityName: String): WeatherCacheEntity?

    /**
     * Получить кэшированную погоду по координатам.
     * Ищем ближайший город в радиусе ~1 км (0.01 градус ≈ 1 км).
     */
    @Query(
        """
        SELECT * FROM weather_cache 
        WHERE ABS(lat - :lat) < 0.01 AND ABS(lon - :lon) < 0.01 
        LIMIT 1
    """
    )
    suspend fun getCachedWeatherByCoords(lat: Double, lon: Double): WeatherCacheEntity?

    /**
     * Сохранить погоду в кэш.
     * REPLACE: если данные для этого города уже есть — обновить.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheWeather(weather: WeatherCacheEntity)

    /**
     * Удалить устаревший кэш (старше 48 часов).
     * Чистим чтобы база не росла бесконечно.
     */
    @Query("DELETE FROM weather_cache WHERE cachedAt < :timestamp")
    suspend fun deleteOldCache(timestamp: Long)
}
