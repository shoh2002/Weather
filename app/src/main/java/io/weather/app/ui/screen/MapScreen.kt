package io.weather.app.ui.screen

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import io.weather.app.R
import io.weather.app.ui.viewmodel.LocationStatus
import io.weather.app.ui.viewmodel.MapViewModel
import timber.log.Timber

@Composable
fun MapScreen(
    onBack: (lat: Double?, lon: Double?) -> Unit
) {
    val mapViewModel: MapViewModel = viewModel()
    val context = LocalContext.current
    val userLocation by mapViewModel.userLocation
    val locationStatus by mapViewModel.locationStatus
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Получаем высоту navigation bar один раз — используем в кнопке и contentPadding карты
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    val navBarBottom = navBarPadding.calculateBottomPadding()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            mapViewModel.fetchUserLocation(context, fusedLocationClient)
        } else {
            Timber.e("Location permission was denied by the user.")
            mapViewModel.onPermissionDenied()
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            when (PackageManager.PERMISSION_GRANTED) {
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                ) -> {
                    mapViewModel.fetchUserLocation(context, fusedLocationClient)
                }

                else -> {
                    permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        when (locationStatus) {

            LocationStatus.LOADING -> {
                // safeDrawingPadding — отступы со всех сторон (status bar + nav bar + cutout)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Определяем местоположение...",
                        fontSize = 16.sp
                    )
                }
            }

            LocationStatus.PERMISSION_DENIED -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A1A2E))
                        // safeDrawingPadding — контент не уходит под системные панели и вырезы
                        .safeDrawingPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_location),
                            contentDescription = null,
                            tint = Color(0xFF2E5BFF),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Нет доступа к геолокации",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Разрешите доступ к местоположению в настройках приложения",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E5BFF)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(width = 220.dp, height = 52.dp)
                        ) {
                            Text(
                                text = "Открыть настройки",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            LocationStatus.GPS_DISABLED -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A1A2E))
                        // safeDrawingPadding — контент не уходит под системные панели и вырезы
                        .safeDrawingPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_location),
                            contentDescription = null,
                            tint = Color(0xFFFF5C5C),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "GPS выключен",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Включите геолокацию на устройстве, чтобы использовать карту",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5C5C)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(width = 220.dp, height = 52.dp)
                        ) {
                            Text(
                                text = "Включить GPS",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            LocationStatus.SUCCESS -> {
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(userLocation!!, 16f)
                }

                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        // Отодвигаем логотип и кнопки Google Maps от системных панелей,
                        // чтобы они не перекрывались navigation bar и status bar
                        contentPadding = PaddingValues(
                            top = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateTopPadding(),
                            bottom = navBarBottom
                        )
                    )

                    // Центральный маркер-прицел
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(40.dp)
                    )

                    Button(
                        onClick = {
                            val target: LatLng = cameraPositionState.position.target
                            onBack(target.latitude, target.longitude)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            // navigationBarsPadding() сдвигает кнопку выше системной nav bar,
                            // затем добавляем 16.dp визуального зазора
                            .navigationBarsPadding()
                            .padding(bottom = 16.dp)
                            .size(width = 200.dp, height = 52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E5BFF)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Выбрать",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Кнопка "Назад" — поверх всех состояний, statusBarsPadding уже достаточно,
        // так как кнопка расположена в верхнем углу
        IconButton(
            onClick = { onBack(null, null) },
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .size(44.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Назад",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}