package io.weather.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.weather.app.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface SearchHistoryDao {


    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 5")
    fun getRecentCities(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: SearchHistoryEntity)


    @Query(
        """
        DELETE FROM search_history 
        WHERE cityName NOT IN (
            SELECT cityName FROM search_history 
            ORDER BY timestamp DESC 
            LIMIT 5
        )
    """
    )
    suspend fun keepOnlyLastFive()

    @Query("DELETE FROM search_history WHERE cityName = :cityName")
    suspend fun deleteCity(cityName: String)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}
