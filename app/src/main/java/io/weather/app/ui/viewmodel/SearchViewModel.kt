package io.weather.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.PlacesClient
import io.weather.app.ui.components.PlacePrediction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class SearchUiState(
    val isLoading: Boolean = false,
    val selectedPlaceName: String? = null,
    val selectedLatLng: LatLng? = null,
    val error: String? = null
)

class SearchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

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
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}