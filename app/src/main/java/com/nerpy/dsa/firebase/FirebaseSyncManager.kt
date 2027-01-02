package com.nerpy.dsa.firebase

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestoreSettings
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Manages offline-first Firebase Auth + Cloud Firestore sync under users/{uid}.
 * Works seamlessly offline for guests and signed-in users alike.
 */
object FirebaseSyncManager {
    private const val TAG = "NerdsaFirebaseAuth"
    private const val SYNC_WORK_NAME = "nerdsa_firestore_sync"

    @Volatile
    private var persistenceConfigured = false

    val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    val firestore: FirebaseFirestore
        get() {
            val db = FirebaseFirestore.getInstance()
            if (!persistenceConfigured) {
                synchronized(this) {
                    if (!persistenceConfigured) {
                        runCatching {
                            db.firestoreSettings = firestoreSettings {
                                setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                            }
                        }
                        persistenceConfigured = true
                    }
                }
            }
            return db
        }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun formatAuthError(err: Throwable): String {
        val errorCode = (err as? FirebaseAuthException)?.errorCode
        Log.e(
            TAG,
            "class=${err::class.java.name} code=${errorCode ?: "none"} message=${err.message.orEmpty()}"
        )
        return when (err) {
            is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
            is FirebaseAuthInvalidCredentialsException -> "Invalid email or password."
            is FirebaseAuthInvalidUserException -> "No account found with this email."
            is FirebaseAuthUserCollisionException -> "An account already exists with this email or Google account."
            is FirebaseAuthException -> "${err.message ?: "Authentication error"} (${err.errorCode})"
            is FirebaseException -> err.message ?: "Firebase error occurred."
            else -> err.message ?: "Operation failed (${err::class.java.simpleName})."
        }
    }

    suspend fun exportLocalBackup(app: NerpyApp): NerdsaBackup = withContext(Dispatchers.IO) {
        val dao = app.database.appDao()
        val prefs = app.preferences.getSnapshot()
        NerdsaBackup(
            version = BACKUP_SCHEMA_VERSION,
            updatedAtMs = System.currentTimeMillis(),
            settings = BackupSettings(
                userName = prefs.userName,
                onboardingCompleted = prefs.onboardingCompleted,
                userBio = prefs.userBio,
                userDob = prefs.userDob,
                userCollege = prefs.userCollege,
                userBranch = prefs.userBranch,
                profileCompleted = prefs.profileCompleted,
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

    suspend fun restoreBackupIntoLocal(app: NerpyApp, backup: NerdsaBackup) = withContext(Dispatchers.IO) {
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

    suspend fun fetchRemoteBackup(uid: String): Result<NerdsaBackup?> = withContext(Dispatchers.IO) {
        runCatching {
            val userRef = firestore.collection("users").document(uid)
            val rootSnap = Tasks.await(userRef.get())
            if (!rootSnap.exists()) return@runCatching null

            val profileMap = rootSnap.get("profile") as? Map<*, *> ?: emptyMap<String, Any>()
            val settingsMap = rootSnap.get("settings") as? Map<*, *> ?: emptyMap<String, Any>()
            val streakList = (rootSnap.get("streaks") as? Map<*, *>)?.get("days") as? List<*> ?: emptyList<Any>()

            val settings = BackupSettings(
                userName = profileMap["name"] as? String ?: "",
                userBio = profileMap["bio"] as? String ?: "",
                userDob = profileMap["dob"] as? String ?: "",
                userCollege = profileMap["college"] as? String ?: "",
                userBranch = profileMap["branch"] as? String ?: "",
                profileCompleted = profileMap["profileCompleted"] as? Boolean ?: false,
                joinedDateIso = profileMap["joinedDateIso"] as? String ?: "",
                avatarType = profileMap["avatarType"] as? String ?: "builtin",
                avatarId = profileMap["avatarId"] as? String ?: "cat",
                onboardingCompleted = true,
                reminderEnabled = settingsMap["reminderEnabled"] as? Boolean ?: false,
                reminderHour = (settingsMap["reminderHour"] as? Number)?.toInt() ?: 20,
                reminderMinute = (settingsMap["reminderMinute"] as? Number)?.toInt() ?: 0,
                notificationsEnabled = settingsMap["notificationsEnabled"] as? Boolean ?: true,
                lastProblemId = settingsMap["lastProblemId"] as? String
            )

            val drafts = Tasks.await(userRef.collection("drafts").get()).documents.map { doc ->
                BackupCodeDraft(
                    problemId = doc.id,
                    code = doc.getString("code").orEmpty(),
                    updatedAtMs = doc.getLong("updatedAtMs") ?: 0L
                )
            }
            val progress = Tasks.await(userRef.collection("progress").get()).documents.map { doc ->
                BackupProblemProgress(
                    problemId = doc.id,
                    patternId = doc.getString("patternId").orEmpty(),
                    solved = doc.getBoolean("solved") ?: false,
                    firstSolvedAtMs = doc.getLong("firstSolvedAtMs"),
                    attempts = (doc.getLong("attempts") ?: 0L).toInt(),
                    lastAttemptAtMs = doc.getLong("lastAttemptAtMs") ?: 0L
                )
            }
            val submissions = Tasks.await(userRef.collection("submissions").get()).documents.map { doc ->
                BackupSubmission(
                    problemId = doc.getString("problemId").orEmpty(),
                    patternId = doc.getString("patternId").orEmpty(),
                    status = doc.getString("status").orEmpty(),
                    passed = (doc.getLong("passed") ?: 0L).toInt(),
                    total = (doc.getLong("total") ?: 0L).toInt(),
                    runtimeMs = doc.getDouble("runtimeMs") ?: 0.0,
                    memoryKb = doc.getDouble("memoryKb") ?: 0.0,
                    code = doc.getString("code").orEmpty(),
                    userTimeComplexity = doc.getString("userTimeComplexity").orEmpty(),
                    userSpaceComplexity = doc.getString("userSpaceComplexity").orEmpty(),
                    errorSummary = doc.getString("errorSummary").orEmpty(),
                    timestampMs = doc.getLong("timestampMs") ?: 0L
                )
            }
            val dailyActivity = Tasks.await(userRef.collection("dailyActivity").get()).documents.mapNotNull { doc ->
                val dateIso = doc.getString("dateIso") ?: return@mapNotNull null
                val problemId = doc.getString("problemId") ?: return@mapNotNull null
                BackupDailyActivity(dateIso, problemId)
            }
            val assignments = Tasks.await(userRef.collection("challengeAssignments").get()).documents.mapNotNull { doc ->
                val qid = doc.getString("questionId") ?: return@mapNotNull null
                BackupChallengeAssignment(
                    dateIso = doc.id,
                    questionId = qid,
                    assignedAtMs = doc.getLong("assignedAtMs") ?: 0L
                )
            }
            val attempts = Tasks.await(userRef.collection("challengeAttempts").get()).documents.map { doc ->
                BackupChallengeAttempt(
                    questionId = doc.id,
                    questionNumber = (doc.getLong("questionNumber") ?: 0L).toInt(),
                    category = doc.getString("category").orEmpty(),
                    dateIso = doc.getString("dateIso").orEmpty(),
                    selectedOption = doc.getString("selectedOption").orEmpty(),
                    correctOption = doc.getString("correctOption").orEmpty(),
                    isCorrect = doc.getBoolean("isCorrect") ?: false,
                    submittedAtMs = doc.getLong("submittedAtMs") ?: 0L
                )
            }

            NerdsaBackup(
                version = (rootSnap.getLong("version") ?: BACKUP_SCHEMA_VERSION.toLong()).toInt(),
                updatedAtMs = rootSnap.getLong("updatedAtMs") ?: 0L,
                settings = settings,
                codeDrafts = drafts,
                submissions = submissions,
                problemProgress = progress,
                streakDays = streakList.filterIsInstance<String>(),
                dailyActivity = dailyActivity,
                dailyChallengeAssignments = assignments,
                dailyChallengeAttempts = attempts
            )
        }
    }

    suspend fun pushLocalToFirestore(app: NerpyApp, uid: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = exportLocalBackup(app)
            val userRef = firestore.collection("users").document(uid)
            val email = auth.currentUser?.email.orEmpty()

            val rootData = mapOf(
                "version" to backup.version,
                "updatedAtMs" to backup.updatedAtMs,
                "profile" to mapOf(
                    "name" to backup.settings.userName,
                    "email" to email,
                    "dob" to backup.settings.userDob,
                    "college" to backup.settings.userCollege,
                    "branch" to backup.settings.userBranch,
                    "bio" to backup.settings.userBio,
                    "profileCompleted" to backup.settings.profileCompleted,
                    "joinedDateIso" to backup.settings.joinedDateIso,
                    "avatarType" to backup.settings.avatarType,
                    "avatarId" to backup.settings.avatarId
                ),
                "settings" to mapOf(
                    "reminderEnabled" to backup.settings.reminderEnabled,
                    "reminderHour" to backup.settings.reminderHour,
                    "reminderMinute" to backup.settings.reminderMinute,
                    "notificationsEnabled" to backup.settings.notificationsEnabled,
                    "lastProblemId" to backup.settings.lastProblemId
                ),
                "streaks" to mapOf(
                    "days" to backup.streakDays
                )
            )
            Tasks.await(userRef.set(rootData, SetOptions.merge()))

            val writes = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any?>>>()
            backup.codeDrafts.forEach { d ->
                writes.add(
                    userRef.collection("drafts").document(d.problemId) to mapOf(
                        "code" to d.code,
                        "updatedAtMs" to d.updatedAtMs
                    )
                )
            }
            backup.problemProgress.forEach { p ->
                writes.add(
                    userRef.collection("progress").document(p.problemId) to mapOf(
                        "patternId" to p.patternId,
                        "solved" to p.solved,
                        "firstSolvedAtMs" to p.firstSolvedAtMs,
                        "attempts" to p.attempts,
                        "lastAttemptAtMs" to p.lastAttemptAtMs
                    )
                )
            }
            backup.submissions.takeLast(150).forEach { s ->
                val docId = "${s.problemId}_${s.timestampMs}"
                writes.add(
                    userRef.collection("submissions").document(docId) to mapOf(
                        "problemId" to s.problemId,
                        "patternId" to s.patternId,
                        "status" to s.status,
                        "passed" to s.passed,
                        "total" to s.total,
                        "runtimeMs" to s.runtimeMs,
                        "memoryKb" to s.memoryKb,
                        "code" to s.code,
                        "userTimeComplexity" to s.userTimeComplexity,
                        "userSpaceComplexity" to s.userSpaceComplexity,
                        "errorSummary" to s.errorSummary,
                        "timestampMs" to s.timestampMs
                    )
                )
            }
            backup.dailyActivity.forEach { a ->
                writes.add(
                    userRef.collection("dailyActivity").document("${a.dateIso}_${a.problemId}") to mapOf(
                        "dateIso" to a.dateIso,
                        "problemId" to a.problemId
                    )
                )
            }
            backup.dailyChallengeAssignments.forEach { a ->
                writes.add(
                    userRef.collection("challengeAssignments").document(a.dateIso) to mapOf(
                        "questionId" to a.questionId,
                        "assignedAtMs" to a.assignedAtMs
                    )
                )
            }
            backup.dailyChallengeAttempts.forEach { a ->
                writes.add(
                    userRef.collection("challengeAttempts").document(a.questionId) to mapOf(
                        "questionNumber" to a.questionNumber,
                        "category" to a.category,
                        "dateIso" to a.dateIso,
                        "selectedOption" to a.selectedOption,
                        "correctOption" to a.correctOption,
                        "isCorrect" to a.isCorrect,
                        "submittedAtMs" to a.submittedAtMs
                    )
                )
            }

            // Firestore batches allow max 500 writes per commit
            writes.chunked(400).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { (ref, data) -> batch.set(ref, data, SetOptions.merge()) }
                Tasks.await(batch.commit())
            }

            app.preferences.setLastSyncAtMs(System.currentTimeMillis())
        }
    }

    suspend fun deleteAccountAndFirestoreData(app: NerpyApp): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val user = auth.currentUser ?: error("No signed-in user.")
            val uid = user.uid
            val userRef = firestore.collection("users").document(uid)

            val subcollections = listOf(
                "drafts",
                "progress",
                "submissions",
                "dailyActivity",
                "challengeAssignments",
                "challengeAttempts"
            )
            subcollections.forEach { col ->
                val snap = Tasks.await(userRef.collection(col).get())
                snap.documents.chunked(400).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    Tasks.await(batch.commit())
                }
            }
            Tasks.await(userRef.delete())
            Tasks.await(user.delete())
            cancelAutoSync(app)
            app.preferences.setAuthMode("guest")
            app.preferences.setLastSyncAtMs(0L)
        }
    }

    fun scheduleAutoSync(context: Context) {
        if (auth.currentUser == null) return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<FirestoreSyncWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelAutoSync(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(SYNC_WORK_NAME)
    }
}
