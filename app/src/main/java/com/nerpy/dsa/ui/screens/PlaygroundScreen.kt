package com.nerpy.dsa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import com.nerpy.dsa.ui.theme.JetBrainsMonoFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.runner.PythonRunnerClient
import com.nerpy.dsa.ui.components.CodingKeyboardToolbar
import com.nerpy.dsa.ui.components.PythonCodeEditor
import com.nerpy.dsa.ui.navigation.PlaygroundEditorState
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
    runnerClient: PythonRunnerClient,
    editorState: PlaygroundEditorState,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var codeValue by editorState.code
    var stdinText by editorState.stdin
    var result by editorState.result
    var isRunning by remember { mutableStateOf(false) }
    var isEditorFocused by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text("Code Playground", fontWeight = FontWeight.SemiBold) },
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
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // No nested verticalScroll — smooth single-scroll container, zero crash
                PythonCodeEditor(
                    value = codeValue,
                    onValueChange = { codeValue = it },
                    minHeight = 220.dp,
                    onFocusChanged = { focused -> isEditorFocused = focused }
                )

                OutlinedTextField(
                    value = stdinText,
                    onValueChange = { stdinText = it },
                    label = { Text("Standard Input (stdin)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NerpyPrimary,
                        unfocusedBorderColor = NerpyBorder,
                        focusedContainerColor = NerpySurface,
                        unfocusedContainerColor = NerpySurface
                    )
                )

                result?.let { res ->
                    val statusCol = when (res.status) {
                        "OK" -> NerpyMint
                        "Time Limit Exceeded" -> NerpyAmber
                        else -> NerpyCoral
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NerpySurface)
                            .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("OUTPUT · ${res.status}", color = statusCol, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${"%.2f".format(res.runtimeMs)} ms · ${"%.1f".format(res.memoryKb)} KB",
                                color = NerpyTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (res.stdout.isNotEmpty()) {
                            Text(res.stdout, color = NerpyTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.5.sp)
                        }
                        if (res.stderr.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(res.stderr, color = NerpyCoral, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                        }
                        if (res.stdout.isEmpty() && res.stderr.isEmpty()) {
                            Text("(no output)", color = NerpyTextSecondary, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Compact pinned Run button above keyboard/toolbar
            HorizontalDivider(color = NerpyBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NerpySurface)
                    .padding(horizontal = 14.dp, vertical = if (isImeVisible) 6.dp else 10.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isRunning = true
                            result = runnerClient.runPlayground(codeValue.text, stdinText, timeoutMs = 5000L)
                            isRunning = false
                        }
                    },
                    enabled = !isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isImeVisible) 40.dp else 44.dp),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Python", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                    }
                }
            }

            // LeetCode-style coding keyboard toolbar directly ABOVE the Android keyboard
            AnimatedVisibility(visible = isEditorFocused && isImeVisible) {
                CodingKeyboardToolbar(
                    value = codeValue,
                    onValueChange = { codeValue = it }
                )
            }
        }
    }
}
