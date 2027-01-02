package com.nerpy.dsa.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.tasks.Tasks
import com.nerpy.dsa.NerpyApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Background WorkManager worker that silently refreshes an AuthorizationClient token and
 * uploads the latest local backup JSON to Google Drive appDataFolder when online.
 */
class CloudBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val app = applicationContext as? NerpyApp ?: return@withContext Result.success()
        val prefs = app.preferences.getSnapshot()
        if (!prefs.googleBackupConnected) {
            return@withContext Result.success()
        }
        if (!DriveAppDataClient.isNetworkAvailable(applicationContext)) {
            return@withContext Result.retry()
        }

        val authResult = runCatching {
            Tasks.await(
                Identity.getAuthorizationClient(applicationContext)
                    .authorize(BackupManager.buildAuthorizationRequest())
            )
        }.getOrElse {
            return@withContext Result.retry()
        }

        // If Google requires interactive consent/re-auth, do not crash or loop in background
        if (authResult.hasResolution()) {
            return@withContext Result.success()
        }
        val token = authResult.accessToken?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.success()

        val uploadResult = BackupManager.uploadLocalNow(
            app = app,
            accessToken = token,
            existingFileId = prefs.googleBackupFileId
        )
        if (uploadResult.isSuccess) Result.success() else Result.retry()
    }
}
