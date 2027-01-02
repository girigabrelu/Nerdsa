package com.nerpy.dsa.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.MarkEmailRead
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.tasks.Tasks
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.firebase.AuthValidation
import com.nerpy.dsa.firebase.FirebaseSyncManager
import com.nerpy.dsa.firebase.GoogleCredentialHelper
import com.nerpy.dsa.firebase.GoogleCredentialResult
import com.nerpy.dsa.firebase.NerdsaBackup
import com.nerpy.dsa.firebase.RegistrationFormErrors
import com.nerpy.dsa.firebase.SyncDecision
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Calendar

data class PendingSyncConflict(
    val uid: String,
    val remoteBackup: NerdsaBackup
)

@Composable
fun SyncConflictDialog(
    conflict: PendingSyncConflict,
    onKeepCloud: () -> Unit,
    onKeepLocal: () -> Unit,
    onDismiss: () -> Unit
) {
    val cloudSolved = conflict.remoteBackup.problemProgress.count { it.solved }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NerpySurface,
        title = { Text("Choose progress to keep", color = NerpyTextPrimary) },
        text = {
            Text(
                text = "Both this device and your cloud account have saved progress (cloud has $cloudSolved solved problems). Which one would you like to keep? Nothing will be silently overwritten.",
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

@Composable
private fun AuthCardContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NerpyBg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(NerpySurface)
                .border(1.dp, NerpyBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NerpyPrimary,
    unfocusedBorderColor = NerpyBorder,
    focusedLabelColor = NerpyPrimary
)

@Composable
fun LoginScreen(
    onAuthenticatedHome: () -> Unit,
    onNeedsEmailVerification: () -> Unit,
    onNeedsGoogleProfile: () -> Unit,
    onCreateAccount: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var pendingConflict by remember { mutableStateOf<PendingSyncConflict?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    suspend fun completePostAuthSync(uid: String, isGoogle: Boolean) {
        val remoteRes = FirebaseSyncManager.fetchRemoteBackup(uid)
        val remoteBackup = remoteRes.getOrElse { err ->
            errorMessage = FirebaseSyncManager.formatAuthError(err)
            isBusy = false
            return
        }
        val remoteHasData = remoteBackup?.hasMeaningfulData() == true
        val localHasData = FirebaseSyncManager.localHasData(app)
        val decision = AuthValidation.decideSyncAction(localHasData, remoteHasData)

        when (decision) {
            SyncDecision.RESTORE_CLOUD -> {
                FirebaseSyncManager.restoreBackupIntoLocal(app, remoteBackup!!)
                app.preferences.setAuthMode("firebase")
                FirebaseSyncManager.scheduleAutoSync(context)
                isBusy = false
                if (isGoogle && !remoteBackup.settings.profileCompleted) {
                    onNeedsGoogleProfile()
                } else {
                    onAuthenticatedHome()
                }
            }
            SyncDecision.ASK_USER_CONFLICT -> {
                isBusy = false
                pendingConflict = PendingSyncConflict(uid = uid, remoteBackup = remoteBackup!!)
            }
            SyncDecision.UPLOAD_LOCAL -> {
                app.preferences.setAuthMode("firebase")
                val prefs = app.preferences.getSnapshot()
                if (isGoogle && !prefs.profileCompleted && (remoteBackup?.settings?.profileCompleted != true)) {
                    isBusy = false
                    onNeedsGoogleProfile()
                } else {
                    FirebaseSyncManager.pushLocalToFirestore(app, uid)
                    FirebaseSyncManager.scheduleAutoSync(context)
                    isBusy = false
                    onAuthenticatedHome()
                }
            }
        }
    }

    pendingConflict?.let { conflict ->
        SyncConflictDialog(
            conflict = conflict,
            onKeepCloud = {
                pendingConflict = null
                isBusy = true
                scope.launch {
                    FirebaseSyncManager.restoreBackupIntoLocal(app, conflict.remoteBackup)
                    app.preferences.setAuthMode("firebase")
                    FirebaseSyncManager.scheduleAutoSync(context)
                    isBusy = false
                    onAuthenticatedHome()
                }
            },
            onKeepLocal = {
                pendingConflict = null
                isBusy = true
                scope.launch {
                    FirebaseSyncManager.pushLocalToFirestore(app, conflict.uid)
                    app.preferences.setAuthMode("firebase")
                    FirebaseSyncManager.scheduleAutoSync(context)
                    isBusy = false
                    onAuthenticatedHome()
                }
            },
            onDismiss = { pendingConflict = null }
        )
    }

    if (showForgotDialog) {
        var resetEmail by remember { mutableStateOf(email) }
        var resetError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = NerpySurface,
            title = { Text("Reset password", color = NerpyTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter your account email and we will send a password reset link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NerpyTextSecondary
                    )
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it; resetError = null },
                        label = { Text("Email") },
                        singleLine = true,
                        isError = resetError != null,
                        supportingText = resetError?.let { msg -> { Text(msg, color = NerpyCoral) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val err = AuthValidation.validateEmail(resetEmail)
                        if (err != null) {
                            resetError = err
                            return@TextButton
                        }
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                runCatching {
                                    Tasks.await(FirebaseSyncManager.auth.sendPasswordResetEmail(resetEmail.trim()))
                                }
                            }
                            res.onSuccess {
                                showForgotDialog = false
                                errorMessage = null
                                infoMessage = "Password reset email sent to ${resetEmail.trim()}."
                            }.onFailure { e ->
                                resetError = FirebaseSyncManager.formatAuthError(e)
                            }
                        }
                    }
                ) {
                    Text("Send link", color = NerpyPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Cancel", color = NerpyTextSecondary)
                }
            }
        )
    }

    AuthCardContainer {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NerpyPrimarySoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Code, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(30.dp))
        }
        Text("Welcome to Nerdsa", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(
            "Sign in to sync your DSA progress across devices, or continue offline as a guest.",
            style = MaterialTheme.typography.bodySmall,
            color = NerpyTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showForgotDialog = true }) {
                Text("Forgot password?", color = NerpyPrimary, style = MaterialTheme.typography.labelLarge)
            }
        }

        errorMessage?.let { msg ->
            Text(msg, color = NerpyCoral, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
        infoMessage?.let { msg ->
            Text(msg, color = NerpyMint, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }

        Button(
            onClick = {
                val emailErr = AuthValidation.validateEmail(email)
                val pwErr = AuthValidation.validatePassword(password)
                if (emailErr != null || pwErr != null) {
                    errorMessage = emailErr ?: pwErr
                    return@Button
                }
                isBusy = true
                errorMessage = null
                infoMessage = null
                scope.launch {
                    val signInRes = withContext(Dispatchers.IO) {
                        runCatching {
                            Tasks.await(FirebaseSyncManager.auth.signInWithEmailAndPassword(email.trim(), password))
                        }
                    }
                    signInRes.onSuccess { authRes ->
                        val user = authRes.user
                        if (user == null) {
                            errorMessage = "Sign-in returned no user."
                            isBusy = false
                        } else if (!user.isEmailVerified) {
                            isBusy = false
                            onNeedsEmailVerification()
                        } else {
                            completePostAuthSync(user.uid, isGoogle = false)
                        }
                    }.onFailure { err ->
                        errorMessage = FirebaseSyncManager.formatAuthError(err)
                        isBusy = false
                    }
                }
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text("Login", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }

        HorizontalDivider(color = NerpyBorder)

        OutlinedButton(
            onClick = {
                isBusy = true
                errorMessage = null
                infoMessage = null
                scope.launch {
                    when (val credRes = GoogleCredentialHelper.getGoogleCredential(context)) {
                        is GoogleCredentialResult.Cancelled -> {
                            infoMessage = credRes.message
                            isBusy = false
                        }
                        is GoogleCredentialResult.Failure -> {
                            errorMessage = credRes.message
                            isBusy = false
                        }
                        is GoogleCredentialResult.Success -> {
                            val signInRes = withContext(Dispatchers.IO) {
                                runCatching {
                                    Tasks.await(FirebaseSyncManager.auth.signInWithCredential(credRes.credential))
                                }
                            }
                            signInRes.onSuccess { res ->
                                val user = res.user
                                if (user == null) {
                                    errorMessage = "Google sign-in returned no user."
                                    isBusy = false
                                } else {
                                    if (!credRes.displayName.isNullOrBlank() && app.preferences.getSnapshot().userName.isBlank()) {
                                        app.preferences.setUserName(credRes.displayName)
                                    }
                                    completePostAuthSync(user.uid, isGoogle = true)
                                }
                            }.onFailure { err ->
                                errorMessage = FirebaseSyncManager.formatAuthError(err)
                                isBusy = false
                            }
                        }
                    }
                }
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = SolidColor(NerpyBorder))
        ) {
            Text("Continue with Google", color = NerpyTextPrimary, style = MaterialTheme.typography.labelLarge)
        }

        TextButton(onClick = onCreateAccount, enabled = !isBusy) {
            Text("Create account", color = NerpyPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
        }

        TextButton(
            onClick = {
                scope.launch {
                    app.preferences.setAuthMode("guest")
                    app.preferences.ensureJoinedDateInitialized()
                    app.preferences.setOnboardingCompleted(true)
                    onContinueAsGuest()
                }
            },
            enabled = !isBusy
        ) {
            Text("Continue as guest", color = NerpyTextSecondary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountScreen(
    onBack: () -> Unit,
    onNeedsEmailVerification: () -> Unit,
    onNeedsGoogleProfile: () -> Unit,
    onAuthenticatedHome: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf(RegistrationFormErrors()) }
    var generalError by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        cal.add(Calendar.YEAR, -18)
        DatePickerDialog(
            context,
            { _, year, month, day ->
                dob = "%04d-%02d-%02d".format(year, month + 1, day)
                errors = errors.copy(dob = null)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text("Create account", style = MaterialTheme.typography.titleLarge) },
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errors = errors.copy(name = null) },
                label = { Text("Full Name *") },
                singleLine = true,
                isError = errors.name != null,
                supportingText = errors.name?.let { msg -> { Text(msg, color = NerpyCoral) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it; errors = errors.copy(dob = null) },
                label = { Text("Date of Birth (YYYY-MM-DD) *") },
                singleLine = true,
                isError = errors.dob != null,
                supportingText = errors.dob?.let { msg -> { Text(msg, color = NerpyCoral) } },
                trailingIcon = {
                    IconButton(onClick = openDatePicker) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date", tint = NerpyPrimary)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = college,
                onValueChange = { college = it; errors = errors.copy(college = null) },
                label = { Text("College Name *") },
                singleLine = true,
                isError = errors.college != null,
                supportingText = errors.college?.let { msg -> { Text(msg, color = NerpyCoral) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = branch,
                onValueChange = { branch = it; errors = errors.copy(branch = null) },
                label = { Text("Branch *") },
                singleLine = true,
                isError = errors.branch != null,
                supportingText = errors.branch?.let { msg -> { Text(msg, color = NerpyCoral) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errors = errors.copy(email = null) },
                label = { Text("Email *") },
                singleLine = true,
                isError = errors.email != null,
                supportingText = errors.email?.let { msg -> { Text(msg, color = NerpyCoral) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errors = errors.copy(password = null) },
                label = { Text("Password *") },
                singleLine = true,
                isError = errors.password != null,
                supportingText = errors.password?.let { msg -> { Text(msg, color = NerpyCoral) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; errors = errors.copy(confirmPassword = null) },
                label = { Text("Confirm Password *") },
                singleLine = true,
                isError = errors.confirmPassword != null,
                supportingText = errors.confirmPassword?.let { msg -> { Text(msg, color = NerpyCoral) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                colors = fieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            generalError?.let { msg ->
                Text(msg, color = NerpyCoral, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val result = AuthValidation.validateRegistration(
                        name = name,
                        dob = dob,
                        college = college,
                        branch = branch,
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword
                    )
                    errors = result
                    if (!result.isValid) return@Button
                    isBusy = true
                    generalError = null
                    scope.launch {
                        val createRes = withContext(Dispatchers.IO) {
                            runCatching {
                                Tasks.await(
                                    FirebaseSyncManager.auth.createUserWithEmailAndPassword(email.trim(), password)
                                )
                            }
                        }
                        createRes.onSuccess { authRes ->
                            val user = authRes.user
                            if (user == null) {
                                generalError = "Account creation returned no user."
                                isBusy = false
                                return@onSuccess
                            }
                            app.preferences.setStudentProfile(name, dob, college, branch, markCompleted = true)
                            app.preferences.setAuthMode("firebase")
                            withContext(Dispatchers.IO) {
                                runCatching { Tasks.await(user.sendEmailVerification()) }
                            }
                            isBusy = false
                            onNeedsEmailVerification()
                        }.onFailure { err ->
                            generalError = FirebaseSyncManager.formatAuthError(err)
                            isBusy = false
                        }
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Create account", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }

            OutlinedButton(
                onClick = {
                    isBusy = true
                    generalError = null
                    scope.launch {
                        when (val credRes = GoogleCredentialHelper.getGoogleCredential(context)) {
                            is GoogleCredentialResult.Cancelled -> {
                                generalError = credRes.message
                                isBusy = false
                            }
                            is GoogleCredentialResult.Failure -> {
                                generalError = credRes.message
                                isBusy = false
                            }
                            is GoogleCredentialResult.Success -> {
                                val signInRes = withContext(Dispatchers.IO) {
                                    runCatching {
                                        Tasks.await(FirebaseSyncManager.auth.signInWithCredential(credRes.credential))
                                    }
                                }
                                signInRes.onSuccess { res ->
                                    val user = res.user ?: return@onSuccess
                                    app.preferences.setAuthMode("firebase")
                                    val remote = FirebaseSyncManager.fetchRemoteBackup(user.uid).getOrNull()
                                    if (remote != null && remote.settings.profileCompleted) {
                                        FirebaseSyncManager.restoreBackupIntoLocal(app, remote)
                                        isBusy = false
                                        onAuthenticatedHome()
                                    } else {
                                        if (!credRes.displayName.isNullOrBlank()) {
                                            app.preferences.setUserName(credRes.displayName)
                                        }
                                        isBusy = false
                                        onNeedsGoogleProfile()
                                    }
                                }.onFailure { err ->
                                    generalError = FirebaseSyncManager.formatAuthError(err)
                                    isBusy = false
                                }
                            }
                        }
                    }
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = SolidColor(NerpyBorder))
            ) {
                Text("Continue with Google", color = NerpyTextPrimary, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CompleteGoogleProfileScreen(
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf(RegistrationFormErrors()) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val snap = app.preferences.getSnapshot()
        if (name.isBlank() && snap.userName.isNotBlank()) name = snap.userName
        if (dob.isBlank() && snap.userDob.isNotBlank()) dob = snap.userDob
        if (college.isBlank() && snap.userCollege.isNotBlank()) college = snap.userCollege
        if (branch.isBlank() && snap.userBranch.isNotBlank()) branch = snap.userBranch
    }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        cal.add(Calendar.YEAR, -18)
        DatePickerDialog(
            context,
            { _, year, month, day ->
                dob = "%04d-%02d-%02d".format(year, month + 1, day)
                errors = errors.copy(dob = null)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AuthCardContainer {
        Text("Complete Your Profile", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            "Tell us a few details once to finish setting up your Nerdsa account.",
            style = MaterialTheme.typography.bodySmall,
            color = NerpyTextSecondary,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errors = errors.copy(name = null) },
            label = { Text("Full Name *") },
            singleLine = true,
            isError = errors.name != null,
            supportingText = errors.name?.let { msg -> { Text(msg, color = NerpyCoral) } },
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = dob,
            onValueChange = { dob = it; errors = errors.copy(dob = null) },
            label = { Text("Date of Birth (YYYY-MM-DD) *") },
            singleLine = true,
            isError = errors.dob != null,
            supportingText = errors.dob?.let { msg -> { Text(msg, color = NerpyCoral) } },
            trailingIcon = {
                IconButton(onClick = openDatePicker) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick date", tint = NerpyPrimary)
                }
            },
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = college,
            onValueChange = { college = it; errors = errors.copy(college = null) },
            label = { Text("College Name *") },
            singleLine = true,
            isError = errors.college != null,
            supportingText = errors.college?.let { msg -> { Text(msg, color = NerpyCoral) } },
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = branch,
            onValueChange = { branch = it; errors = errors.copy(branch = null) },
            label = { Text("Branch *") },
            singleLine = true,
            isError = errors.branch != null,
            supportingText = errors.branch?.let { msg -> { Text(msg, color = NerpyCoral) } },
            colors = fieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        errorMsg?.let { Text(it, color = NerpyCoral, style = MaterialTheme.typography.bodySmall) }

        Button(
            onClick = {
                val res = AuthValidation.validateProfileCompletion(name, dob, college, branch)
                errors = res
                if (!res.isValid) return@Button
                isBusy = true
                scope.launch {
                    app.preferences.setStudentProfile(name, dob, college, branch, markCompleted = true)
                    val uid = FirebaseSyncManager.auth.currentUser?.uid
                    if (uid != null) {
                        FirebaseSyncManager.pushLocalToFirestore(app, uid)
                        FirebaseSyncManager.scheduleAutoSync(context)
                    }
                    isBusy = false
                    onComplete()
                }
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text("Save & Continue", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
fun VerifyEmailScreen(
    onVerified: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()
    val email = FirebaseSyncManager.auth.currentUser?.email.orEmpty()

    var isBusy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    AuthCardContainer {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(NerpyPrimarySoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(34.dp))
        }
        Text("Verify your email", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            "We sent a verification link to $email. Please verify your email address before continuing.",
            style = MaterialTheme.typography.bodyMedium,
            color = NerpyTextSecondary,
            textAlign = TextAlign.Center
        )

        statusMessage?.let { msg ->
            Text(
                msg,
                color = if (isError) NerpyCoral else NerpyMint,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = {
                isBusy = true
                statusMessage = null
                scope.launch {
                    val user = FirebaseSyncManager.auth.currentUser
                    if (user == null) {
                        isBusy = false
                        onLoggedOut()
                        return@launch
                    }
                    val reloadRes = withContext(Dispatchers.IO) {
                        runCatching { Tasks.await(user.reload()) }
                    }
                    reloadRes.onSuccess {
                        val fresh = FirebaseSyncManager.auth.currentUser
                        if (fresh?.isEmailVerified == true) {
                            FirebaseSyncManager.pushLocalToFirestore(app, fresh.uid)
                            FirebaseSyncManager.scheduleAutoSync(context)
                            isBusy = false
                            onVerified()
                        } else {
                            isError = true
                            statusMessage = "Email not verified yet. Please click the link in your inbox and try again."
                            isBusy = false
                        }
                    }.onFailure { err ->
                        isError = true
                        statusMessage = FirebaseSyncManager.formatAuthError(err)
                        isBusy = false
                    }
                }
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
        ) {
            if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            } else {
                Text("I've verified", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        }

        OutlinedButton(
            onClick = {
                val user = FirebaseSyncManager.auth.currentUser ?: return@OutlinedButton
                isBusy = true
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching { Tasks.await(user.sendEmailVerification()) }
                    }
                    res.onSuccess {
                        isError = false
                        statusMessage = "Verification email resent to $email."
                    }.onFailure { err ->
                        isError = true
                        statusMessage = FirebaseSyncManager.formatAuthError(err)
                    }
                    isBusy = false
                }
            },
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(brush = SolidColor(NerpyBorder))
        ) {
            Icon(Icons.Rounded.Email, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Resend email", color = NerpyPrimary, style = MaterialTheme.typography.labelLarge)
        }

        TextButton(
            onClick = {
                FirebaseSyncManager.auth.signOut()
                FirebaseSyncManager.cancelAutoSync(context)
                scope.launch {
                    app.preferences.setAuthMode("guest")
                    onLoggedOut()
                }
            },
            enabled = !isBusy
        ) {
            Text("Log out", color = NerpyTextSecondary, style = MaterialTheme.typography.labelLarge)
        }
    }
}
