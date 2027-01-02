package com.nerpy.dsa.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.DailyChallengeAttemptEntity
import com.nerpy.dsa.data.DailyChallengeEngine
import com.nerpy.dsa.data.InterviewMcq
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyCoralSoft
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyMintSoft
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpySurfaceAlt
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeQuestionScreen(
    historyQuestionId: String?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    val todayIso = remember { PreferencesStore.todayIso(LocalDate.now()) }
    var isLoading by remember { mutableStateOf(true) }
    var question by remember { mutableStateOf<InterviewMcq?>(null) }
    var submittedAttempt by remember { mutableStateOf<DailyChallengeAttemptEntity?>(null) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isTodayMode = historyQuestionId == null

    LaunchedEffect(historyQuestionId, todayIso) {
        isLoading = true
        errorMessage = null
        val allQuestions = app.interviewRepository.getAllQuestions()
        if (allQuestions.isEmpty()) {
            errorMessage = "The offline interview question bank could not be loaded."
            isLoading = false
            return@LaunchedEffect
        }

        if (isTodayMode) {
            val assignedId = app.database.appDao().getOrAssignDailyQuestionId(
                dateIso = todayIso,
                allQuestions = allQuestions
            )
            if (assignedId == null) {
                errorMessage = "You have already answered every question in the bank!"
                isLoading = false
                return@LaunchedEffect
            }
            question = app.interviewRepository.getQuestionById(assignedId)
            submittedAttempt = app.database.appDao().getChallengeAttempt(assignedId)
            selectedOption = submittedAttempt?.selectedOption
        } else {
            val q = app.interviewRepository.getQuestionById(historyQuestionId!!)
            question = q
            submittedAttempt = q?.let { app.database.appDao().getChallengeAttempt(it.id) }
            selectedOption = submittedAttempt?.selectedOption
            if (q == null) {
                errorMessage = "Question not found in the local question bank."
            }
        }
        isLoading = false
    }

    val isLocked = submittedAttempt != null
    val isCompletedToday = isTodayMode && isLocked

    var countdown by remember { mutableStateOf(DailyChallengeEngine.formatCountdownToNextMidnight()) }
    LaunchedEffect(isCompletedToday) {
        while (isCompletedToday) {
            countdown = DailyChallengeEngine.formatCountdownToNextMidnight(LocalDateTime.now())
            delay(1000L)
        }
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isTodayMode) "Today's Challenge" else "Past Challenge",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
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
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NerpyPrimary)
                }
            }
            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NerpyTextSecondary
                    )
                }
            }
            question != null -> {
                val q = question!!
                val attempt = submittedAttempt
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Completion banner if today's challenge is already submitted
                    if (isCompletedToday) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(NerpyMintSoft)
                                .border(1.dp, NerpyMint.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Today's challenge completed!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NerpyMint
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NerpyTextSecondary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Next question available in $countdown",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NerpyTextSecondary
                                )
                            }
                        }
                    }

                    // Question Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NerpySurface)
                            .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Q${q.number}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NerpyPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NerpyPrimarySoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                            Text(
                                text = q.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = NerpyTextSecondary
                            )
                        }
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = NerpyTextPrimary
                        )
                    }

                    // Single-choice Options
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        q.orderedOptions.forEach { (letter, text) ->
                            val isSelected = selectedOption == letter
                            val isCorrectOpt = attempt != null && letter == q.correctOption
                            val isWrongSelected = attempt != null && isSelected && !attempt.isCorrect

                            val bg = when {
                                isCorrectOpt -> NerpyMintSoft
                                isWrongSelected -> NerpyCoralSoft
                                isSelected -> NerpyPrimarySoft
                                else -> NerpySurface
                            }
                            val borderCol = when {
                                isCorrectOpt -> NerpyMint
                                isWrongSelected -> NerpyCoral
                                isSelected -> NerpyPrimary
                                else -> NerpyBorder
                            }
                            val badgeBg = when {
                                isCorrectOpt -> NerpyMint
                                isWrongSelected -> NerpyCoral
                                isSelected -> NerpyPrimary
                                else -> NerpySurfaceAlt
                            }
                            val badgeFg = if (isCorrectOpt || isWrongSelected || isSelected) Color.White else NerpyTextSecondary

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(if (isSelected || isCorrectOpt || isWrongSelected) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !isLocked && !isSubmitting) {
                                        selectedOption = letter
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = badgeFg
                                    )
                                }
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NerpyTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Submit Button (only while unanswered)
                    if (!isLocked) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val chosen = selectedOption ?: return@Button
                                if (isSubmitting) return@Button
                                isSubmitting = true
                                val isCorrect = chosen == q.correctOption
                                val record = DailyChallengeAttemptEntity(
                                    questionId = q.id,
                                    questionNumber = q.number,
                                    category = q.category,
                                    dateIso = todayIso,
                                    selectedOption = chosen,
                                    correctOption = q.correctOption,
                                    isCorrect = isCorrect,
                                    submittedAtMs = System.currentTimeMillis()
                                )
                                scope.launch {
                                    val saved = app.database.appDao().submitDailyChallengeAnswer(record)
                                    if (saved && com.nerpy.dsa.firebase.FirebaseSyncManager.auth.currentUser != null) {
                                        com.nerpy.dsa.firebase.FirebaseSyncManager.scheduleAutoSync(context)
                                    }
                                    submittedAttempt = if (saved) {
                                        record
                                    } else {
                                        app.database.appDao().getChallengeAttempt(q.id)
                                            ?: app.database.appDao().getChallengeAttemptForDate(todayIso)
                                    }
                                    selectedOption = submittedAttempt?.selectedOption ?: chosen
                                    isSubmitting = false
                                }
                            },
                            enabled = selectedOption != null && !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Text(
                                    text = "Submit Answer",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }

                    // Answer Insights (strictly revealed ONLY after submission)
                    if (attempt != null) {
                        val accent = if (attempt.isCorrect) NerpyMint else NerpyCoral
                        val softBg = if (attempt.isCorrect) NerpyMintSoft else NerpyCoralSoft
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(NerpySurface)
                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (attempt.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Answer Insights",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NerpyTextPrimary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(softBg)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Result",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NerpyTextSecondary
                                )
                                Text(
                                    text = if (attempt.isCorrect) "Correct" else "Incorrect",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            }

                            Text(
                                text = "Correct answer: ${q.correctOption}) ${q.optionText(q.correctOption)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = NerpyTextPrimary
                            )

                            DailyChallengeEngine.validExplanation(q)?.let { explanation ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NerpySurfaceAlt)
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = NerpyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NerpyTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
