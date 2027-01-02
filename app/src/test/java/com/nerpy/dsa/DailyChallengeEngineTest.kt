package com.nerpy.dsa

import com.nerpy.dsa.data.DailyChallengeAttemptEntity
import com.nerpy.dsa.data.DailyChallengeEngine
import com.nerpy.dsa.data.InterviewMcq
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class DailyChallengeEngineTest {

    private val bank = listOf(
        InterviewMcq("mcq_0001", 1, "Two Pointers", "Q1?", mapOf("A" to "a", "B" to "b", "C" to "c", "D" to "d"), "B", null),
        InterviewMcq("mcq_0002", 2, "Sliding Window", "Q2?", mapOf("A" to "a", "B" to "b", "C" to "c", "D" to "d"), "C", null),
        InterviewMcq("mcq_0003", 3, "Prefix Sum", "Q3?", mapOf("A" to "a", "B" to "b", "C" to "c", "D" to "d"), "A", "From source")
    )

    @Test
    fun keepsExistingTodayAssignmentPinnedAcrossRestarts() {
        val picked = DailyChallengeEngine.resolveQuestionIdForDate(
            allQuestions = bank,
            answeredIds = setOf("mcq_0001"), // even if answered today, today stays pinned
            existingAssignmentQuestionId = "mcq_0001",
            dateIso = "2027-01-02"
        )
        assertEquals("mcq_0001", picked)
    }

    @Test
    fun neverRepeatsPreviouslyAnsweredQuestions() {
        val picked = DailyChallengeEngine.resolveQuestionIdForDate(
            allQuestions = bank,
            answeredIds = setOf("mcq_0001", "mcq_0003"),
            existingAssignmentQuestionId = null,
            dateIso = "2027-01-03"
        )
        assertEquals("mcq_0002", picked)
    }

    @Test
    fun returnsNullWhenAllQuestionsCompleted() {
        val picked = DailyChallengeEngine.resolveQuestionIdForDate(
            allQuestions = bank,
            answeredIds = setOf("mcq_0001", "mcq_0002", "mcq_0003"),
            existingAssignmentQuestionId = null,
            dateIso = "2027-01-04"
        )
        assertNull(picked)
    }

    @Test
    fun computesRealStatsAccuracyAndChallengeStreak() {
        val attempts = listOf(
            DailyChallengeAttemptEntity("mcq_0001", 1, "Two Pointers", "2027-01-01", "B", "B", true, 1L),
            DailyChallengeAttemptEntity("mcq_0002", 2, "Sliding Window", "2027-01-02", "A", "C", false, 2L)
        )
        val stats = DailyChallengeEngine.computeStats(attempts, totalBankSize = 1000, today = LocalDate.of(2027, 1, 2))
        assertEquals(2, stats.totalAttempted)
        assertEquals(1, stats.correctCount)
        assertEquals(1, stats.incorrectCount)
        assertEquals(50, stats.accuracyPercent)
        assertEquals(2, stats.currentStreak)
        assertEquals(998, stats.remainingBankCount)
    }

    @Test
    fun countdownAndMissingExplanationFallbackWorkCorrectly() {
        val cd = DailyChallengeEngine.formatCountdownToNextMidnight(LocalDateTime.of(2027, 1, 2, 23, 30, 15))
        assertEquals("00:29:45", cd)

        assertNull(DailyChallengeEngine.validExplanation(bank[0]))
        assertNull(DailyChallengeEngine.validExplanation(bank[0].copy(explanation = "   ")))
        assertNull(
            DailyChallengeEngine.validExplanation(
                bank[0].copy(explanation = "No source explanation is provided for this question in the imported PDF.")
            )
        )
        assertEquals("From source", DailyChallengeEngine.validExplanation(bank[2]))
        assertNotNull(DailyChallengeEngine.resolveQuestionIdForDate(bank, emptySet(), null, "2027-01-02"))
        assertTrue(DailyChallengeEngine.computeStats(emptyList(), 1000).totalAttempted == 0)
    }
}
