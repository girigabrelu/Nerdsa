package com.nerpy.dsa.ui.components

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.backup.BackupManager
import com.nerpy.dsa.backup.CloudBackupCodec
import com.nerpy.dsa.backup.DriveAppDataClient
import com.nerpy.dsa.backup.NerdsaBackup
import com.nerpy.dsa.backup.SyncDecision
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.launch

data class GoogleBackupPendingConflict(
    val accessToken: String,
    val remoteFileId: String,
    val remoteBackup: NerdsaBackup
)

data class GoogleBackupFlowState(
    val isBusy: Boolean,
    val statusMessage: String?,
    val isError: Boolean,
    val pendingConflict: GoogleBackupPendingConflict?,
    val startSignIn: () -> Unit,
    val backUpNow: () -> Unit,
    val chooseKeepCloud: () -> Unit,
    val chooseKeepLocal: () -> Unit,
    val dismissConflict: () -> Unit,
    val clearMessage: () -> Unit
)

/**
 * Shared AuthorizationClient + Drive appDataFolder sync flow reused by
 * both OnboardingScreen and SettingsScreen.
 */
@Composable
fun rememberGoogleBackupFlow(
    onRestoredFromCloud: () -> Unit = {},
    onConnectedNoRestore: () -> Unit = {}
): GoogleBackupFlowState {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    var isBusy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var pendingConflict by remember { mutableStateOf<GoogleBackupPendingConflict?>(null) }
    var modeBackUpOnly by remember { mutableStateOf(false) }

    fun showError(msg: String) {
        statusMessage = msg
        isError = true
        isBusy = false
    }

    fun showSuccess(msg: String) {
        statusMessage = msg
        isError = false
        isBusy = false
    }

    fun handleAccessToken(token: String) {
        scope.launch {
            if (!DriveAppDataClient.isNetworkAvailable(context)) {
                showError("No internet connection. Your local data is safe.")
                return@launch
            }
            if (modeBackUpOnly) {
                BackupManager.uploadLocalNow(app, token)
                    .onSuccess {
                        BackupManager.scheduleAutoBackup(context)
                        showSuccess("Backup updated on Google Drive.")
                    }
                    .onFailure { err ->
                        showError(err.message ?: "Backup failed. Your local data is safe.")
                    }
                return@launch
            }

            val remoteIdResult = DriveAppDataClient.findBackupFileId(token)
            val remoteId = remoteIdResult.getOrElse { err ->
                showError(err.message ?: "Could not check Google Drive backup.")
                return@launch
            }

            val localHasData = BackupManager.localHasData(app)
            val decision = CloudBackupCodec.decideSyncAction(
                localHasData = localHasData,
                remoteBackupExists = remoteId != null
            )

            when (decision) {
                SyncDecision.RESTORE_CLOUD -> {
                    val backup = DriveAppDataClient.downloadBackup(token, remoteId!!)
                        .getOrElse { err ->
                            showError(err.message ?: "Could not restore backup.")
                            return@launch
                        }
                    BackupManager.restoreBackupIntoLocal(app, backup)
                    app.preferences.setGoogleBackupConnected(true)
                    app.preferences.setGoogleBackupState(remoteId, System.currentTimeMillis())
                    BackupManager.scheduleAutoBackup(context)
                    showSuccess("Progress restored from Google Drive.")
                    onRestoredFromCloud()
                }
                SyncDecision.ASK_USER_CONFLICT -> {
                    val backup = DriveAppDataClient.downloadBackup(token, remoteId!!)
                        .getOrElse { err ->
                            showError(err.message ?: "Could not read cloud backup.")
                            return@launch
                        }
                    isBusy = false
                    pendingConflict = GoogleBackupPendingConflict(
                        accessToken = token,
                        remoteFileId = remoteId,
                        remoteBackup = backup
                    )
                }
                SyncDecision.UPLOAD_LOCAL -> {
                    BackupManager.uploadLocalNow(app, token, existingFileId = remoteId)
                        .onSuccess {
                            BackupManager.scheduleAutoBackup(context)
                            showSuccess("Connected & backed up to Google Drive.")
                            onConnectedNoRestore()
                        }
                        .onFailure { err ->
                            showError(err.message ?: "Upload failed. Your local data is safe.")
                        }
                }
            }
        }
    }

    fun logAuthFailure(stage: String, err: Throwable): Int? {
        val statusCode = (err as? ApiException)?.statusCode
        Log.e(
            "NerdsaGoogleAuth",
            "stage=$stage exception=${err::class.java.name} statusCode=${statusCode ?: "none"} message=${err.message.orEmpty()}"
        )
        return statusCode
    }

    fun isCancelStatus(code: Int?): Boolean =
        code == CommonStatusCodes.CANCELED || code == 12501

    val resolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        val data = activityResult.data
        Log.d(
            "NerdsaGoogleAuth",
            "resolutionResult resultCode=${activityResult.resultCode} hasData=${data != null}"
        )

        if (data == null) {
            if (activityResult.resultCode == Activity.RESULT_CANCELED) {
                showError("Google sign-in cancelled. Continuing offline.")
            } else {
                Log.e(
                    "NerdsaGoogleAuth",
                    "stage=resolutionResult exception=null statusCode=none resultCode=${activityResult.resultCode} message=Intent data was null"
                )
                showError("Google authorization failed (result ${activityResult.resultCode}). Check Logcat tag NerdsaGoogleAuth.")
            }
            return@rememberLauncherForActivityResult
        }

        val authResult = try {
            Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
        } catch (err: Throwable) {
            val code = logAuthFailure("getAuthorizationResultFromIntent", err)
            if (isCancelStatus(code)) {
                showError("Google sign-in cancelled. Continuing offline.")
            } else {
                val codePart = if (code != null) " (code $code)" else ""
                showError("Google authorization failed$codePart. Check Logcat tag NerdsaGoogleAuth.")
            }
            return@rememberLauncherForActivityResult
        }

        if (activityResult.resultCode != Activity.RESULT_OK) {
            Log.e(
                "NerdsaGoogleAuth",
                "stage=resolutionResult exception=null statusCode=none resultCode=${activityResult.resultCode} message=Non-OK result returned without ApiException"
            )
            showError("Google authorization failed (result ${activityResult.resultCode}). Check Logcat tag NerdsaGoogleAuth.")
            return@rememberLauncherForActivityResult
        }

        val token = authResult.accessToken
        if (token.isNullOrBlank()) {
            Log.e(
                "NerdsaGoogleAuth",
                "stage=tokenCheck exception=null statusCode=none message=AuthorizationResult returned blank access token"
            )
            showError("Google authorization failed: no access token received.")
            return@rememberLauncherForActivityResult
        }
        handleAccessToken(token)
    }

    fun launchAuthorize(backUpOnly: Boolean) {
        if (!DriveAppDataClient.isNetworkAvailable(context)) {
            showError("No internet connection. You can continue offline as a guest.")
            return
        }
        modeBackUpOnly = backUpOnly
        isBusy = true
        statusMessage = null
        isError = false

        Identity.getAuthorizationClient(context)
            .authorize(BackupManager.buildAuthorizationRequest())
            .addOnSuccessListener { result ->
                if (result.hasResolution()) {
                    val pendingIntent = result.pendingIntent
                    if (pendingIntent == null) {
                        Log.e(
                            "NerdsaGoogleAuth",
                            "stage=authorizeSuccess exception=null statusCode=none message=hasResolution=true but pendingIntent is null"
                        )
                        showError("Google authorization prompt unavailable.")
                        return@addOnSuccessListener
                    }
                    runCatching {
                        resolutionLauncher.launch(
                            IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                        )
                    }.onFailure { err ->
                        logAuthFailure("launchPendingIntent", err)
                        showError("Could not open Google sign-in prompt.")
                    }
                } else {
                    val token = result.accessToken
                    if (token.isNullOrBlank()) {
                        Log.e(
                            "NerdsaGoogleAuth",
                            "stage=authorizeSuccess exception=null statusCode=none message=No resolution and blank access token"
                        )
                        showError("Google authorization failed: no access token received.")
                    } else {
                        handleAccessToken(token)
                    }
                }
            }
            .addOnFailureListener { err ->
                val code = logAuthFailure("authorize", err)
                if (isCancelStatus(code)) {
                    showError("Google sign-in cancelled. Continuing offline.")
                } else {
                    val codePart = if (code != null) " (code $code)" else ""
                    showError("Google sign-in failed$codePart. Check Logcat tag NerdsaGoogleAuth.")
                }
            }
    }

    return GoogleBackupFlowState(
        isBusy = isBusy,
        statusMessage = statusMessage,
        isError = isError,
        pendingConflict = pendingConflict,
        startSignIn = { launchAuthorize(backUpOnly = false) },
        backUpNow = { launchAuthorize(backUpOnly = true) },
        chooseKeepCloud = {
            val conflict = pendingConflict ?: return@GoogleBackupFlowState
            pendingConflict = null
            isBusy = true
            scope.launch {
                BackupManager.restoreBackupIntoLocal(app, conflict.remoteBackup)
                app.preferences.setGoogleBackupConnected(true)
                app.preferences.setGoogleBackupState(conflict.remoteFileId, System.currentTimeMillis())
                BackupManager.scheduleAutoBackup(context)
                showSuccess("Restored cloud backup to this device.")
                onRestoredFromCloud()
            }
        },
        chooseKeepLocal = {
            val conflict = pendingConflict ?: return@GoogleBackupFlowState
            pendingConflict = null
            isBusy = true
            scope.launch {
                BackupManager.uploadLocalNow(app, conflict.accessToken, existingFileId = conflict.remoteFileId)
                    .onSuccess {
                        BackupManager.scheduleAutoBackup(context)
                        showSuccess("Kept this device's data and updated cloud backup.")
                        onConnectedNoRestore()
                    }
                    .onFailure { err ->
                        showError(err.message ?: "Upload failed. Your local data is safe.")
                    }
            }
        },
        dismissConflict = { pendingConflict = null },
        clearMessage = { statusMessage = null }
    )
}

@Composable
fun BackupConflictDialog(
    conflict: GoogleBackupPendingConflict,
    onKeepCloud: () -> Unit,
    onKeepLocal: () -> Unit,
    onCancel: () -> Unit
) {
    val cloudSolved = conflict.remoteBackup.problemProgress.count { it.solved }
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = NerpySurface,
        title = { Text("Choose backup to keep", color = NerpyTextPrimary) },
        text = {
            Text(
                text = "Both this device and your Google Drive backup have saved data (cloud backup has $cloudSolved solved problems). Which one would you like to keep?",
                color = NerpyTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onKeepCloud) {
                Text("Keep Cloud", color = NerpyPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onKeepLocal) {
                Text("Keep This Device", color = NerpyCoral, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
