package com.nerpy.dsa

import androidx.compose.ui.graphics.Color
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.ui.components.formatActivityTooltip
import com.nerpy.dsa.ui.components.heatmapColorForCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ActivityAndStreakTest {

    @Test
    fun streakAcrossMidnightRollover() {
        // Before midnight on Jan 1: solved Dec 31 and Jan 1 -> streak 2, practicedToday = true
        val jan1 = LocalDate.of(2027, 1, 1)
        val days = listOf("2027-01-01", "2026-12-31")
        assertEquals(2, PreferencesStore.computeStreak(days, jan1))
        assertEquals(2, PreferencesStore.computeBestStreak(days, jan1))
        assertTrue(PreferencesStore.hasPracticedToday(days, jan1))

        // After midnight rolls over to Jan 2: streak is still 2 (grace period), practicedToday = false
        val jan2 = LocalDate.of(2027, 1, 2)
        assertEquals(2, PreferencesStore.computeStreak(days, jan2))
        assertEquals(2, PreferencesStore.computeBestStreak(days, jan2))
        assertFalse(PreferencesStore.hasPracticedToday(days, jan2))
    }

    @Test
    fun missedDayResetsCurrentStreakButPreservesBest() {
        val today = LocalDate.of(2027, 1, 10)
        // 4-day streak earlier in Jan, missed Jan 8 and Jan 9, solved Jan 10
        val days = listOf("2027-01-10", "2027-01-07", "2027-01-06", "2027-01-05", "2027-01-04")
        assertEquals(1, PreferencesStore.computeStreak(days, today))
        assertEquals(4, PreferencesStore.computeBestStreak(days, today))
    }

    @Test
    fun streakAcrossMonthAndYearBoundaries() {
        val feb2 = LocalDate.of(2027, 2, 2)
        val days = listOf("2027-02-02", "2027-02-01", "2027-01-31", "2027-01-30")
        assertEquals(4, PreferencesStore.computeStreak(days, feb2))
        assertEquals(4, PreferencesStore.computeBestStreak(days, feb2))

        val jan2 = LocalDate.of(2027, 1, 2)
        val yearRollover = listOf("2027-01-02", "2027-01-01", "2026-12-31", "2026-12-30")
        assertEquals(4, PreferencesStore.computeStreak(yearRollover, jan2))
        assertEquals(4, PreferencesStore.computeBestStreak(yearRollover, jan2))
    }

    @Test
    fun heatmapColorBucketsMatchExactSpec() {
        assertEquals(Color(0xFFEDF1F5), heatmapColorForCount(0))
        assertEquals(Color(0xFFC5DCF2), heatmapColorForCount(1))
        assertEquals(Color(0xFF8FBBE6), heatmapColorForCount(2))
        assertEquals(Color(0xFF4F7CAC), heatmapColorForCount(3))
        assertEquals(Color(0xFF4F7CAC), heatmapColorForCount(4))
        assertEquals(Color(0xFF2C4F78), heatmapColorForCount(5))
        assertEquals(Color(0xFF2C4F78), heatmapColorForCount(12))
    }

    @Test
    fun tooltipFormattingSingularAndPlural() {
        val date = LocalDate.of(2027, 1, 2)
        assertTrue(formatActivityTooltip(0, date).startsWith("0 problems solved · "))
        assertTrue(formatActivityTooltip(1, date).startsWith("1 problem solved · "))
        assertTrue(formatActivityTooltip(2, date).startsWith("2 problems solved · "))
    }
}
