package com.example.kkkfishing1.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoDistanceTest {

    @Test
    fun zeroDistanceForSamePoint() {
        val dist = GeoDistance.distanceKm(37.5, 127.0, 37.5, 127.0)
        assertEquals(0.0, dist, 0.0001)
    }

    @Test
    fun formatsMetersAndKilometers() {
        assertEquals("450m", GeoDistance.formatCompact(0.45))
        assertEquals("12.3km", GeoDistance.formatCompact(12.34))
    }

    @Test
    fun computesRoughSeoulToBusanDistance() {
        val dist = GeoDistance.distanceKm(37.5665, 126.9780, 35.1796, 129.0756)
        assertTrue(dist in 310.0..340.0)
    }
}
