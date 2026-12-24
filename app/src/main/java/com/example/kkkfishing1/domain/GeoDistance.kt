package com.example.kkkfishing1.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object GeoDistance {
    private const val EARTH_RADIUS_KM = 6371.0

    fun distanceKm(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dPhi = Math.toRadians(lat2 - lat1)
        val dLambda = Math.toRadians(lng2 - lng1)
        val a = sin(dPhi / 2.0).pow(2.0) +
            cos(phi1) * cos(phi2) * sin(dLambda / 2.0).pow(2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return EARTH_RADIUS_KM * c
    }

    fun formatCompact(km: Double): String {
        return if (km < 1.0) {
            val meters = (km * 1000.0).roundToInt().coerceAtLeast(0)
            "${meters}m"
        } else {
            String.format(java.util.Locale.US, "%.1fkm", km)
        }
    }
}
