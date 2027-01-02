package com.nerpy.dsa.backup

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val BACKUP_SCHEMA_VERSION = 1
const val BACKUP_FILE_NAME = "nerdsa_backup_v1.json"

@Serializable
data class BackupSettings(
    val userName: String = "",
    val onboardingCompleted: Boolean = false,
    val userBio: String = "",
    val joinedDateIso: String = "",
    val avatarType: String = "builtin",
    val avatarId: String = "cat",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val notificationsEnabled: Boolean = true,
    val lastProblemId: String? = null
)

@Serializable
data class BackupCodeDraft(
    val problemId: String,
    val code: String,
    val updatedAtMs: Long
)

@Serializable
data class BackupSubmission(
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

@Serializable
data class BackupProblemProgress(
    val problemId: String,
    val patternId: String,
    val solved: Boolean,
    val firstSolvedAtMs: Long? = null,
    val attempts: Int = 0,
    val lastAttemptAtMs: Long = 0
)

@Serializable
data class BackupDailyActivity(
    val dateIso: String,
    val problemId: String
)

@Serializable
data class BackupChallengeAssignment(
    val dateIso: String,
    val questionId: String,
    val assignedAtMs: Long
)

@Serializable
data class BackupChallengeAttempt(
    val questionId: String,
    val questionNumber: Int,
    val category: String,
    val dateIso: String,
    val selectedOption: String,
    val correctOption: String,
    val isCorrect: Boolean,
    val submittedAtMs: Long
)

@Serializable
data class NerdsaBackup(
    val version: Int = BACKUP_SCHEMA_VERSION,
    val updatedAtMs: Long = 0L,
    val settings: BackupSettings = BackupSettings(),
    val codeDrafts: List<BackupCodeDraft> = emptyList(),
    val submissions: List<BackupSubmission> = emptyList(),
    val problemProgress: List<BackupProblemProgress> = emptyList(),
    val streakDays: List<String> = emptyList(),
    val dailyActivity: List<BackupDailyActivity> = emptyList(),
    val dailyChallengeAssignments: List<BackupChallengeAssignment> = emptyList(),
    val dailyChallengeAttempts: List<BackupChallengeAttempt> = emptyList()
) {
    fun hasMeaningfulData(): Boolean =
        codeDrafts.isNotEmpty() ||
            submissions.isNotEmpty() ||
            problemProgress.isNotEmpty() ||
            streakDays.isNotEmpty() ||
            dailyActivity.isNotEmpty() ||
            dailyChallengeAttempts.isNotEmpty()
}

enum class SyncDecision {
    RESTORE_CLOUD,
    ASK_USER_CONFLICT,
    UPLOAD_LOCAL
}

object CloudBackupCodec {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun encode(backup: NerdsaBackup): String =
        json.encodeToString(NerdsaBackup.serializer(), backup)

    fun decode(raw: String): Result<NerdsaBackup> = runCatching {
        val parsed = json.decodeFromString(NerdsaBackup.serializer(), raw)
        require(parsed.version in 1..BACKUP_SCHEMA_VERSION) {
            "Unsupported backup version: ${parsed.version}"
        }
        parsed
    }

    fun decideSyncAction(localHasData: Boolean, remoteBackupExists: Boolean): SyncDecision = when {
        remoteBackupExists && !localHasData -> SyncDecision.RESTORE_CLOUD
        remoteBackupExists && localHasData -> SyncDecision.ASK_USER_CONFLICT
        else -> SyncDecision.UPLOAD_LOCAL
    }
}
