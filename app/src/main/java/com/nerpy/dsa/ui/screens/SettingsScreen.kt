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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nerpy.dsa.BuildConfig
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.backup.BackupManager
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.UserPreferences
import com.nerpy.dsa.reminder.ReminderScheduler
import com.nerpy.dsa.ui.components.BackupConflictDialog
import com.nerpy.dsa.ui.components.rememberGoogleBackupFlow
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()
    val prefs by app.preferences.userPreferencesFlow.collectAsState(initial = UserPreferences())

    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    val backupFlow = rememberGoogleBackupFlow()
    backupFlow.pendingConflict?.let { conflict ->
        BackupConflictDialog(
            conflict = conflict,
            onKeepCloud = backupFlow.chooseKeepCloud,
            onKeepLocal = backupFlow.chooseKeepLocal,
            onCancel = backupFlow.dismissConflict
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

            SettingsSectionLabel("GOOGLE BACKUP")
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
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (prefs.googleBackupConnected) NerpyMint else NerpyPrimary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (prefs.googleBackupConnected) "Google Drive Connected" else "Backup & Restore",
                                style = MaterialTheme.typography.titleSmall,
                                color = NerpyTextPrimary
                            )
                            val subtitle = if (prefs.googleBackupConnected) {
                                if (prefs.lastBackupAtMs > 0L) {
                                    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                                    "Last backup: ${fmt.format(Date(prefs.lastBackupAtMs))}"
                                } else {
                                    "Auto-backup scheduled when online"
                                }
                            } else {
                                "Optional backup in your private Drive app data folder"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NerpyTextSecondary
                            )
                        }
                    }

                    if (!prefs.googleBackupConnected) {
                        OutlinedButton(
                            onClick = backupFlow.startSignIn,
                            enabled = !backupFlow.isBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                            )
                        ) {
                            if (backupFlow.isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.height(16.dp).width(16.dp),
                                    strokeWidth = 2.dp,
                                    color = NerpyPrimary
                                )
                            } else {
                                Text(
                                    text = "Continue with Google",
                                    color = NerpyPrimary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = backupFlow.backUpNow,
                                enabled = !backupFlow.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                                )
                            ) {
                                if (backupFlow.isBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(15.dp).width(15.dp),
                                        strokeWidth = 2.dp,
                                        color = NerpyPrimary
                                    )
                                } else {
                                    Text(
                                        text = "Back up now",
                                        color = NerpyPrimary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        BackupManager.disconnect(app)
                                        backupFlow.clearMessage()
                                    }
                                },
                                enabled = !backupFlow.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyCoral.copy(alpha = 0.5f))
                                )
                            ) {
                                Text(
                                    text = "Disconnect",
                                    color = NerpyCoral,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    backupFlow.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (backupFlow.isError) NerpyCoral else NerpyMint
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
