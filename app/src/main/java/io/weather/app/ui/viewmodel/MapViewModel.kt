package io.weather.app.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.model.LatLng

class MapViewModel : ViewModel() {

    private val _userLocation = mutableStateOf<LatLng?>(null)
    val userLocation: State<LatLng?> = _userLocation

    //    fun fetchUserLocation(context: Context, client: FusedLocationProviderClient) {
//        if (ContextCompat.checkSelfPermission(
//                context,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//        ) {
//            client.lastLocation.addOnSuccessListener { location ->
//                location?.let {
//                    _userLocation.value = LatLng(it.latitude, it.longitude)
//                }
//            }
//        }
//    }
    @SuppressLint("MissingPermission")
    fun fetchUserLocation(context: Context, fusedLocationClient: FusedLocationProviderClient) {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    _userLocation.value = userLatLng
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}
