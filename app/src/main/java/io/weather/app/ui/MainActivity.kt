package io.weather.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.weather.app.API_KEY
import io.weather.app.DayForecast
import io.weather.app.ForecastResponse
import io.weather.app.HourForecast
import io.weather.app.OpenMeteoResponse
import io.weather.app.WeatherResponse
import io.weather.app.client
import io.weather.app.ui.screen.MapScreen
import io.weather.app.ui.theme.WeatherAppTheme
import io.weather.app.weatherCodeToIcon
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val coroutineScope = rememberCoroutineScope()

            var map by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            var push by remember { mutableStateOf(false) }
            var name by remember { mutableStateOf("") }
            var id by remember { mutableStateOf("") }
            var weather by remember { mutableStateOf("") }
            var feelsLike by remember { mutableStateOf(0.0) }
            var tempMin by remember { mutableStateOf(0.0) }
            var tempMax by remember { mutableStateOf(0.0) }
            var humidity by remember { mutableStateOf(0) }
            var windSpeed by remember { mutableStateOf(0.0) }
            var description by remember { mutableStateOf("") }
            var errorMessage by remember { mutableStateOf("") }
            var weekForecast by remember { mutableStateOf<List<DayForecast>>(emptyList()) }
            var hourlyForecast by remember { mutableStateOf<List<HourForecast>>(emptyList()) }

            fun search() {
                val trimmedQuery = query.trim()
                if (trimmedQuery.isEmpty()) return
                query = trimmedQuery

                coroutineScope.launch {
                    try {
                        errorMessage = ""

                        val response: WeatherResponse =
                            client.get("https://api.openweathermap.org/data/2.5/weather") {
                                parameter("q", trimmedQuery)
                                parameter("units", "metric")
                                parameter("appid", API_KEY)
                                parameter("lang", "ru")
                            }.body()

                        val forecast: ForecastResponse =
                            client.get("https://api.openweathermap.org/data/2.5/forecast") {
                                parameter("q", trimmedQuery)
                                parameter("units", "metric")
                                parameter("appid", API_KEY)
                                parameter("lang", "ru")
                            }.body()

                        val lat = response.coord.lat
                        val lon = response.coord.lon

                        val meteo: OpenMeteoResponse =
                            client.get("https://api.open-meteo.com/v1/forecast") {
                                parameter("latitude", lat)
                                parameter("longitude", lon)
                                parameter("hourly", "temperature_2m,weathercode")
                                parameter("timezone", "auto")
                                parameter("forecast_days", "2")
                            }.body()

                        val nowHour = Calendar.getInstance()
                            .get(Calendar.HOUR_OF_DAY)

                        hourlyForecast = meteo.hourly.time
                            .take(24) // только сегодня
                            .mapIndexed { index, timeStr ->

                                val timePart = timeStr.substringAfter("T")
                                HourForecast(
                                    time = timePart,
                                    temp = meteo.hourly.temperature[index],
                                    icon = weatherCodeToIcon(meteo.hourly.weatherCode[index])
                                )
                            }
                            .filter { hourItem ->

                                val hour = hourItem.time.substringBefore(":").toIntOrNull() ?: 0
                                hour >= nowHour
                            }


                        val todayTemps = forecast.list.take(8).map { it.main.temp }
                        tempMin = todayTemps.min()
                        tempMax = todayTemps.max()


                        val grouped = forecast.list.groupBy { it.dtTxt.take(10) }
                        val dayNames = listOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")

                        weekForecast = grouped.entries
                            .drop(1)
                            .take(5)
                            .map { (dateStr, items) ->
                                val parts = dateStr.split("-")
                                val dayOfWeek = if (parts.size == 3) {
                                    val cal = Calendar.getInstance()
                                    cal.set(
                                        parts[0].toInt(),
                                        parts[1].toInt() - 1,
                                        parts[2].toInt()
                                    )
                                    dayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
                                } else dateStr

                                DayForecast(
                                    date = dayOfWeek,
                                    tempMax = items.maxOf { it.main.temp },
                                    tempMin = items.minOf { it.main.temp },
                                    description = items[items.size / 2]
                                        .weather.firstOrNull()?.description ?: ""
                                )
                            }

                        weather = response.main.temp.toString()
                        feelsLike = response.main.feelsLike
                        humidity = response.main.humidity
                        windSpeed = response.wind.speed
                        description = response.weather.firstOrNull()?.description ?: ""
                        id = response.id.toString()
                        name = response.name
                        push = true

                    } catch (e: Exception) {
                        errorMessage = "Ошибка: ${e.message}"
                        push = false
                    }
                }
            }

            WeatherAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (map) {
                        MapScreen()
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            item {
                                TextButton(onClick = { map = true }) {
                                    Text("Карта")
                                }
                            }

                            item {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    TextField(
                                        value = query,
                                        onValueChange = { newValue ->
                                            if (!newValue.contains('\n')) query = newValue
                                        },
                                        placeholder = { Text("Поиск города") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            imeAction = ImeAction.Search
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onSearch = { search() }
                                        )
                                    )
                                    IconButton(onClick = { search() }) {
                                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                                    }
                                }
                            }


                            item {
                                if (errorMessage.isNotEmpty()) {
                                    Text(
                                        text = errorMessage,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }


                            item {
                                if (push && query.isNotEmpty()) {
                                    WeatherCard(
                                        name = name,
                                        temp = weather,
                                        feelsLike = feelsLike,
                                        tempMin = tempMin,
                                        tempMax = tempMax,
                                        humidity = humidity,
                                        windSpeed = windSpeed,
                                        description = description
                                    )
                                }
                            }


                            item {
                                if (hourlyForecast.isNotEmpty()) {
                                    HourlyForecastCard(hours = hourlyForecast)
                                }
                            }


                            item {
                                if (weekForecast.isNotEmpty()) {
                                    WeekForecastCard(days = weekForecast)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun WeatherCard(
    name: String,
    temp: String,
    feelsLike: Double,
    tempMin: Double,
    tempMax: Double,
    humidity: Int,
    windSpeed: Double,
    description: String
) {
    val tempValue = temp.toDoubleOrNull() ?: 0.0
    val tempSign = if (tempValue >= 0) "+" else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$tempSign${String.format("%.1f", tempValue)}°C · $description",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeatherMetric(
                label = "Ощущается",
                value = "${if (feelsLike >= 0) "+" else ""}${String.format("%.1f", feelsLike)}°C",
                modifier = Modifier.weight(1f)
            )
            WeatherMetric(
                label = "Макс / Мин",
                value = "${String.format("%.0f", tempMax)}° / ${String.format("%.0f", tempMin)}°",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeatherMetric(
                label = "Влажность",
                value = "$humidity%",
                modifier = Modifier.weight(1f)
            )
            WeatherMetric(
                label = "Скорость ветра",
                value = "${String.format("%.1f", windSpeed)} м/с",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun WeatherMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}


@Composable
fun HourlyForecastCard(hours: List<HourForecast>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Сегодня по часам",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                hours.forEach { hour ->
                    HourItem(hour = hour)
                }
            }
        }
    }
}

@Composable
fun HourItem(hour: HourForecast) {
    Column(
        modifier = Modifier
            .widthIn(min = 56.dp)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = hour.time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Text(
            text = hour.icon,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        Text(
            text = "${String.format("%.0f", hour.temp)}°",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun WeekForecastCard(days: List<DayForecast>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Прогноз на 5 дней",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        days.forEach { day ->
            ForecastRow(day = day)
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp
            )
        }
    }
}

@Composable
fun ForecastRow(day: DayForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = day.date,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(40.dp)
        )
        Text(
            text = day.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )

        Text(
            text = "${String.format("%.0f", day.tempMax)}°",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.End
        )
        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${String.format("%.0f", day.tempMin)}°",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.End
        )
    }
}
