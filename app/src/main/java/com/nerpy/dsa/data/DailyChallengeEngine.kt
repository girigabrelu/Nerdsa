package com.nerpy.dsa.data

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

data class DailyChallengeStats(
    val totalAttempted: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val accuracyPercent: Int = 0,
    val currentStreak: Int = 0,
    val remainingBankCount: Int = 0
)

/**
 * Pure JVM-testable business rules for the offline Daily Interview Challenge:
 * - Exactly one question per local calendar day
 * - Answered questions are never re-selected
 * - Unanswered assigned questions stay pinned across restarts and navigation
 * - Local-midnight countdown until next day's challenge
 */
object DailyChallengeEngine {
    private const val LEGACY_MISSING_EXPLANATION_PLACEHOLDER =
        "No source explanation is provided for this question in the imported PDF."

    /**
     * Returns the question ID that should be assigned for [dateIso].
     * If [existingAssignmentQuestionId] already exists for today, it is preserved verbatim.
     * Otherwise picks the first unanswered question deterministically using the date hash.
     * Returns null when all questions in the bank have already been answered.
     */
    fun resolveQuestionIdForDate(
        allQuestions: List<InterviewMcq>,
        answeredIds: Set<String>,
        existingAssignmentQuestionId: String?,
        dateIso: String
    ): String? {
        if (!existingAssignmentQuestionId.isNullOrBlank()) {
            // Keep today's assigned question pinned (whether answered or unanswered)
            if (allQuestions.any { it.id == existingAssignmentQuestionId }) {
                return existingAssignmentQuestionId
            }
        }
        val available = allQuestions.filter { it.id !in answeredIds }
        if (available.isEmpty()) return null

        val idx = (dateIso.hashCode() and Int.MAX_VALUE) % available.size
        return available[idx].id
    }

    /**
     * Computes real statistics strictly from persisted [attempts] — never fabricated.
     */
    fun computeStats(
        attempts: List<DailyChallengeAttemptEntity>,
        totalBankSize: Int,
        today: LocalDate = LocalDate.now()
    ): DailyChallengeStats {
        val total = attempts.size
        val correct = attempts.count { it.isCorrect }
        val incorrect = total - correct
        val accuracy = if (total > 0) ((correct.toFloat() / total.toFloat()) * 100f).toInt() else 0
        val activeDatesDesc = attempts.map { it.dateIso }.distinct().sortedDescending()
        val streak = PreferencesStore.computeStreak(activeDatesDesc, today)
        val remaining = (totalBankSize - total).coerceAtLeast(0)

        return DailyChallengeStats(
            totalAttempted = total,
            correctCount = correct,
            incorrectCount = incorrect,
            accuracyPercent = accuracy,
            currentStreak = streak,
            remainingBankCount = remaining
        )
    }

    /**
     * Returns formatted HH:MM:SS remaining until the next local calendar midnight.
     */
    fun formatCountdownToNextMidnight(now: LocalDateTime = LocalDateTime.now()): String {
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        val seconds = Duration.between(now, nextMidnight).seconds.coerceAtLeast(0L)
        val h = seconds / 3600L
        val m = (seconds % 3600L) / 60L
        val s = seconds % 60L
        return "%02d:%02d:%02d".format(h, m, s)
    }

    fun validExplanation(question: InterviewMcq): String? {
        val cleaned = question.explanation?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        if (cleaned.equals(LEGACY_MISSING_EXPLANATION_PLACEHOLDER, ignoreCase = true)) return null
        return cleaned
    }
}
