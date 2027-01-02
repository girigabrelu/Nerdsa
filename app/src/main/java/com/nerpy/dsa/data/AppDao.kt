package com.nerpy.dsa.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class DailyCountRow(
    val dateIso: String,
    val count: Int
)

@Dao
interface AppDao {
    @Query("SELECT * FROM code_drafts WHERE problemId = :problemId")
    suspend fun getDraft(problemId: String): CodeDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: CodeDraftEntity)

    @Insert
    suspend fun insertSubmission(submission: SubmissionEntity): Long

    @Query("SELECT * FROM submissions WHERE problemId = :problemId ORDER BY timestampMs DESC LIMIT 50")
    fun observeSubmissions(problemId: String): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions ORDER BY timestampMs DESC LIMIT 100")
    fun observeAllSubmissions(): Flow<List<SubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ProblemProgressEntity)

    @Query("SELECT * FROM problem_progress WHERE problemId = :problemId")
    suspend fun getProgress(problemId: String): ProblemProgressEntity?

    @Query("SELECT * FROM problem_progress")
    fun observeAllProgress(): Flow<List<ProblemProgressEntity>>

    @Query("SELECT COUNT(*) FROM problem_progress WHERE solved = 1")
    fun observeSolvedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun recordStreakDay(day: StreakDayEntity)

    @Query("SELECT dateIso FROM streak_days ORDER BY dateIso DESC")
    fun observeStreakDays(): Flow<List<String>>

    @Query("SELECT dateIso FROM streak_days ORDER BY dateIso DESC")
    suspend fun getStreakDaysOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun recordDailyActivity(activity: DailyActivityEntity)

    @Query("SELECT dateIso, COUNT(problemId) AS count FROM daily_activity GROUP BY dateIso ORDER BY dateIso ASC")
    fun observeDailyActivityCounts(): Flow<List<DailyCountRow>>

    @Query("SELECT DISTINCT dateIso FROM daily_activity ORDER BY dateIso DESC")
    fun observeActiveDatesDesc(): Flow<List<String>>

    @Query("SELECT DISTINCT dateIso FROM daily_activity ORDER BY dateIso DESC")
    suspend fun getActiveDatesDescOnce(): List<String>

    // --- Daily Interview Challenge ---

    @Query("SELECT * FROM daily_challenge_assignments WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDailyAssignment(dateIso: String): DailyChallengeAssignmentEntity?

    @Query("SELECT * FROM daily_challenge_assignments WHERE dateIso = :dateIso LIMIT 1")
    fun observeDailyAssignment(dateIso: String): Flow<DailyChallengeAssignmentEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDailyAssignment(assignment: DailyChallengeAssignmentEntity): Long

    @Query("SELECT * FROM daily_challenge_attempts ORDER BY submittedAtMs DESC")
    fun observeDailyChallengeAttempts(): Flow<List<DailyChallengeAttemptEntity>>

    @Query("SELECT questionId FROM daily_challenge_attempts")
    suspend fun getAnsweredChallengeQuestionIds(): List<String>

    @Query("SELECT * FROM daily_challenge_attempts WHERE questionId = :questionId LIMIT 1")
    suspend fun getChallengeAttempt(questionId: String): DailyChallengeAttemptEntity?

    @Query("SELECT * FROM daily_challenge_attempts WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getChallengeAttemptForDate(dateIso: String): DailyChallengeAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChallengeAttempt(attempt: DailyChallengeAttemptEntity): Long

    @Transaction
    suspend fun getOrAssignDailyQuestionId(
        dateIso: String,
        allQuestions: List<InterviewMcq>,
        nowMs: Long = System.currentTimeMillis()
    ): String? {
        val existing = getDailyAssignment(dateIso)
        if (existing != null && allQuestions.any { it.id == existing.questionId }) {
            return existing.questionId
        }
        val answered = getAnsweredChallengeQuestionIds().toSet()
        val chosen = DailyChallengeEngine.resolveQuestionIdForDate(
            allQuestions = allQuestions,
            answeredIds = answered,
            existingAssignmentQuestionId = existing?.questionId,
            dateIso = dateIso
        ) ?: return null
        insertDailyAssignment(DailyChallengeAssignmentEntity(dateIso, chosen, nowMs))
        return getDailyAssignment(dateIso)?.questionId ?: chosen
    }

    @Transaction
    suspend fun submitDailyChallengeAnswer(attempt: DailyChallengeAttemptEntity): Boolean {
        // Prevent duplicate submissions for the same question or same calendar date
        if (getChallengeAttempt(attempt.questionId) != null) return false
        if (getChallengeAttemptForDate(attempt.dateIso) != null) return false
        return insertChallengeAttempt(attempt) != -1L
    }
}
