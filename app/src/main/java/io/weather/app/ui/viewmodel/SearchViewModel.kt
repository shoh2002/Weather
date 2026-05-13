package io.weather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.PlacesClient
import io.weather.app.data.local.entity.SearchHistoryEntity
import io.weather.app.data.repository.WeatherRepositoryImpl
import io.weather.app.ui.components.PlacePrediction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class SearchUiState(
    val isLoading: Boolean = false,
    val selectedPlaceName: String? = null,
    val selectedLatLng: LatLng? = null,
    val error: String? = null
)

/**
 * Обновлённый SearchViewModel.
 * Теперь умеет:
 * - Показывать историю поиска из Room
 * - Удалять города из истории
 * - Очищать всю историю
 */
class SearchViewModel(
    private val repository: WeatherRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    /**
     * История поиска — Flow из Room.
     * Автоматически обновляет UI когда список меняется.
     * stateIn конвертирует Flow в StateFlow для Compose.
     */
    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository
        .getSearchHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ── Выбор города из Google Places ──────────────────────────────────────

    fun onPlaceSelected(prediction: PlacePrediction, placesClient: PlacesClient) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val placeFields = listOf(Place.Field.DISPLAY_NAME, Place.Field.LOCATION)
                val request = FetchPlaceRequest.newInstance(prediction.placeId, placeFields)
                val place = placesClient.fetchPlace(request).await().place
                Pair(
                    place.displayName,
                    place.location?.let { LatLng(it.latitude, it.longitude) }
                )
            }.onSuccess { (name, latLng) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedPlaceName = name,
                        selectedLatLng = latLng
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Ошибка загрузки")
                }
            }
        }
    }

    // ── Выбор города из истории ─────────────────────────────────────────────

    fun onHistoryCitySelected(city: SearchHistoryEntity) {
        _uiState.update {
            it.copy(
                selectedLatLng = LatLng(city.lat, city.lon),
                selectedPlaceName = city.cityName
            )
        }
    }

    // ── Управление историей ─────────────────────────────────────────────────

    fun deleteFromHistory(cityName: String) {
        viewModelScope.launch {
            repository.deleteFromHistory(cityName)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetSelection() {
        _uiState.update { it.copy(selectedLatLng = null, selectedPlaceName = null) }
    }
}

// ── Фабрика для SearchViewModel ─────────────────────────────────────────────

class SearchViewModelFactory(
    private val repository: WeatherRepositoryImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            return SearchViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}