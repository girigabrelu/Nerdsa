package com.nerpy.dsa.firebase

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nerpy.dsa.NerpyApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Background WorkManager worker syncing local Nerdsa data to Firestore users/{uid}
 * whenever network connectivity is available and a verified Firebase user is signed in.
 */
class FirestoreSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val app = applicationContext as? NerpyApp ?: return@withContext Result.success()
        val user = FirebaseSyncManager.auth.currentUser ?: return@withContext Result.success()
        if (!user.isEmailVerified && user.providerData.any { it.providerId == "password" }) {
            return@withContext Result.success()
        }
        if (!FirebaseSyncManager.isNetworkAvailable(applicationContext)) {
            return@withContext Result.retry()
        }
        val result = FirebaseSyncManager.pushLocalToFirestore(app, user.uid)
        if (result.isSuccess) Result.success() else Result.retry()
    }
}
