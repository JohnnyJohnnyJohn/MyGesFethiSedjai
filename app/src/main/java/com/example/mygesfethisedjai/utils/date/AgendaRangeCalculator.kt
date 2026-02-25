package com.example.mygesfethisedjai.utils.date

import java.time.YearMonth
import java.time.ZoneId

data class AgendaRange(
    val startMs: Long,
    val endMs: Long
)

object AgendaRangeCalculator {

    fun calculateRange(): AgendaRange {
        val nowYearMonth = YearMonth.now()
        val startLocalDateTime = nowYearMonth
            .atDay(1)
            .atStartOfDay()

        val endLocalDateTime = nowYearMonth
            .plusMonths(2)
            .atDay(1)
            .atStartOfDay()

        val zoneId = ZoneId.systemDefault()

        val startMs = startLocalDateTime
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()

        val endMs = endLocalDateTime
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()

        return AgendaRange(
            startMs = startMs,
            endMs = endMs
        )
    }
}

