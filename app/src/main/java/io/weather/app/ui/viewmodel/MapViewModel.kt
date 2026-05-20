package io.weather.app.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng

enum class LocationStatus {
    LOADING,            // ещё не знаем
    SUCCESS,            // координаты получены
    PERMISSION_DENIED,  // пользователь отказал в разрешении
    GPS_DISABLED        // GPS выключен в настройках устройства
}

class MapViewModel : ViewModel() {

    private val _userLocation = mutableStateOf<LatLng?>(null)
    val userLocation: State<LatLng?> = _userLocation

    private val _locationStatus = mutableStateOf(LocationStatus.LOADING)
    val locationStatus: State<LocationStatus> = _locationStatus

    @SuppressLint("MissingPermission")
    fun fetchUserLocation(context: Context, fusedLocationClient: FusedLocationProviderClient) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

        if (!isGpsEnabled) {
            _locationStatus.value = LocationStatus.GPS_DISABLED
            return  // ← выходим только если GPS выключен
        } else {
            _locationStatus.value = LocationStatus.LOADING
        }

        try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location ->
                if (location != null) {
                    _userLocation.value = LatLng(location.latitude, location.longitude)
                    _locationStatus.value = LocationStatus.SUCCESS
                } else {
                    _locationStatus.value = LocationStatus.GPS_DISABLED
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _locationStatus.value = LocationStatus.GPS_DISABLED
        }
    }

    // Вызывается когда пользователь нажал "Отказать" на запросе разрешения
    fun onPermissionDenied() {
        _locationStatus.value = LocationStatus.PERMISSION_DENIED
    }
}