package io.weather.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WeatherCard(
    name: String,
    temp: Double,
    feelsLike: Double,
    tempMin: Double,
    tempMax: Double,
    humidity: Int,
    windSpeed: Double,
    description: String
) {
    val tempSign = if (temp >= 0) "+" else ""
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
            text = "$tempSign${String.format("%.1f", temp)}°C · $description",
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
