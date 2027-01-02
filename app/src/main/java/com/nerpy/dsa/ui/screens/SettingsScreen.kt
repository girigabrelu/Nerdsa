package com.nerpy.dsa.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.nerpy.dsa.BuildConfig
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.UserPreferences
import com.nerpy.dsa.firebase.AuthValidation
import com.nerpy.dsa.firebase.BackupJsonCodec
import com.nerpy.dsa.firebase.FirebaseSyncManager
import com.nerpy.dsa.firebase.GoogleCredentialHelper
import com.nerpy.dsa.firebase.GoogleCredentialResult
import com.nerpy.dsa.firebase.SyncDecision
import com.nerpy.dsa.reminder.ReminderScheduler
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()
    val prefs by app.preferences.userPreferencesFlow.collectAsState(initial = UserPreferences())

    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    var currentUserEmail by remember { mutableStateOf(FirebaseSyncManager.auth.currentUser?.email) }
    var isSignedIn by remember { mutableStateOf(FirebaseSyncManager.auth.currentUser != null) }
    var accountBusy by remember { mutableStateOf(false) }
    var accountStatus by remember { mutableStateOf<String?>(null) }
    var accountError by remember { mutableStateOf(false) }
    var pendingConflict by remember { mutableStateOf<PendingSyncConflict?>(null) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var linkEmail by remember { mutableStateOf("") }
    var linkPassword by remember { mutableStateOf("") }
    var linkDialogError by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun refreshAuthState() {
        val u = FirebaseSyncManager.auth.currentUser
        isSignedIn = u != null
        currentUserEmail = u?.email
    }

    suspend fun handlePostLinkOrSignIn(uid: String) {
        val remoteResult = FirebaseSyncManager.fetchRemoteBackup(uid)
        val remote = remoteResult.getOrNull()
        val hasLocal = FirebaseSyncManager.localHasData(app)
        when (AuthValidation.decideSyncAction(localHasData = hasLocal, remoteHasData = remote != null)) {
            SyncDecision.ASK_USER_CONFLICT -> {
                if (remote != null) {
                    pendingConflict = PendingSyncConflict(uid = uid, remoteBackup = remote)
                }
            }
            SyncDecision.RESTORE_CLOUD -> {
                if (remote != null) {
                    FirebaseSyncManager.restoreBackupIntoLocal(app, remote)
                    app.preferences.setAuthMode("firebase")
                    app.preferences.setOnboardingCompleted(true)
                    accountStatus = "Restored your progress from the cloud."
                    accountError = false
                }
            }
            SyncDecision.UPLOAD_LOCAL -> {
                val pushRes = FirebaseSyncManager.pushLocalToFirestore(app, uid)
                app.preferences.setAuthMode("firebase")
                app.preferences.setOnboardingCompleted(true)
                if (pushRes.isSuccess) {
                    accountStatus = "Account linked and progress synced."
                    accountError = false
                } else {
                    accountStatus = pushRes.exceptionOrNull()?.let { FirebaseSyncManager.formatAuthError(it) }
                        ?: "Synced locally; will retry when online."
                    accountError = true
                }
            }
        }
        refreshAuthState()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            accountBusy = true
            runCatching {
                val backup = FirebaseSyncManager.exportLocalBackup(app)
                val json = BackupJsonCodec.encode(backup)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }
            }.onSuccess {
                accountStatus = "Backup exported successfully."
                accountError = false
            }.onFailure { err ->
                accountStatus = err.message ?: "Export failed."
                accountError = true
            }
            accountBusy = false
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            accountBusy = true
            runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readBytes().toString(Charsets.UTF_8)
                    } ?: error("Unable to read selected file.")
                }
                val backup = BackupJsonCodec.decode(json).getOrThrow()
                FirebaseSyncManager.restoreBackupIntoLocal(app, backup)
                val uid = FirebaseSyncManager.auth.currentUser?.uid
                if (uid != null) {
                    FirebaseSyncManager.scheduleAutoSync(app)
                }
            }.onSuccess {
                accountStatus = "Backup imported successfully."
                accountError = false
            }.onFailure { err ->
                accountStatus = err.message ?: "Import failed."
                accountError = true
            }
            accountBusy = false
        }
    }

    pendingConflict?.let { conflict ->
        SyncConflictDialog(
            conflict = conflict,
            onKeepCloud = {
                scope.launch {
                    accountBusy = true
                    FirebaseSyncManager.restoreBackupIntoLocal(app, conflict.remoteBackup)
                    app.preferences.setAuthMode("firebase")
                    app.preferences.setOnboardingCompleted(true)
                    pendingConflict = null
                    accountStatus = "Kept cloud progress."
                    accountError = false
                    accountBusy = false
                    refreshAuthState()
                }
            },
            onKeepLocal = {
                scope.launch {
                    accountBusy = true
                    val pushRes = FirebaseSyncManager.pushLocalToFirestore(app, conflict.uid)
                    app.preferences.setAuthMode("firebase")
                    app.preferences.setOnboardingCompleted(true)
                    pendingConflict = null
                    if (pushRes.isSuccess) {
                        accountStatus = "Kept local progress and updated cloud."
                        accountError = false
                    } else {
                        accountStatus = pushRes.exceptionOrNull()?.let { FirebaseSyncManager.formatAuthError(it) }
                            ?: "Kept local progress; sync will retry online."
                        accountError = true
                    }
                    accountBusy = false
                    refreshAuthState()
                }
            },
            onDismiss = { pendingConflict = null }
        )
    }

    fun checkNotificationsAllowed(): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    var osNotificationsGranted by remember { mutableStateOf(checkNotificationsAllowed()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        osNotificationsGranted = checkNotificationsAllowed()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        osNotificationsGranted = checkNotificationsAllowed()
        scope.launch {
            if (granted) {
                app.preferences.setNotificationsEnabled(true)
                app.preferences.setReminderEnabled(true)
                val practicedToday = runCatching {
                    com.nerpy.dsa.data.PreferencesStore.hasPracticedToday(
                        app.database.appDao().getActiveDatesDescOnce()
                    )
                }.getOrDefault(false)
                ReminderScheduler.scheduleDaily(
                    context = context,
                    hour = prefs.reminderHour,
                    minute = prefs.reminderMinute,
                    skipToday = practicedToday
                )
            } else {
                app.preferences.setReminderEnabled(false)
                ReminderScheduler.cancel(context)
            }
        }
    }

    val openTimePicker = {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                scope.launch {
                    app.preferences.setReminderTime(hour, minute)
                    if (prefs.reminderEnabled && prefs.notificationsEnabled) {
                        val practicedToday = runCatching {
                            com.nerpy.dsa.data.PreferencesStore.hasPracticedToday(
                                app.database.appDao().getActiveDatesDescOnce()
                            )
                        }.getOrDefault(false)
                        ReminderScheduler.scheduleDaily(
                            context = context,
                            hour = hour,
                            minute = minute,
                            skipToday = practicedToday
                        )
                    }
                }
            },
            prefs.reminderHour,
            prefs.reminderMinute,
            false
        ).show()
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = NerpySurface,
            title = { Text("Edit your name", color = NerpyTextPrimary) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = {
                        if (it.length <= 32) {
                            draftName = it
                            nameError = false
                        }
                    },
                    label = { Text("Your name") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Please enter at least 2 letters.", color = NerpyCoral) }
                    } else null
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (GreetingHelper.isValidUserName(draftName)) {
                            scope.launch {
                                app.preferences.setUserName(draftName.trim())
                                showNameDialog = false
                            }
                        } else {
                            nameError = true
                        }
                    }
                ) {
                    Text("Save", color = NerpyPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel", color = NerpyTextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NerpyBg,
                    titleContentColor = NerpyTextPrimary,
                    navigationIconContentColor = NerpyTextPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionLabel("PROFILE")
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            draftName = prefs.userName
                            nameError = false
                            showNameDialog = true
                        }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Display Name",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = prefs.userName.ifBlank { "Not set" },
                            style = MaterialTheme.typography.titleMedium,
                            color = NerpyTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit name", tint = NerpyPrimary)
                }
            }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { if (!accountBusy) showLinkDialog = false },
            containerColor = NerpySurface,
            title = { Text("Link Account", color = NerpyTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Keep all your local progress and sync it to your account. If the account already exists, we will ask which progress to keep.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NerpyTextSecondary
                    )
                    OutlinedTextField(
                        value = linkEmail,
                        onValueChange = { linkEmail = it; linkDialogError = null },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkPassword,
                        onValueChange = { linkPassword = it; linkDialogError = null },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    linkDialogError?.let { err ->
                        Text(err, color = NerpyCoral, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                accountBusy = true
                                linkDialogError = null
                                when (val res = GoogleCredentialHelper.getGoogleCredential(context)) {
                                    is GoogleCredentialResult.Success -> {
                                        val auth = FirebaseSyncManager.auth
                                        val existing = auth.currentUser
                                        runCatching {
                                            withContext(Dispatchers.IO) {
                                                if (existing != null) {
                                                    try {
                                                        Tasks.await(existing.linkWithCredential(res.credential)).user
                                                    } catch (_: FirebaseAuthUserCollisionException) {
                                                        Tasks.await(auth.signInWithCredential(res.credential)).user
                                                    }
                                                } else {
                                                    Tasks.await(auth.signInWithCredential(res.credential)).user
                                                }
                                            }
                                        }.onSuccess { user ->
                                            showLinkDialog = false
                                            if (user != null) {
                                                handlePostLinkOrSignIn(user.uid)
                                            }
                                        }.onFailure { err ->
                                            linkDialogError = FirebaseSyncManager.formatAuthError(err)
                                        }
                                    }
                                    is GoogleCredentialResult.Cancelled -> {
                                        linkDialogError = res.message
                                    }
                                    is GoogleCredentialResult.Failure -> {
                                        linkDialogError = res.message
                                    }
                                }
                                accountBusy = false
                            }
                        },
                        enabled = !accountBusy,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                        )
                    ) {
                        Text("Link with Google", color = NerpyPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val emailErr = AuthValidation.validateEmail(linkEmail)
                        val passErr = AuthValidation.validatePassword(linkPassword)
                        if (emailErr != null || passErr != null) {
                            linkDialogError = emailErr ?: passErr
                            return@Button
                        }
                        scope.launch {
                            accountBusy = true
                            linkDialogError = null
                            val email = linkEmail.trim()
                            val password = linkPassword
                            val auth = FirebaseSyncManager.auth
                            val existing = auth.currentUser
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    if (existing != null) {
                                        val cred = EmailAuthProvider.getCredential(email, password)
                                        try {
                                            Tasks.await(existing.linkWithCredential(cred)).user
                                        } catch (_: FirebaseAuthUserCollisionException) {
                                            Tasks.await(auth.signInWithCredential(cred)).user
                                        }
                                    } else {
                                        try {
                                            val created = Tasks.await(auth.createUserWithEmailAndPassword(email, password)).user
                                            created?.let { runCatching { Tasks.await(it.sendEmailVerification()) } }
                                            created
                                        } catch (_: FirebaseAuthUserCollisionException) {
                                            Tasks.await(auth.signInWithEmailAndPassword(email, password)).user
                                        }
                                    }
                                }
                            }.onSuccess { user ->
                                showLinkDialog = false
                                linkPassword = ""
                                if (user != null) {
                                    handlePostLinkOrSignIn(user.uid)
                                }
                            }.onFailure { err ->
                                linkDialogError = FirebaseSyncManager.formatAuthError(err)
                            }
                            accountBusy = false
                        }
                    },
                    enabled = !accountBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                ) {
                    if (accountBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(16.dp).width(16.dp),
                            strokeWidth = 2.dp,
                            color = NerpySurface
                        )
                    } else {
                        Text("Link Email", color = NerpySurface)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLinkDialog = false },
                    enabled = !accountBusy
                ) {
                    Text("Cancel", color = NerpyTextSecondary)
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!accountBusy) showDeleteConfirm = false },
            containerColor = NerpySurface,
            title = { Text("Delete account?", color = NerpyTextPrimary) },
            text = {
                Text(
                    text = "This permanently deletes your cloud data under users/{uid} (including progress, drafts, streaks, and challenge history) and removes your Firebase account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NerpyTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            accountBusy = true
                            showDeleteConfirm = false
                            val result = FirebaseSyncManager.deleteAccountAndFirestoreData(app)
                            accountBusy = false
                            if (result.isSuccess) {
                                refreshAuthState()
                                accountStatus = "Account deleted."
                                accountError = false
                                onLoggedOut()
                            } else {
                                accountStatus = result.exceptionOrNull()?.let { FirebaseSyncManager.formatAuthError(it) }
                                    ?: "Could not delete account."
                                accountError = true
                            }
                        }
                    }
                ) {
                    Text("Delete", color = NerpyCoral, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = NerpyTextSecondary)
                }
            }
        )
    }

    SettingsSectionLabel("ACCOUNT & SYNC")
            SettingsCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.Link,
                            contentDescription = null,
                            tint = if (isSignedIn) NerpyMint else NerpyPrimary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSignedIn) (currentUserEmail ?: "Signed in") else "Guest Mode (Offline)",
                                style = MaterialTheme.typography.titleSmall,
                                color = NerpyTextPrimary
                            )
                            val subtitle = if (isSignedIn) {
                                if (prefs.lastSyncAtMs > 0L) {
                                    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                                    "Last synced: ${fmt.format(Date(prefs.lastSyncAtMs))}"
                                } else {
                                    "Cloud sync active when online"
                                }
                            } else {
                                "Link an account to sync progress across reinstalls"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NerpyTextSecondary
                            )
                        }
                    }

                    if (!isSignedIn) {
                        OutlinedButton(
                            onClick = {
                                linkEmail = ""
                                linkPassword = ""
                                linkDialogError = null
                                showLinkDialog = true
                            },
                            enabled = !accountBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                            )
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = NerpyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Link account",
                                color = NerpyPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val uid = FirebaseSyncManager.auth.currentUser?.uid ?: return@OutlinedButton
                                    scope.launch {
                                        accountBusy = true
                                        val res = FirebaseSyncManager.pushLocalToFirestore(app, uid)
                                        if (res.isSuccess) {
                                            accountStatus = "Synced to cloud."
                                            accountError = false
                                        } else {
                                            accountStatus = res.exceptionOrNull()?.let { FirebaseSyncManager.formatAuthError(it) }
                                                ?: "Sync failed."
                                            accountError = true
                                        }
                                        accountBusy = false
                                    }
                                },
                                enabled = !accountBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                                )
                            ) {
                                if (accountBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(15.dp).width(15.dp),
                                        strokeWidth = 2.dp,
                                        color = NerpyPrimary
                                    )
                                } else {
                                    Text(
                                        text = "Sync now",
                                        color = NerpyPrimary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        FirebaseSyncManager.auth.signOut()
                                        FirebaseSyncManager.cancelAutoSync(app)
                                        app.preferences.setAuthMode("guest")
                                        app.preferences.setLastSyncAtMs(0L)
                                        refreshAuthState()
                                        onLoggedOut()
                                    }
                                },
                                enabled = !accountBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyCoral.copy(alpha = 0.5f))
                                )
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, tint = NerpyCoral)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Logout",
                                    color = NerpyCoral,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            enabled = !accountBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyCoral.copy(alpha = 0.5f))
                            )
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = NerpyCoral)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Delete account",
                                color = NerpyCoral,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    HorizontalDivider(color = NerpyBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                exportLauncher.launch("nerdsa-backup.json")
                            },
                            enabled = !accountBusy,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyBorder)
                            )
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, tint = NerpyTextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Export",
                                color = NerpyTextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            enabled = !accountBusy,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyBorder)
                            )
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = NerpyTextPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Import",
                                color = NerpyTextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    accountStatus?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (accountError) NerpyCoral else NerpyMint
                        )
                    }
                }
            }

            SettingsSectionLabel("REMINDERS & NOTIFICATIONS")
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = NerpyPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Daily Practice Reminder",
                                style = MaterialTheme.typography.titleSmall,
                                color = NerpyTextPrimary
                            )
                            Text(
                                text = "Skipped automatically if you already practiced today",
                                style = MaterialTheme.typography.bodySmall,
                                color = NerpyTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = prefs.reminderEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                val needsPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                if (needsPerm) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    scope.launch {
                                        app.preferences.setReminderEnabled(true)
                                        val practicedToday = runCatching {
                                            com.nerpy.dsa.data.PreferencesStore.hasPracticedToday(
                                                app.database.appDao().getActiveDatesDescOnce()
                                            )
                                        }.getOrDefault(false)
                                        ReminderScheduler.scheduleDaily(
                                            context = context,
                                            hour = prefs.reminderHour,
                                            minute = prefs.reminderMinute,
                                            skipToday = practicedToday
                                        )
                                    }
                                }
                            } else {
                                scope.launch {
                                    app.preferences.setReminderEnabled(false)
                                    ReminderScheduler.cancel(context)
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = NerpyPrimary)
                    )
                }

                HorizontalDivider(color = NerpyBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openTimePicker() }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NerpyPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Reminder Time",
                                style = MaterialTheme.typography.titleSmall,
                                color = NerpyTextPrimary
                            )
                            Text(
                                text = "Reschedules automatically after restart",
                                style = MaterialTheme.typography.bodySmall,
                                color = NerpyTextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "%02d:%02d".format(prefs.reminderHour, prefs.reminderMinute),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NerpyPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                HorizontalDivider(color = NerpyBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notification Permission",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NerpyTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (osNotificationsGranted) "Allowed" else "Not granted",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (osNotificationsGranted) NerpyMint else NerpyCoral,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            SettingsSectionLabel("ABOUT")
            SettingsCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = NerpyTextSecondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Nerdsa",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NerpyTextPrimary
                        )
                        Text(
                            text = "Version: ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                        Text(
                            text = "Master DSA patterns in Python",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                    }
                }

                HorizontalDivider(color = NerpyBorder)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val title = Uri.encode("Bug report: ")
                            val bodyText = buildString {
                                appendLine("**App version:** ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                                appendLine("**Android version:** ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                                appendLine("**Device model:** ${Build.MANUFACTURER} ${Build.MODEL}")
                                appendLine()
                                appendLine("## Steps to reproduce")
                                appendLine("1. ")
                                appendLine("2. ")
                                appendLine("3. ")
                            }
                            val encodedBody = Uri.encode(bodyText)
                            val issueUrl = "https://github.com/girigabrelu/Nerdsa/issues/new?title=$title&body=$encodedBody"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(issueUrl))
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, "No browser app found to open this link.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BugReport, contentDescription = null, tint = NerpyPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Report a bug",
                            style = MaterialTheme.typography.titleSmall,
                            color = NerpyTextPrimary
                        )
                        Text(
                            text = "Open a prefilled issue on GitHub",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NerpyTextSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NerpySurface)
            .border(1.dp, NerpyBorder, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}
