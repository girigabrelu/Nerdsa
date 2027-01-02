package com.nerpy.dsa.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import com.nerpy.dsa.ui.theme.JetBrainsMonoFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.CodeDraftEntity
import com.nerpy.dsa.data.DailyActivityEntity
import com.nerpy.dsa.data.JudgeVerdict
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.data.ProblemProgressEntity
import com.nerpy.dsa.data.StreakDayEntity
import com.nerpy.dsa.data.SubmissionEntity
import com.nerpy.dsa.reminder.ReminderScheduler
import com.nerpy.dsa.runner.PythonRunnerClient
import com.nerpy.dsa.ui.components.CodingKeyboardToolbar
import com.nerpy.dsa.ui.components.PythonCodeEditor
import com.nerpy.dsa.ui.components.ResultCard
import com.nerpy.dsa.ui.components.TestCasesSection
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyAmberSoft
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nerpy.dsa.ui.theme.difficultyColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProblemScreen(
    problemId: String,
    runnerClient: PythonRunnerClient,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val pair = remember(problemId) { app.repository.getProblem(problemId) }
    val scope = rememberCoroutineScope()

    if (pair == null) {
        Scaffold(containerColor = NerpyBg) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Problem not found.", color = NerpyTextSecondary)
            }
        }
        return
    }

    val (pattern, problem) = pair
    val dao = app.database.appDao()
    val submissions by dao.observeSubmissions(problem.id).collectAsState(initial = emptyList())

    var selectedTab by rememberSaveable(problem.id) { mutableIntStateOf(0) }
    var codeValue by remember(problem.id) {
        mutableStateOf(TextFieldValue(problem.starterCode, TextRange(problem.starterCode.length)))
    }
    var draftLoaded by remember(problem.id) { mutableStateOf(false) }
    var isDirty by remember(problem.id) { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var isEditorFocused by remember { mutableStateOf(false) }
    var hintsRevealed by rememberSaveable(problem.id) { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var lastVerdict by remember(problem.id) { mutableStateOf<JudgeVerdict?>(null) }
    var lastWasSample by remember(problem.id) { mutableStateOf(true) }
    var userTimeInput by rememberSaveable(problem.id) { mutableStateOf("") }
    var userSpaceInput by rememberSaveable(problem.id) { mutableStateOf("") }

    // Detached IO scope so flushing on back press / ON_STOP finishes even if the screen leaves composition
    val persistScope = remember(problem.id) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    // Reset focus flag when leaving the Code tab
    LaunchedEffect(selectedTab) {
        if (selectedTab != 1) isEditorFocused = false
    }

    // Flush current code draft immediately ONLY after initial load completed and user modified code
    val flushDraftNow: () -> Unit = {
        if (draftLoaded && isDirty) {
            val snapshot = codeValue.text
            isDirty = false
            persistScope.launch {
                dao.upsertDraft(CodeDraftEntity(problem.id, snapshot, System.currentTimeMillis()))
            }
        }
    }

    // Load saved code draft once keyed by stable problem.id.
    // Starter code is shown ONLY if no saved draft exists, and never overwrites a saved draft.
    LaunchedEffect(problem.id) {
        app.preferences.setLastProblemId(problem.id)
        val saved = dao.getDraft(problem.id)
        if (saved != null) {
            codeValue = TextFieldValue(saved.code, TextRange(saved.code.length))
        }
        draftLoaded = true
    }

    // Auto-save code draft with short debounce while typing (never writes starter code before editing)
    LaunchedEffect(codeValue.text, draftLoaded, isDirty) {
        if (!draftLoaded || !isDirty) return@LaunchedEffect
        delay(450)
        val snapshot = codeValue.text
        isDirty = false
        dao.upsertDraft(CodeDraftEntity(problem.id, snapshot, System.currentTimeMillis()))
    }

    // Save immediately when app goes to background
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        flushDraftNow()
    }

    // Save immediately on system back press
    BackHandler {
        flushDraftNow()
        onBack()
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = NerpySurface,
            title = { Text("Reset code?", color = NerpyTextPrimary) },
            text = {
                Text(
                    "This will replace your saved code for this problem with the starter code.",
                    color = NerpyTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        val starter = problem.starterCode
                        codeValue = TextFieldValue(starter, TextRange(starter.length))
                        isDirty = false
                        persistScope.launch {
                            dao.upsertDraft(CodeDraftEntity(problem.id, starter, System.currentTimeMillis()))
                        }
                    }
                ) {
                    Text("Reset", color = NerpyCoral, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = NerpyTextSecondary)
                }
            }
        )
    }

    val executeCode = { sampleOnly: Boolean ->
        // Save immediately on Run or Submit so latest edits are never lost
        flushDraftNow()
        scope.launch {
            isRunning = true
            selectedTab = 1
            val specJson = app.repository.encodeProblemSpec(problem)
            val verdict = runnerClient.judge(
                code = codeValue.text,
                specJson = specJson,
                sampleOnly = sampleOnly,
                timeoutMs = problem.timeLimitMs
            )
            lastVerdict = verdict
            lastWasSample = sampleOnly
            isRunning = false

            if (!sampleOnly) {
                val now = System.currentTimeMillis()
                dao.insertSubmission(
                    SubmissionEntity(
                        problemId = problem.id,
                        patternId = pattern.id,
                        status = verdict.status,
                        passed = verdict.passed,
                        total = verdict.total,
                        runtimeMs = verdict.runtimeMs,
                        memoryKb = verdict.memoryKb,
                        code = codeValue.text,
                        userTimeComplexity = userTimeInput,
                        userSpaceComplexity = userSpaceInput,
                        errorSummary = verdict.error.take(400),
                        timestampMs = now
                    )
                )
                val existing = dao.getProgress(problem.id)
                val isAccepted = verdict.status == "Accepted"
                dao.upsertProgress(
                    ProblemProgressEntity(
                        problemId = problem.id,
                        patternId = pattern.id,
                        solved = (existing?.solved == true) || isAccepted,
                        firstSolvedAtMs = existing?.firstSolvedAtMs ?: if (isAccepted) now else null,
                        attempts = (existing?.attempts ?: 0) + 1,
                        lastAttemptAtMs = now
                    )
                )
                if (isAccepted) {
                    val todayIso = PreferencesStore.todayIso()
                    dao.recordStreakDay(StreakDayEntity(todayIso))
                    dao.recordDailyActivity(DailyActivityEntity(todayIso, problem.id))
                    val prefs = app.preferences.getSnapshot()
                    if (prefs.reminderEnabled && prefs.notificationsEnabled) {
                        ReminderScheduler.cancelTodayAndScheduleTomorrow(
                            context = context,
                            hour = prefs.reminderHour,
                            minute = prefs.reminderMinute
                        )
                    }
                    if (com.nerpy.dsa.firebase.FirebaseSyncManager.auth.currentUser != null) {
                        com.nerpy.dsa.firebase.FirebaseSyncManager.scheduleAutoSync(context)
                    }
                }
            }
        }
    }

    val sampleResults = remember(lastVerdict, lastWasSample) {
        if (lastWasSample) lastVerdict?.results.orEmpty()
        else lastVerdict?.results?.filter { it.isSample }.orEmpty()
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "#${problem.lcNumber} ${problem.title}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            maxLines = 1
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = problem.difficulty,
                                color = difficultyColor(problem.difficulty),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = pattern.name,
                                color = NerpyTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            flushDraftNow()
                            onBack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetDialog = true },
                        enabled = draftLoaded
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = "Reset code", tint = NerpyTextSecondary)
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NerpySurface,
                contentColor = NerpyPrimary,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NerpyPrimary
                        )
                    }
                }
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Problem", fontWeight = FontWeight.Medium) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Code", fontWeight = FontWeight.Medium) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("History (${submissions.size})", fontWeight = FontWeight.Medium) })
            }
            HorizontalDivider(color = NerpyBorder)

            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = problem.statement,
                            color = NerpyTextPrimary,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp
                        )

                        Text("EXAMPLES", style = MaterialTheme.typography.labelSmall, color = NerpyPrimary)
                        problem.examples.forEachIndexed { idx, ex ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NerpySurface)
                                    .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                                    .padding(14.dp)
                            ) {
                                Text("Example ${idx + 1}", color = NerpyTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Input: ${ex.input}", color = NerpyTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.5.sp)
                                Text("Output: ${ex.output}", color = NerpyMint, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                if (ex.explanation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(ex.explanation, color = NerpyTextSecondary, fontSize = 12.sp)
                                }
                            }
                        }

                        // Dedicated Test Cases section visible from Problem tab too
                        TestCasesSection(
                            problem = problem,
                            sampleResults = sampleResults,
                            defaultExpandedFirst = true
                        )

                        Text("CONSTRAINTS", style = MaterialTheme.typography.labelSmall, color = NerpyPrimary)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NerpySurface)
                                .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            problem.constraints.forEach { c ->
                                Text("• $c", color = NerpyTextPrimary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }

                        Text("HINTS ($hintsRevealed/${problem.hints.size})", style = MaterialTheme.typography.labelSmall, color = NerpyAmber)
                        for (h in 0 until hintsRevealed) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NerpyAmberSoft)
                                    .border(1.dp, NerpyAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = NerpyAmber, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(problem.hints[h], color = NerpyTextPrimary, fontSize = 13.sp)
                            }
                        }
                        if (hintsRevealed < problem.hints.size) {
                            OutlinedButton(
                                onClick = { hintsRevealed++ },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyAmber.copy(alpha = 0.5f))
                                )
                            ) {
                                Text("Reveal Hint ${hintsRevealed + 1}", color = NerpyAmber, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                        ) {
                            Text("Open Python Editor", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // No nested verticalScroll — smooth single-scroll container, zero crash
                            PythonCodeEditor(
                                value = codeValue,
                                onValueChange = { incoming ->
                                    if (incoming.text != codeValue.text) {
                                        isDirty = true
                                    }
                                    codeValue = incoming
                                },
                                readOnly = !draftLoaded,
                                minHeight = 200.dp,
                                onFocusChanged = { focused -> isEditorFocused = focused }
                            )

                            lastVerdict?.let { verdict ->
                                ResultCard(
                                    verdict = verdict,
                                    isSampleRun = lastWasSample,
                                    expectedTime = problem.expectedTime,
                                    expectedSpace = problem.expectedSpace,
                                    userTimeInput = userTimeInput,
                                    userSpaceInput = userSpaceInput,
                                    onUserTimeChange = { userTimeInput = it },
                                    onUserSpaceChange = { userSpaceInput = it }
                                )
                            }

                            // Sample test cases always accessible while coding
                            TestCasesSection(
                                problem = problem,
                                sampleResults = sampleResults,
                                defaultExpandedFirst = false
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Compact Run/Submit bar pinned right above keyboard/toolbar
                        HorizontalDivider(color = NerpyBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NerpySurface)
                                .padding(horizontal = 12.dp, vertical = if (isImeVisible) 6.dp else 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { executeCode(true) },
                                enabled = !isRunning,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isImeVisible) 40.dp else 44.dp),
                                shape = RoundedCornerShape(11.dp),
                                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                    brush = SolidColor(NerpyBorder)
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Run", color = NerpyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            }
                            Button(
                                onClick = { executeCode(false) },
                                enabled = !isRunning,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isImeVisible) 40.dp else 44.dp),
                                shape = RoundedCornerShape(11.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NerpyMint)
                            ) {
                                if (isRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Submit", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                }
                            }
                        }

                        // LeetCode-style coding keyboard toolbar directly ABOVE the Android keyboard
                        AnimatedVisibility(visible = isEditorFocused && isImeVisible) {
                            CodingKeyboardToolbar(
                                value = codeValue,
                                onValueChange = { incoming ->
                                    if (!draftLoaded) return@CodingKeyboardToolbar
                                    if (incoming.text != codeValue.text) {
                                        isDirty = true
                                    }
                                    codeValue = incoming
                                }
                            )
                        }
                    }
                }

                2 -> {
                    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (submissions.isEmpty()) {
                            Text("No submissions yet. Press Submit to record your first attempt.", color = NerpyTextSecondary)
                        } else {
                            submissions.forEach { sub ->
                                val col = when (sub.status) {
                                    "Accepted" -> NerpyMint
                                    "Time Limit Exceeded" -> NerpyAmber
                                    else -> NerpyCoral
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NerpySurface)
                                        .border(1.dp, NerpyBorder, RoundedCornerShape(12.dp))
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(sub.status, color = col, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            "${sub.passed}/${sub.total} tests · ${"%.2f".format(sub.runtimeMs)} ms · ${"%.1f".format(sub.memoryKb)} KB",
                                            color = NerpyTextSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Text(fmt.format(Date(sub.timestampMs)), color = NerpyTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
