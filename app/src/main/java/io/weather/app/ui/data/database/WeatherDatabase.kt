package io.weather.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import io.weather.app.data.local.dao.SearchHistoryDao
import io.weather.app.data.local.dao.WeatherCacheDao
import io.weather.app.data.local.entity.SearchHistoryEntity
import io.weather.app.data.local.entity.WeatherCacheEntity

/**
 * Главный класс базы данных Room.
 *
 * @Database — говорит Room что это база данных
 * entities   — список таблиц (каждый Entity = одна таблица)
 * version    — версия базы. Если добавишь новое поле — увеличь на 1
 *
 * Паттерн Singleton — база создаётся только один раз за жизнь приложения.
 */
@Database(
    entities = [
        SearchHistoryEntity::class,  // таблица search_history
        WeatherCacheEntity::class    // таблица weather_cache
    ],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {

    // Room сам реализует эти методы — возвращает наши DAO
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        // @Volatile — значение сразу видно всем потокам
        @Volatile
        private var INSTANCE: WeatherDatabase? = null

        /**
         * Получить единственный экземпляр базы данных.
         * Если база ещё не создана — создаём. Если уже есть — возвращаем существующую.
         */
        fun getInstance(context: Context): WeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    WeatherDatabase::class.java,
                    "weather_database"  // имя файла базы на телефоне
                )
                    .fallbackToDestructiveMigration() // при обновлении версии — пересоздать базу
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
