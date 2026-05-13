package io.weather.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Таблица истории поиска в базе данных Room.
 *
 * Каждая строка = один город который пользователь искал.
 * Хранит последние 5 городов.
 *
 * @param cityName    название города (главный ключ — не может повторяться)
 * @param country     страна (например "Tajikistan")
 * @param temp        текущая температура
 * @param tempMax     максимальная температура
 * @param tempMin     минимальная температура
 * @param description описание погоды ("ясно", "облачно" и т.д.)
 * @param iconCode    код иконки погоды ("01d", "10n" и т.д.)
 * @param lat         широта — нужна чтобы загрузить погоду без интернета
 * @param lon         долгота
 * @param timestamp   время сохранения (миллисекунды) — для сортировки по новизне
 */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey
    val cityName: String,
    val country: String,
    val temp: Double,
    val tempMax: Double,
    val tempMin: Double,
    val description: String,
    val iconCode: String,
    val lat: Double,
    val lon: Double,
    val timestamp: Long = System.currentTimeMillis()
)
