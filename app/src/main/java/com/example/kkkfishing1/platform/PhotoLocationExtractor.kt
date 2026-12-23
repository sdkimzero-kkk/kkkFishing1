package com.example.kkkfishing1.platform

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.domain.SeaRegionClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ExtractedPhotoLocation(
    val seaRegion: SeaRegion,
    val coarseLocationName: String
)

interface PhotoLocationExtractor {
    suspend fun extractCoarseLocation(uri: Uri): ExtractedPhotoLocation?
}

class ExifPhotoLocationExtractor(
    context: Context
) : PhotoLocationExtractor {

    private val appContext = context.applicationContext

    override suspend fun extractCoarseLocation(uri: Uri): ExtractedPhotoLocation? =
        withContext(Dispatchers.IO) {
            val latLong = runCatching {
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    ExifInterface(stream).latLong
                }
            }.getOrNull() ?: return@withContext null

            val latitude = latLong[0]
            val longitude = latLong[1]
            if (latitude == 0.0 && longitude == 0.0) return@withContext null

            val address = reverseGeocode(latitude, longitude)
            val seaRegion = SeaRegionClassifier.classify(
                latitude = latitude,
                longitude = longitude,
                adminArea = address?.adminArea,
                locality = address?.locality ?: address?.subAdminArea
            )
            val coarseName = address?.let {
                SeaRegionClassifier.formatCoarseLocation(
                    adminArea = it.adminArea,
                    locality = it.locality ?: it.subAdminArea,
                    subLocality = it.subLocality,
                    thoroughfare = it.thoroughfare
                )
            }.orEmpty()

            if (coarseName.length < 2) {
                return@withContext null
            }

            ExtractedPhotoLocation(
                seaRegion = seaRegion,
                coarseLocationName = coarseName
            )
        }

    private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale.KOREA)
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        if (cont.isActive) {
                            cont.resume(addresses.firstOrNull())
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }
        }.getOrNull()
    }
}
