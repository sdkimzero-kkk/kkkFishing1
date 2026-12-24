package com.example.kkkfishing1.domain

import com.example.kkkfishing1.data.local.MarineStation
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class TideEvent(
    val isHighTide: Boolean,
    val timeText: String,
    val heightCm: Int
)

data class DailyTideSummary(
    val date: LocalDate,
    val mulNumber: Int,
    val mulLabel: String,
    val events: List<TideEvent>
)

object TideCalculator {
    // Reference new moon epoch (UTC date approximation)
    private val REF_NEW_MOON = LocalDate.of(2025, 1, 29)
    private const val SYNODIC_MONTH_DAYS = 29.530588

    fun calculate(station: MarineStation, date: LocalDate): DailyTideSummary {
        val daysSince = ChronoUnit.DAYS.between(REF_NEW_MOON, date).toDouble()
        val lunarAge = ((daysSince % SYNODIC_MONTH_DAYS) + SYNODIC_MONTH_DAYS) % SYNODIC_MONTH_DAYS
        val lunarDay = lunarAge.toInt() + 1 // 1..30

        // Traditional Korean 7-물때 cycle approximation
        val halfCycle = ((lunarDay - 1) % 15) + 1
        val mulNumber = ((halfCycle + 6) % 15) + 1
        val mulLabel = when (mulNumber) {
            7, 8 -> "${mulNumber}물 (사리)"
            14, 15 -> if (mulNumber == 15) "조금" else "무시"
            else -> "${mulNumber}물"
        }

        // Semi-diurnal tide shift (~50 min/day)
        val baseFirstHighMinutes = (lunarDay * 50 + station.highTideOffsetMinutes + 1440) % 720
        val events = listOf(
            createEvent(true, baseFirstHighMinutes, station.avgTidalRangeCm),
            createEvent(false, baseFirstHighMinutes + 372, station.avgTidalRangeCm),
            createEvent(true, baseFirstHighMinutes + 745, station.avgTidalRangeCm),
            createEvent(false, baseFirstHighMinutes + 1117, station.avgTidalRangeCm)
        ).sortedBy { it.timeText }

        return DailyTideSummary(
            date = date,
            mulNumber = mulNumber,
            mulLabel = mulLabel,
            events = events
        )
    }

    private fun createEvent(isHigh: Boolean, rawMinutes: Int, rangeCm: Int): TideEvent {
        val wrapped = ((rawMinutes % 1440) + 1440) % 1440
        val h = wrapped / 60
        val m = wrapped % 60
        val height = if (isHigh) {
            (rangeCm * 0.92).roundToInt().coerceAtLeast(20)
        } else {
            (rangeCm * 0.14).roundToInt().coerceAtLeast(5)
        }
        return TideEvent(
            isHighTide = isHigh,
            timeText = String.format(java.util.Locale.US, "%02d:%02d", h, m),
            heightCm = height
        )
    }
}
