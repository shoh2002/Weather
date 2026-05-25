package io.weather.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.weather.app.R

fun weatherIconRes(iconCode: String): Int {
    return when (iconCode) {
        "01d" -> R.drawable.sunny
        "01n" -> R.drawable.clear_night
        "02d", "02n" -> R.drawable.cloudy
        "03d", "03n",
        "04d", "04n" -> R.drawable.cloud
        "09d", "09n",
        "10d", "10n" -> R.drawable.light_rain

        "13d", "13n" -> R.drawable.snow
        "50d", "50n" -> R.drawable.fug
        else -> R.drawable.cloudy
    }
}

@Composable
fun WeatherCard(
    name: String,
    temp: Double,
    feelsLike: Double,
    tempMin: Double,
    tempMax: Double,
    humidity: Int,
    windSpeed: Double,
    description: String,
    precipitation: Int = 0,
    iconCode: String = "",
    lastUpdated: String = "",
    onRefresh: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1C4FA0), Color(0xFF0D47A1), Color(0xFF0A2D7A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Кнопка обновления + дата ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (lastUpdated.isNotEmpty()) {
                    Text(
                        text = "обновлено $lastUpdated",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(28.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_refresh_compose),
                        contentDescription = "Обновить",
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Иконка погоды ──
            val iconRes = weatherIconRes(iconCode)
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = description,
                modifier = Modifier.size(160.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Температура ──
            Text(
                text = "${String.format("%.0f", temp)}°",
                color = Color.White,
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 80.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ── Описание ──
            Text(
                text = description.replaceFirstChar { it.uppercase() },
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )

            // ── Мин / Макс ──
            Text(
                text = "Макс.: ${String.format("%.0f", tempMax)}°  Мин.: ${
                    String.format(
                        "%.0f",
                        tempMin
                    )
                }°",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Нижняя плашка ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(horizontal = 8.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomStat(iconRes = R.drawable.tochka, value = "$precipitation%")
                    StatDivider()
                    BottomStat(iconRes = R.drawable.rain_drop, value = "$humidity%")
                    StatDivider()
                    BottomStat(
                        iconRes = R.drawable.speed_wind,
                        value = "${String.format("%.0f", windSpeed * 3.6)} km/h"
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomStat(iconRes: Int, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Text(text = value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(Color.White.copy(alpha = 0.25f))
    )
}

@Composable
fun WeatherMetric(label: String, value: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = androidx.compose.material3.MaterialTheme.shapes.medium,
        color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )
        }
    }
}