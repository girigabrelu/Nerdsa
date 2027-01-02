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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.DailyChallengeEngine
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyAmberSoft
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyCoralSoft
import com.nerpy.dsa.ui.theme.NerpyLavender
import com.nerpy.dsa.ui.theme.NerpyLavenderSoft
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyMintSoft
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpySurfaceAlt
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeDashboardScreen(
    onBack: () -> Unit,
    onOpenTodayChallenge: () -> Unit,
    onOpenHistoryQuestion: (String) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp

    var todayDate by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        todayDate = LocalDate.now()
    }
    val todayIso = remember(todayDate) { PreferencesStore.todayIso(todayDate) }

    val allQuestions = remember { app.interviewRepository.getAllQuestions() }
    val attempts by app.database.appDao().observeDailyChallengeAttempts().collectAsState(initial = emptyList())
    val stats = remember(attempts, allQuestions.size, todayDate) {
        DailyChallengeEngine.computeStats(
            attempts = attempts,
            totalBankSize = allQuestions.size,
            today = todayDate
        )
    }
    val todayAttempt = remember(attempts, todayIso) {
        attempts.firstOrNull { it.dateIso == todayIso }
    }
    val isCompletedToday = todayAttempt != null
    val hasQuestionsAvailable = allQuestions.isNotEmpty() && (isCompletedToday || stats.remainingBankCount > 0)

    var countdown by remember { mutableStateOf(DailyChallengeEngine.formatCountdownToNextMidnight()) }
    LaunchedEffect(isCompletedToday) {
        while (isCompletedToday) {
            val now = LocalDateTime.now()
            val newDate = now.toLocalDate()
            if (newDate != todayDate) {
                todayDate = newDate
            }
            countdown = DailyChallengeEngine.formatCountdownToNextMidnight(now)
            delay(1000L)
        }
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text("Daily Interview Challenge", style = MaterialTheme.typography.titleLarge) },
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NerpyPrimarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = "1 Question Per Day",
                            style = MaterialTheme.typography.titleMedium,
                            color = NerpyTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val chipBg = if (isCompletedToday) NerpyMintSoft else NerpyAmberSoft
                    val chipFg = if (isCompletedToday) NerpyMint else NerpyAmber
                    Text(
                        text = if (isCompletedToday) "Completed" else "Pending",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = chipFg,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(chipBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Sharpen DSA fundamentals offline with one curated interview MCQ from the 1,000-question bank every local calendar day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NerpyTextSecondary
                )
            }

            // Real Statistics
            Text(
                text = "STATISTICS",
                style = MaterialTheme.typography.labelSmall,
                color = NerpyTextSecondary,
                modifier = Modifier.padding(start = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChallengeStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Attempted",
                        value = "${stats.totalAttempted}",
                        accent = NerpyPrimary,
                        softBg = NerpyPrimarySoft
                    )
                    ChallengeStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Accuracy",
                        value = if (stats.totalAttempted > 0) "${stats.accuracyPercent}%" else "—",
                        accent = NerpyLavender,
                        softBg = NerpyLavenderSoft
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChallengeStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Correct",
                        value = "${stats.correctCount}",
                        accent = NerpyMint,
                        softBg = NerpyMintSoft
                    )
                    ChallengeStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Incorrect",
                        value = "${stats.incorrectCount}",
                        accent = NerpyCoral,
                        softBg = NerpyCoralSoft
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NerpySurface)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = NerpyAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Challenge Streak",
                            style = MaterialTheme.typography.titleSmall,
                            color = NerpyTextPrimary
                        )
                    }
                    Text(
                        text = "${stats.currentStreak} ${if (stats.currentStreak == 1) "day" else "days"}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NerpyAmber
                    )
                }
            }

            // Today's Challenge Entry Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NerpySurface)
                    .border(1.dp, if (isCompletedToday) NerpyMint.copy(alpha = 0.45f) else NerpyPrimary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Today's Challenge",
                    style = MaterialTheme.typography.titleMedium,
                    color = NerpyTextPrimary
                )
                when {
                    !hasQuestionsAvailable -> {
                        Text(
                            text = if (allQuestions.isEmpty()) {
                                "Question bank could not be loaded."
                            } else {
                                "You have completed all ${allQuestions.size} questions in the bank!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                    }
                    isCompletedToday -> {
                        Text(
                            text = "Today's challenge completed! Review your Answer Insights below or come back after local midnight for the next question.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(NerpySurfaceAlt)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NerpyPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Next question in $countdown",
                                style = MaterialTheme.typography.labelLarge,
                                color = NerpyPrimary
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = "Your daily question is ready. Once submitted, today's challenge locks until tomorrow.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                    }
                }
                Button(
                    onClick = onOpenTodayChallenge,
                    enabled = hasQuestionsAvailable,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompletedToday) NerpyMint else NerpyPrimary
                    )
                ) {
                    Text(
                        text = if (isCompletedToday) "View Today's Result" else "Start Today's Challenge",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Attempt History
            Text(
                text = "ATTEMPT HISTORY (${attempts.size})",
                style = MaterialTheme.typography.labelSmall,
                color = NerpyTextSecondary,
                modifier = Modifier.padding(start = 4.dp)
            )
            if (attempts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NerpySurface)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "No attempts yet. Submit today's question to start building your history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NerpyTextSecondary
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attempts.forEach { attempt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NerpySurface)
                                .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                                .clickable { onOpenHistoryQuestion(attempt.questionId) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (attempt.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (attempt.isCorrect) NerpyMint else NerpyCoral,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Q${attempt.questionNumber} · ${attempt.category}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NerpyTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${attempt.dateIso} · Your answer: ${attempt.selectedOption} · Correct: ${attempt.correctOption}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NerpyTextSecondary
                                )
                            }
                            Text(
                                text = if (attempt.isCorrect) "Correct" else "Incorrect",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (attempt.isCorrect) NerpyMint else NerpyCoral,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChallengeStatCard(
    modifier: Modifier,
    label: String,
    value: String,
    accent: Color,
    softBg: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(softBg)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NerpyTextSecondary,
            maxLines = 1
        )
    }
}
