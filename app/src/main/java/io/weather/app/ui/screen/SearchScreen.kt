package io.weather.app.ui.screen


import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import io.weather.app.WeatherApplication
import io.weather.app.data.local.entity.SearchHistoryEntity
import io.weather.app.data.repository.WeatherRepositoryImpl
import io.weather.app.ui.components.SearchBar
import io.weather.app.ui.viewmodel.SearchViewModel
import io.weather.app.ui.viewmodel.SearchViewModelFactory
import io.weather.app.ui.viewmodel.WeatherViewModel
import io.weather.app.ui.viewmodel.WeatherViewModelFactory

private val suggestedCities = listOf(
    "Душанбе", "Худжанд", "Истаравшан"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBackClick: () -> Unit = {}) {

    val context = LocalContext.current
    val activity = LocalActivity.current as ViewModelStoreOwner
    val application = (activity as androidx.activity.ComponentActivity).application
            as WeatherApplication

    // ── ViewModels с фабриками ──────────────────────────────────────────────
    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(
            application.appModule.weatherRepository as WeatherRepositoryImpl
        )
    )
    val weatherViewModel: WeatherViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = WeatherViewModelFactory(application.appModule.weatherRepository)
    )
    val uiState by searchViewModel.uiState.collectAsState()
    val searchHistory by searchViewModel.searchHistory.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val placesClient: PlacesClient = remember { Places.createClient(context) }



    LaunchedEffect(uiState.error) {
        uiState.error?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            searchViewModel.clearError()
        }
    }

    LaunchedEffect(uiState.selectedLatLng) {
        uiState.selectedLatLng?.let { latLng ->
            weatherViewModel.searchWeatherByLocation(latLng.latitude, latLng.longitude)
            searchViewModel.resetSelection()
            onBackClick()
        }
    }

    BackHandler {
        onBackClick()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF08244F), Color(0xFF134CB5), Color(0xFF0B42AB))
                    )
                )
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                // ── Верхняя строка ──────────────────────────────────────────
                item {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    color = Color.White.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Назад",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        SearchBar(
                            modifier = Modifier.weight(1f),
                            placesClient = placesClient,
                            onPlaceSelected = { prediction ->
                                searchViewModel.onPlaceSelected(prediction, placesClient)
                            }
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // ── Загрузка ────────────────────────────────────────────────
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator(color = Color.White) }
                    }
                }

                // ── RECENT ──────────────────────────────────────────────────
                if (searchHistory.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "История приска",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            TextButton(onClick = { searchViewModel.clearHistory() }) {
                                Text(
                                    text = "Очистить",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    items(searchHistory, key = { it.cityName }) { city ->
                        HistoryCityRow(
                            city = city,
                            onClick = { searchViewModel.onHistoryCitySelected(city) },
                            onDelete = { searchViewModel.deleteFromHistory(city.cityName) }
                        )
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.08f),
                            thickness = 0.5.dp
                        )
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }

                // ── SUGGESTED FOR YOU ────────────────────────────────────────
                item {
                    Text(
                        text = "Для вас",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(8.dp))
                }

                items(suggestedCities) { cityName ->
                    SuggestedCityRow(
                        cityName = cityName,
                        onClick = {
                            weatherViewModel.searchWeather(cityName)
                            onBackClick()
                        }
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 0.5.dp
                    )
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun HistoryCityRow(
    city: SearchHistoryEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🕐", fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = city.cityName,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = city.description.replaceFirstChar { it.uppercase() },
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${String.format("%.0f", city.temp)}°",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${String.format("%.0f", city.tempMax)}° / ${
                    String.format(
                        "%.0f",
                        city.tempMin
                    )
                }°",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Удалить",
                tint = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SuggestedCityRow(
    cityName: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🌤", fontSize = 20.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cityName,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Таджикистан",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
        }
        Text(
            text = ">",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 18.sp
        )
    }
}

