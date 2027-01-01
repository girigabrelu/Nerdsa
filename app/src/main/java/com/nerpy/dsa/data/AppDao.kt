package com.nerpy.dsa.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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
}
