package com.nerpy.dsa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.ui.components.BackupConflictDialog
import com.nerpy.dsa.ui.components.rememberGoogleBackupFlow
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val app = LocalContext.current.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val backupFlow = rememberGoogleBackupFlow(
        onRestoredFromCloud = { onComplete() },
        onConnectedNoRestore = {
            if (GreetingHelper.isValidUserName(name)) {
                scope.launch {
                    app.preferences.setUserName(name.trim(), markOnboardingComplete = true)
                    onComplete()
                }
            }
        }
    )

    backupFlow.pendingConflict?.let { conflict ->
        BackupConflictDialog(
            conflict = conflict,
            onKeepCloud = backupFlow.chooseKeepCloud,
            onKeepLocal = backupFlow.chooseKeepLocal,
            onCancel = backupFlow.dismissConflict
        )
    }

    val submit = {
        if (GreetingHelper.isValidUserName(name)) {
            scope.launch {
                app.preferences.setUserName(name.trim(), markOnboardingComplete = true)
                onComplete()
            }
        } else {
            showError = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NerpyBg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = NerpyPrimary.copy(alpha = 0.08f),
                    spotColor = NerpyPrimary.copy(alpha = 0.08f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(NerpySurface)
                .border(1.dp, NerpyBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NerpyPrimarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = NerpyPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Welcome to Nerdsa",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "What should we call you?",
                color = NerpyTextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= 32) {
                        name = it
                        showError = false
                    }
                },
                label = { Text("Enter your name") },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text("Please enter a valid name (at least 2 letters).", color = NerpyCoral) }
                } else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NerpyPrimary,
                    unfocusedBorderColor = NerpyBorder,
                    focusedLabelColor = NerpyPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { submit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
            ) {
                Text(
                    text = "Continue",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NerpySurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = NerpyBorder)
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = backupFlow.startSignIn,
                enabled = !backupFlow.isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                    brush = SolidColor(NerpyBorder)
                )
            ) {
                if (backupFlow.isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NerpyPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = NerpyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.labelLarge,
                        color = NerpyTextPrimary
                    )
                }
            }

            TextButton(
                onClick = {
                    scope.launch {
                        app.preferences.ensureJoinedDateInitialized()
                        app.preferences.setOnboardingCompleted(true)
                        onComplete()
                    }
                }
            ) {
                Text("Skip", color = NerpyTextSecondary, style = MaterialTheme.typography.labelLarge)
            }

            backupFlow.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    color = if (backupFlow.isError) NerpyCoral else NerpyMint,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Optional Google Drive backup restores progress after reinstall. Guest mode works fully offline.",
                color = NerpyTextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
