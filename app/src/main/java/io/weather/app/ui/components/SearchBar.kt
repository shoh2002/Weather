package io.weather.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import io.weather.app.R
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.tasks.await

/* ---------- Кнопка-иконка (без изменений по сути) ---------- */

@Composable
fun SearchIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(40.dp)
            .background(
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_search),
            contentDescription = "Поиск",
            tint = Color.White
        )
    }
}

/* ---------- Модель для подсказки ---------- */

data class PlacePrediction(
    val placeId: String,
    val primaryText: String,
    val secondaryText: String
)

/* ---------- SearchBar на чистом Compose ---------- */

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    onPlaceSelected: (PlacePrediction) -> Unit,
    placesClient: PlacesClient
) {
    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    // PlacesClient и session token живут на всё время существования composable
    val sessionToken = remember { AutocompleteSessionToken.newInstance() }

    var query by rememberSaveable { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var predictions by remember { mutableStateOf<List<PlacePrediction>>(emptyList()) }

    // Поток запросов с debounce — не дёргаем API на каждый символ
    val queryFlow = remember { MutableStateFlow("") }
    LaunchedEffect(Unit) {
        queryFlow
            .debounce(300)
            .distinctUntilChanged()
            .filter { it.length >= 2 }
            .collectLatest { q ->
                runCatching {
                    val request = FindAutocompletePredictionsRequest.builder()
                        .setSessionToken(sessionToken)
                        .setQuery(q)
                        .build()
                    placesClient.findAutocompletePredictions(request).await()
                }.onSuccess { response ->
                    predictions = response.autocompletePredictions.map {
                        PlacePrediction(
                            placeId = it.placeId,
                            primaryText = it.getPrimaryText(null).toString(),
                            secondaryText = it.getSecondaryText(null).toString()
                        )
                    }
                    expanded = predictions.isNotEmpty()
                }.onFailure {
                    predictions = emptyList()
                    expanded = false
                }
            }
    }
    /*
        expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ExposedDropdownMenuBoxScope.() -> Unit,
     */
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it && predictions.isNotEmpty() },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                queryFlow.value = it
                if (it.isBlank()) {
                    predictions = emptyList()
                    expanded = false
                }
            },
            placeholder = { Text("Search for a place") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedBorderColor = Color.White.copy(alpha = 0.5f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedPlaceholderColor = textColor.copy(alpha = 0.6f),
                unfocusedPlaceholderColor = textColor.copy(alpha = 0.6f),
                cursorColor = textColor
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            predictions.forEach { prediction ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                prediction.primaryText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (prediction.secondaryText.isNotBlank()) {
                                Text(
                                    prediction.secondaryText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    onClick = {
                        query = prediction.primaryText
                        expanded = false
                        predictions = emptyList()
                        onPlaceSelected(prediction)
                    }
                )
            }
        }
    }
}