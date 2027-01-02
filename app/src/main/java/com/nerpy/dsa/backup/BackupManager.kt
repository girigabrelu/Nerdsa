package com.nerpy.dsa.backup

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.common.api.Scope
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.CodeDraftEntity
import com.nerpy.dsa.data.DailyActivityEntity
import com.nerpy.dsa.data.DailyChallengeAssignmentEntity
import com.nerpy.dsa.data.DailyChallengeAttemptEntity
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.data.ProblemProgressEntity
import com.nerpy.dsa.data.StreakDayEntity
import com.nerpy.dsa.data.SubmissionEntity
import com.nerpy.dsa.reminder.ReminderScheduler

/**
 * Coordinates optional Google AuthorizationClient requests, local backup export/restore,
 * and WorkManager background uploads to Drive appDataFolder.
 */
object BackupManager {
    const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val BACKUP_WORK_NAME = "nerdsa_cloud_backup"

    fun buildAuthorizationRequest(): AuthorizationRequest =
        AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_APPDATA_SCOPE)))
            .build()

    suspend fun exportLocalBackup(app: NerpyApp): NerdsaBackup {
        val dao = app.database.appDao()
        val prefs = app.preferences.getSnapshot()
        return NerdsaBackup(
            version = BACKUP_SCHEMA_VERSION,
            updatedAtMs = System.currentTimeMillis(),
            settings = BackupSettings(
                userName = prefs.userName,
                onboardingCompleted = prefs.onboardingCompleted,
                userBio = prefs.userBio,
                joinedDateIso = prefs.joinedDateIso,
                avatarType = prefs.avatarType,
                avatarId = prefs.avatarId,
                reminderEnabled = prefs.reminderEnabled,
                reminderHour = prefs.reminderHour,
                reminderMinute = prefs.reminderMinute,
                notificationsEnabled = prefs.notificationsEnabled,
                lastProblemId = prefs.lastProblemId
            ),
            codeDrafts = dao.getAllDraftsOnce().map {
                BackupCodeDraft(it.problemId, it.code, it.updatedAtMs)
            },
            submissions = dao.getAllSubmissionsOnce().map {
                BackupSubmission(
                    problemId = it.problemId,
                    patternId = it.patternId,
                    status = it.status,
                    passed = it.passed,
                    total = it.total,
                    runtimeMs = it.runtimeMs,
                    memoryKb = it.memoryKb,
                    code = it.code,
                    userTimeComplexity = it.userTimeComplexity,
                    userSpaceComplexity = it.userSpaceComplexity,
                    errorSummary = it.errorSummary,
                    timestampMs = it.timestampMs
                )
            },
            problemProgress = dao.getAllProgressOnce().map {
                BackupProblemProgress(
                    problemId = it.problemId,
                    patternId = it.patternId,
                    solved = it.solved,
                    firstSolvedAtMs = it.firstSolvedAtMs,
                    attempts = it.attempts,
                    lastAttemptAtMs = it.lastAttemptAtMs
                )
            },
            streakDays = dao.getStreakDaysOnce(),
            dailyActivity = dao.getAllDailyActivityOnce().map {
                BackupDailyActivity(it.dateIso, it.problemId)
            },
            dailyChallengeAssignments = dao.getAllDailyAssignmentsOnce().map {
                BackupChallengeAssignment(it.dateIso, it.questionId, it.assignedAtMs)
            },
            dailyChallengeAttempts = dao.getAllChallengeAttemptsOnce().map {
                BackupChallengeAttempt(
                    questionId = it.questionId,
                    questionNumber = it.questionNumber,
                    category = it.category,
                    dateIso = it.dateIso,
                    selectedOption = it.selectedOption,
                    correctOption = it.correctOption,
                    isCorrect = it.isCorrect,
                    submittedAtMs = it.submittedAtMs
                )
            }
        )
    }

    suspend fun localHasData(app: NerpyApp): Boolean =
        exportLocalBackup(app).hasMeaningfulData()

    suspend fun restoreBackupIntoLocal(app: NerpyApp, backup: NerdsaBackup) {
        val dao = app.database.appDao()
        dao.replaceAllUserDataFromBackup(
            drafts = backup.codeDrafts.map {
                CodeDraftEntity(it.problemId, it.code, it.updatedAtMs)
            },
            submissions = backup.submissions.map {
                SubmissionEntity(
                    problemId = it.problemId,
                    patternId = it.patternId,
                    status = it.status,
                    passed = it.passed,
                    total = it.total,
                    runtimeMs = it.runtimeMs,
                    memoryKb = it.memoryKb,
                    code = it.code,
                    userTimeComplexity = it.userTimeComplexity,
                    userSpaceComplexity = it.userSpaceComplexity,
                    errorSummary = it.errorSummary,
                    timestampMs = it.timestampMs
                )
            },
            progress = backup.problemProgress.map {
                ProblemProgressEntity(
                    problemId = it.problemId,
                    patternId = it.patternId,
                    solved = it.solved,
                    firstSolvedAtMs = it.firstSolvedAtMs,
                    attempts = it.attempts,
                    lastAttemptAtMs = it.lastAttemptAtMs
                )
            },
            streakDays = backup.streakDays.map { StreakDayEntity(it) },
            dailyActivity = backup.dailyActivity.map { DailyActivityEntity(it.dateIso, it.problemId) },
            assignments = backup.dailyChallengeAssignments.map {
                DailyChallengeAssignmentEntity(it.dateIso, it.questionId, it.assignedAtMs)
            },
            attempts = backup.dailyChallengeAttempts.map {
                DailyChallengeAttemptEntity(
                    questionId = it.questionId,
                    questionNumber = it.questionNumber,
                    category = it.category,
                    dateIso = it.dateIso,
                    selectedOption = it.selectedOption,
                    correctOption = it.correctOption,
                    isCorrect = it.isCorrect,
                    submittedAtMs = it.submittedAtMs
                )
            }
        )
        app.preferences.applyRestoredSettings(backup.settings)

        // Keep daily reminder schedule synchronized after restoring settings
        val restored = app.preferences.getSnapshot()
        if (restored.reminderEnabled && restored.notificationsEnabled) {
            val practicedToday = PreferencesStore.hasPracticedToday(dao.getActiveDatesDescOnce())
            ReminderScheduler.scheduleDaily(
                context = app,
                hour = restored.reminderHour,
                minute = restored.reminderMinute,
                skipToday = practicedToday
            )
        } else {
            ReminderScheduler.cancel(app)
        }
    }

    suspend fun uploadLocalNow(
        app: NerpyApp,
        accessToken: String,
        existingFileId: String? = null
    ): Result<String> {
        if (!DriveAppDataClient.isNetworkAvailable(app)) {
            return Result.failure(IllegalStateException("No internet connection."))
        }
        val prefs = app.preferences.getSnapshot()
        val cachedId = existingFileId ?: prefs.googleBackupFileId
            ?: DriveAppDataClient.findBackupFileId(accessToken).getOrNull()
        val backup = exportLocalBackup(app)
        val result = DriveAppDataClient.uploadBackup(accessToken, backup, cachedId)
        result.onSuccess { fileId ->
            app.preferences.setGoogleBackupConnected(true)
            app.preferences.setGoogleBackupState(fileId, System.currentTimeMillis())
        }
        return result
    }

    fun scheduleAutoBackup(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<CloudBackupWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            BACKUP_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelAutoBackup(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(BACKUP_WORK_NAME)
    }

    suspend fun disconnect(app: NerpyApp) {
        cancelAutoBackup(app)
        app.preferences.clearGoogleBackupConnection()
    }
}
