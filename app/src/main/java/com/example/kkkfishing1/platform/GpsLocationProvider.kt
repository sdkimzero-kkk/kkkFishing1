package com.example.kkkfishing1.platform

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

data class GpsCoordinates(
    val latitude: Double,
    val longitude: Double
)

interface GpsLocationProvider {
    suspend fun getCurrentCoordinates(): GpsCoordinates?
}

class FusedGpsLocationProvider(
    context: Context
) : GpsLocationProvider {

    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentCoordinates(): GpsCoordinates? {
        val cancellationSource = CancellationTokenSource()
        return try {
            val current = client
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationSource.token)
                .await()
            val location = current ?: client.lastLocation.await()
            location?.let { GpsCoordinates(latitude = it.latitude, longitude = it.longitude) }
        } catch (_: Exception) {
            try {
                client.lastLocation.await()?.let {
                    GpsCoordinates(latitude = it.latitude, longitude = it.longitude)
                }
            } catch (_: Exception) {
                null
            }
        } finally {
            cancellationSource.cancel()
        }
    }
}
