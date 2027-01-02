package com.nerpy.dsa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "code_drafts")
data class CodeDraftEntity(
    @PrimaryKey val problemId: String,
    val code: String,
    val updatedAtMs: Long
)

@Entity(tableName = "submissions")
data class SubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val problemId: String,
    val patternId: String,
    val status: String,
    val passed: Int,
    val total: Int,
    val runtimeMs: Double,
    val memoryKb: Double,
    val code: String,
    val userTimeComplexity: String = "",
    val userSpaceComplexity: String = "",
    val errorSummary: String = "",
    val timestampMs: Long
)

@Entity(tableName = "problem_progress")
data class ProblemProgressEntity(
    @PrimaryKey val problemId: String,
    val patternId: String,
    val solved: Boolean,
    val firstSolvedAtMs: Long? = null,
    val attempts: Int = 0,
    val lastAttemptAtMs: Long = 0
)

@Entity(tableName = "streak_days")
data class StreakDayEntity(
    @PrimaryKey val dateIso: String // yyyy-MM-dd
)

@Entity(
    tableName = "daily_activity",
    primaryKeys = ["dateIso", "problemId"]
)
data class DailyActivityEntity(
    val dateIso: String,   // yyyy-MM-dd in device local timezone
    val problemId: String
)

@Entity(tableName = "daily_challenge_assignments")
data class DailyChallengeAssignmentEntity(
    @PrimaryKey val dateIso: String, // yyyy-MM-dd in device local timezone
    val questionId: String,
    val assignedAtMs: Long
)

@Entity(tableName = "daily_challenge_attempts")
data class DailyChallengeAttemptEntity(
    @PrimaryKey val questionId: String,
    val questionNumber: Int,
    val category: String,
    val dateIso: String,
    val selectedOption: String,
    val correctOption: String,
    val isCorrect: Boolean,
    val submittedAtMs: Long
)

@Database(
    entities = [
        CodeDraftEntity::class,
        SubmissionEntity::class,
        ProblemProgressEntity::class,
        StreakDayEntity::class,
        DailyActivityEntity::class,
        DailyChallengeAssignmentEntity::class,
        DailyChallengeAttemptEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_activity` (
                        `dateIso` TEXT NOT NULL,
                        `problemId` TEXT NOT NULL,
                        PRIMARY KEY(`dateIso`, `problemId`)
                    )
                    """.trimIndent()
                )
                // Backfill ONLY real Accepted submissions using device local date.
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `daily_activity` (`dateIso`, `problemId`)
                    SELECT strftime('%Y-%m-%d', timestampMs / 1000, 'unixepoch', 'localtime'), problemId
                    FROM `submissions`
                    WHERE status = 'Accepted'
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_challenge_assignments` (
                        `dateIso` TEXT NOT NULL,
                        `questionId` TEXT NOT NULL,
                        `assignedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`dateIso`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_challenge_attempts` (
                        `questionId` TEXT NOT NULL,
                        `questionNumber` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `dateIso` TEXT NOT NULL,
                        `selectedOption` TEXT NOT NULL,
                        `correctOption` TEXT NOT NULL,
                        `isCorrect` INTEGER NOT NULL,
                        `submittedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`questionId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nerpy.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
