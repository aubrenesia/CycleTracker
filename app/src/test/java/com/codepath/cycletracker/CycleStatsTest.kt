package com.codepath.cycletracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CycleStatsTest {

    private val day = 24L * 60 * 60 * 1000
    private val base = 1_700_000_000_000L

    private fun entry(dayOffset: Int, periodStart: Boolean) =
        CycleEntry(dateMillis = base + dayOffset * day, isPeriodStart = periodStart)

    @Test
    fun noPeriodStart_givesEmptySummary() {
        val summary = CycleStats.summarize(listOf(entry(0, false)), base + 5 * day)
        assertNull(summary.lastPeriodStartMillis)
        assertNull(summary.cycleDay)
        assertNull(summary.averageCycleLength)
    }

    @Test
    fun singlePeriodStart_hasCycleDayButNoAverage() {
        val summary = CycleStats.summarize(listOf(entry(0, true)), base + 5 * day)
        assertEquals(base, summary.lastPeriodStartMillis)
        assertEquals(6, summary.cycleDay)
        assertNull(summary.averageCycleLength)
    }

    @Test
    fun multiplePeriodStarts_averageCycleLength() {
        val entries = listOf(entry(0, true), entry(28, true), entry(58, true), entry(60, false))
        val summary = CycleStats.summarize(entries, base + 60 * day)
        assertEquals(base + 58 * day, summary.lastPeriodStartMillis)
        assertEquals(3, summary.cycleDay)
        assertEquals(29, summary.averageCycleLength)   // (28 + 30) / 2
        assertEquals(2, summary.cycleCount)
    }
}
