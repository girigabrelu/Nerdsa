package com.nerpy.dsa

import com.nerpy.dsa.avatar.NerdsaAvatars
import com.nerpy.dsa.data.DailyCountRow
import com.nerpy.dsa.data.PatternIndexItem
import com.nerpy.dsa.data.ProblemProgressEntity
import com.nerpy.dsa.data.ProfileStatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProfileStatsTest {

    private val samplePatterns = listOf(
        PatternIndexItem("two_pointers", 1, "Two Pointers", "Arrays & Strings", "01.json", 5),
        PatternIndexItem("sliding_window", 2, "Sliding Window", "Arrays & Strings", "02.json", 5),
        PatternIndexItem("bfs", 3, "BFS", "Trees & Graphs", "03.json", 5)
    )

    @Test
    fun emptyProgressShowsNoFakeStatsOrAchievements() {
        val stats = ProfileStatsCalculator.compute(
            patternIndex = samplePatterns,
            progressRows = emptyList(),
            dailyRows = emptyList(),
            today = LocalDate.of(2027, 1, 2)
        )
        assertFalse(stats.hasAnyProgress)
        assertEquals(0, stats.solvedCount)
        assertEquals(15, stats.totalProblems)
        assertEquals(0, stats.completedPatterns)
        assertEquals(3, stats.totalPatterns)
        assertEquals(0, stats.currentStreak)
        assertEquals(0, stats.longestStreak)
        assertEquals(0, stats.practiceDays)
        assertEquals(0, stats.progressPercent)
        assertTrue(stats.achievements.isEmpty())
    }

    @Test
    fun computesRealProgressTopicsStreaksAndAchievements() {
        val progress = listOf(
            ProblemProgressEntity("tp1", "two_pointers", solved = true, firstSolvedAtMs = 1L, attempts = 1, lastAttemptAtMs = 1L),
            ProblemProgressEntity("tp2", "two_pointers", solved = true, firstSolvedAtMs = 2L, attempts = 1, lastAttemptAtMs = 2L),
            ProblemProgressEntity("tp3", "two_pointers", solved = true, firstSolvedAtMs = 3L, attempts = 1, lastAttemptAtMs = 3L),
            ProblemProgressEntity("tp4", "two_pointers", solved = true, firstSolvedAtMs = 4L, attempts = 1, lastAttemptAtMs = 4L),
            ProblemProgressEntity("tp5", "two_pointers", solved = true, firstSolvedAtMs = 5L, attempts = 1, lastAttemptAtMs = 5L),
            ProblemProgressEntity("bfs1", "bfs", solved = false, firstSolvedAtMs = null, attempts = 2, lastAttemptAtMs = 6L)
        )
        val daily = listOf(
            DailyCountRow("2026-12-28", 1),
            DailyCountRow("2026-12-29", 1),
            DailyCountRow("2026-12-30", 1),
            DailyCountRow("2027-01-01", 1),
            DailyCountRow("2027-01-02", 1)
        )

        val stats = ProfileStatsCalculator.compute(
            patternIndex = samplePatterns,
            progressRows = progress,
            dailyRows = daily,
            today = LocalDate.of(2027, 1, 2)
        )

        assertTrue(stats.hasAnyProgress)
        assertEquals(5, stats.solvedCount)
        assertEquals(15, stats.totalProblems)
        assertEquals(33, stats.progressPercent)
        assertEquals(1, stats.completedPatterns)
        assertEquals(2, stats.currentStreak) // Jan 1 & Jan 2
        assertEquals(3, stats.longestStreak) // Dec 28-30
        assertEquals(5, stats.practiceDays)

        val arrays = stats.topicProgress.first { it.category == "Arrays & Strings" }
        assertEquals(5, arrays.solved)
        assertEquals(10, arrays.total)

        val ids = stats.achievements.map { it.id }.toSet()
        assertTrue("first_solve" in ids)
        assertTrue("streak_3" in ids)
        assertTrue("pattern_1" in ids)
        assertFalse("streak_7" in ids)
    }

    @Test
    fun sanitizeBioTrimsAndCapsLength() {
        assertEquals("Hello world", ProfileStatsCalculator.sanitizeBio("  Hello\nworld  "))
        val tooLong = "a".repeat(200)
        assertEquals(ProfileStatsCalculator.MAX_BIO_LENGTH, ProfileStatsCalculator.sanitizeBio(tooLong).length)
    }

    @Test
    fun formatJoinedDateFormatsValidIsoAndHandlesBlank() {
        assertEquals("Not set", ProfileStatsCalculator.formatJoinedDate(""))
        assertEquals("Joined Jan 2, 2027", ProfileStatsCalculator.formatJoinedDate("2027-01-02"))
    }

    @Test
    fun builtinAvatarsPreserveAll20UniqueIds() {
        assertEquals(20, NerdsaAvatars.all.size)
        assertEquals(20, NerdsaAvatars.all.map { it.id }.distinct().size)
        assertTrue(NerdsaAvatars.all.any { it.id == "cat" })
        assertTrue(NerdsaAvatars.all.any { it.id == "chick" })
    }
}
