package io.weather.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Таблица кэша погоды в базе данных Room.
 *
 * Хранит полные данные погоды для каждого города.
 * Кэш действителен 24 часа — если данные старше, идём в интернет.
 * Если интернета нет — показываем кэш даже старый.
 *
 * @param cityName        название города (главный ключ)
 * @param temp            температура
 * @param feelsLike       ощущается как
 * @param tempMin         минимум
 * @param tempMax         максимум
 * @param humidity        влажность %
 * @param windSpeed       скорость ветра м/с
 * @param description     описание ("ясно", "дождь" и т.д.)
 * @param iconCode        код иконки OWM
 * @param precipitation   осадки %
 * @param lat             широта
 * @param lon             долгота
 * @param hourlyJson      почасовой прогноз в формате JSON-строки
 * @param weeklyJson      недельный прогноз в формате JSON-строки
 * @param cachedAt        время кэширования (миллисекунды)
 */
@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey
    val cityName: String,
    val temp: Double,
    val feelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val windSpeed: Double,
    val description: String,
    val iconCode: String,
    val precipitation: Int,
    val lat: Double,
    val lon: Double,
    val hourlyJson: String,   // сохраняем как JSON-строку
    val weeklyJson: String,   // сохраняем как JSON-строку
    val cachedAt: Long = System.currentTimeMillis()
) {
    /**
     * Проверяет актуальность кэша.
     * Возвращает true если данные свежее 12 часов.
     */
    fun isFresh(): Boolean {
        val twentyFourHours = 12 * 60 * 60 * 1000L
        return System.currentTimeMillis() - cachedAt < twentyFourHours
    }

    fun formatTime(cachedAt: Long): LocalDateTime {
        return Instant.ofEpochMilli(cachedAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
    }
}
