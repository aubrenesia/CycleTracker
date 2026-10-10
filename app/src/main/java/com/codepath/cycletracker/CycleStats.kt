package com.codepath.cycletracker

import kotlin.math.roundToInt


data class CycleSummary(
    val lastPeriodStartMillis: Long?,
    val cycleDay: Int?,
    val averageCycleLength: Int?,
    val cycleCount: Int
)

object CycleStats {
    private const val DAY_MS = 24L * 60 * 60 * 1000


    fun daysBetween(fromMillis: Long, toMillis: Long): Int =
        ((toMillis - fromMillis) / DAY_MS.toDouble()).roundToInt()

    fun summarize(entries: List<CycleEntry>, todayMillis: Long): CycleSummary {
        val starts = entries
            .filter { it.isPeriodStart }
            .map { it.dateMillis }
            .distinct()
            .sorted()

        if (starts.isEmpty()) return CycleSummary(null, null, null, 0)

        val last = starts.last()
        val lengths = starts.zipWithNext { a, b -> daysBetween(a, b) }

        return CycleSummary(
            lastPeriodStartMillis = last,
            cycleDay = (daysBetween(last, todayMillis) + 1).coerceAtLeast(1),
            averageCycleLength = if (lengths.isEmpty()) null else lengths.average().roundToInt(),
            cycleCount = lengths.size
        )
    }
}
