package com.nerpy.dsa.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class TopicProgress(
    val category: String,
    val solved: Int,
    val total: Int
) {
    val fraction: Float
        get() = if (total > 0) (solved.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val percent: Int
        get() = (fraction * 100f).toInt().coerceIn(0, 100)
}

data class ProfileAchievement(
    val id: String,
    val title: String,
    val subtitle: String
)

data class ProfileStats(
    val solvedCount: Int = 0,
    val totalProblems: Int = 0,
    val completedPatterns: Int = 0,
    val totalPatterns: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val practiceDays: Int = 0,
    val progressPercent: Int = 0,
    val topicProgress: List<TopicProgress> = emptyList(),
    val achievements: List<ProfileAchievement> = emptyList()
) {
    val hasAnyProgress: Boolean
        get() = solvedCount > 0 || practiceDays > 0
}

/**
 * Pure JVM-testable aggregation of real Room progress & daily_activity rows for the
 * Profile screen and Share My Work card. Never fabricates or hardcodes user progress.
 */
object ProfileStatsCalculator {
    const val MAX_BIO_LENGTH = 120
    const val DEFAULT_AVATAR_ID = "cat"
    const val AVATAR_TYPE_BUILTIN = "builtin"
    const val AVATAR_TYPE_CUSTOM = "custom"

    fun compute(
        patternIndex: List<PatternIndexItem>,
        progressRows: List<ProblemProgressEntity>,
        dailyRows: List<DailyCountRow>,
        totalProblemsOverride: Int? = null,
        today: LocalDate = LocalDate.now()
    ): ProfileStats {
        val solvedRows = progressRows.filter { it.solved }
        val solvedProblemIds = solvedRows.map { it.problemId }.toSet()
        val solvedByPattern = solvedRows.groupBy { it.patternId }.mapValues { it.value.size }

        val totalProblems = (totalProblemsOverride ?: patternIndex.sumOf { it.problemCount }).coerceAtLeast(0)
        val solvedCount = solvedProblemIds.size.coerceAtMost(if (totalProblems > 0) totalProblems else solvedProblemIds.size)
        val progressPercent = if (totalProblems > 0) {
            ((solvedCount.toFloat() / totalProblems.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val totalPatterns = patternIndex.size
        val completedPatterns = patternIndex.count { item ->
            item.problemCount > 0 && (solvedByPattern[item.id] ?: 0) >= item.problemCount
        }

        val activeDatesDesc = dailyRows
            .filter { it.count > 0 }
            .map { it.dateIso }
            .distinct()
            .sortedDescending()
        val practiceDays = activeDatesDesc.size
        val currentStreak = PreferencesStore.computeStreak(activeDatesDesc, today)
        val longestStreak = PreferencesStore.computeBestStreak(activeDatesDesc, today)

        val topicProgress = patternIndex
            .groupBy { it.category }
            .entries
            .map { (category, items) ->
                val catTotal = items.sumOf { it.problemCount }
                val catSolved = items.sumOf { (solvedByPattern[it.id] ?: 0).coerceAtMost(it.problemCount) }
                TopicProgress(category = category, solved = catSolved, total = catTotal)
            }
            .sortedWith(compareByDescending<TopicProgress> { it.solved }.thenBy { it.category })

        val achievements = buildList {
            if (solvedCount >= 1) {
                add(ProfileAchievement("first_solve", "First Solve", "Accepted your first DSA solution"))
            }
            if (longestStreak >= 3) {
                add(ProfileAchievement("streak_3", "3-Day Streak", "Practiced 3 consecutive days"))
            }
            if (longestStreak >= 7) {
                add(ProfileAchievement("streak_7", "7-Day Streak", "Built a full week habit"))
            }
            if (completedPatterns >= 1) {
                add(ProfileAchievement("pattern_1", "Pattern Mastered", "Completed all problems in a pattern"))
            }
            if (solvedCount >= 10) {
                add(ProfileAchievement("solved_10", "10 Solved", "Solved 10 DSA problems offline"))
            }
            if (solvedCount >= 25) {
                add(ProfileAchievement("solved_25", "25 Solved", "Quarter of the pattern library done"))
            }
            if (solvedCount >= 50) {
                add(ProfileAchievement("solved_50", "Halfway There", "Solved 50 DSA problems"))
            }
            if (totalProblems > 0 && solvedCount >= totalProblems) {
                add(ProfileAchievement("all_done", "Library Complete", "Solved every Nerdsa problem"))
            }
        }

        return ProfileStats(
            solvedCount = solvedCount,
            totalProblems = totalProblems,
            completedPatterns = completedPatterns,
            totalPatterns = totalPatterns,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            practiceDays = practiceDays,
            progressPercent = progressPercent,
            topicProgress = topicProgress,
            achievements = achievements
        )
    }

    fun sanitizeBio(raw: String): String =
        raw.replace("\n", " ").trim().take(MAX_BIO_LENGTH)

    fun formatJoinedDate(dateIso: String): String {
        if (dateIso.isBlank()) return "Not set"
        return runCatching {
            val date = LocalDate.parse(dateIso)
            "Joined ${date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}"
        }.getOrElse { "Joined $dateIso" }
    }
}
