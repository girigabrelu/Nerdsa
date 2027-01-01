package com.nerpy.dsa

import com.nerpy.dsa.data.PreferencesStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NerpyUnitTest {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun streakEmptyIsZero() {
        assertEquals(0, PreferencesStore.computeStreak(emptyList()))
    }

    @Test
    fun streakConsecutiveIncludingToday() {
        val today = LocalDate.now()
        val days = listOf(
            today.format(fmt),
            today.minusDays(1).format(fmt),
            today.minusDays(2).format(fmt)
        )
        assertEquals(3, PreferencesStore.computeStreak(days))
    }

    @Test
    fun streakActiveFromYesterday() {
        val yesterday = LocalDate.now().minusDays(1)
        val days = listOf(
            yesterday.format(fmt),
            yesterday.minusDays(1).format(fmt)
        )
        assertEquals(2, PreferencesStore.computeStreak(days))
    }

    @Test
    fun streakBrokenOlderThanYesterday() {
        val old = LocalDate.now().minusDays(2)
        val days = listOf(old.format(fmt), old.minusDays(1).format(fmt))
        assertEquals(0, PreferencesStore.computeStreak(days))
    }

    @Test
    fun streakStopsAtGapAndDeduplicates() {
        val today = LocalDate.now()
        val days = listOf(
            today.format(fmt),
            today.format(fmt),
            today.minusDays(1).format(fmt),
            today.minusDays(3).format(fmt)
        )
        assertEquals(2, PreferencesStore.computeStreak(days))
    }

    @Test
    fun todayIsoMatchesLocalDateFormat() {
        val iso = PreferencesStore.todayIso()
        assertTrue(iso.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }
}
