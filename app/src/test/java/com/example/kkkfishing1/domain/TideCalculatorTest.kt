package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.local.MarineCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TideCalculatorTest {

    @Test
    fun producesFourDailyTideEventsAndValidMulNumber() {
        val station = MarineCatalog.tideStations.first()
        val summary = TideCalculator.calculate(station, LocalDate.of(2026, 12, 24))
        assertEquals(4, summary.events.size)
        assertTrue(summary.mulNumber in 1..15)
        assertTrue(summary.events.count { it.isHighTide } == 2)
        assertTrue(summary.events.count { !it.isHighTide } == 2)
    }

    @Test
    fun advancesTideTimesAcrossConsecutiveDays() {
        val station = MarineCatalog.tideStations.first()
        val day1 = TideCalculator.calculate(station, LocalDate.of(2026, 12, 24))
        val day2 = TideCalculator.calculate(station, LocalDate.of(2026, 12, 25))
        assertTrue(day1.events.first().timeText != day2.events.first().timeText)
    }
}
