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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.PreferencesStore
import com.nerpy.dsa.data.UserPreferences
import com.nerpy.dsa.ui.components.PracticeActivityCard
import com.nerpy.dsa.ui.components.ProfileAvatar
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyAmberSoft
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyLavender
import com.nerpy.dsa.ui.theme.NerpyLavenderSoft
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyMintSoft
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpyPrimarySoft
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(
    onStartPracticing: () -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val prefs by app.preferences.userPreferencesFlow.collectAsState(initial = UserPreferences())
    val solvedCount by app.database.appDao().observeSolvedCount().collectAsState(initial = 0)
    val dailyRows by app.database.appDao().observeDailyActivityCounts().collectAsState(initial = emptyList())
    val activeDatesDesc = remember(dailyRows) {
        dailyRows.filter { it.count > 0 }.map { it.dateIso }.sortedDescending()
    }
    val activityByDate = remember(dailyRows) {
        dailyRows.associate { it.dateIso to it.count }
    }
    val totalProblems = remember { app.repository.getTotalProblemCount().coerceAtLeast(1) }
    val patternCount = remember { app.repository.getPatternIndex().size }
    val streak = remember(activeDatesDesc) { PreferencesStore.computeStreak(activeDatesDesc) }
    val bestStreak = remember(activeDatesDesc) { PreferencesStore.computeBestStreak(activeDatesDesc) }
    val practicedToday = remember(activeDatesDesc) { PreferencesStore.hasPracticedToday(activeDatesDesc) }
    val progressPct = ((solvedCount.toFloat() / totalProblems.toFloat()) * 100f).toInt().coerceIn(0, 100)

    // Refresh greeting whenever app resumes or time of day changes
    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    var currentDate by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        currentTime = LocalTime.now()
        currentDate = LocalDate.now()
    }

    val greetingText = GreetingHelper.formatGreeting(prefs.userName, currentTime)
    val supportingText = GreetingHelper.supportingMessage(currentDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NerpyBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header with personalized greeting and settings icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NERDSA",
                    style = MaterialTheme.typography.labelSmall,
                    color = NerpyPrimary,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = NerpyTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = supportingText,
                    color = NerpyTextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                ProfileAvatar(
                    avatarType = prefs.avatarType,
                    avatarId = prefs.avatarId,
                    customAvatarPath = prefs.customAvatarPath,
                    size = 42.dp,
                    borderColor = NerpyBorder,
                    borderWidth = 1.dp,
                    modifier = Modifier.clickable { onOpenProfile() }
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NerpySurface)
                        .border(1.dp, NerpyBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = NerpyTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Stat cards row: Streak & Solved
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NerpyPrimary.copy(alpha = 0.06f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(NerpySurface)
                    .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NerpyAmberSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = NerpyAmber,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$streak day${if (streak == 1) "" else "s"}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = NerpyTextPrimary
                )
                Text(
                    text = if (practicedToday) "Practiced today" else "Current streak",
                    fontSize = 12.sp,
                    color = if (practicedToday) NerpyMint else NerpyTextSecondary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NerpyPrimary.copy(alpha = 0.06f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(NerpySurface)
                    .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NerpyMintSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircleOutline,
                        contentDescription = null,
                        tint = NerpyMint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$solvedCount / $totalProblems",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = NerpyTextPrimary
                )
                Text(
                    text = "Problems solved",
                    fontSize = 12.sp,
                    color = NerpyTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Overall progress card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NerpyPrimary.copy(alpha = 0.06f))
                .clip(RoundedCornerShape(18.dp))
                .background(NerpySurface)
                .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Overall Progress",
                    style = MaterialTheme.typography.titleMedium
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NerpyPrimarySoft)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$progressPct%",
                        color = NerpyPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (solvedCount.toFloat() / totalProblems.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = NerpyMint,
                trackColor = NerpyMintSoft
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "$patternCount core patterns · Counts only when Accepted",
                color = NerpyTextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Primary Start Practicing button
        Button(
            onClick = onStartPracticing,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Start Practicing",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Separate Python Code Playground entry
        OutlinedButton(
            onClick = onOpenPlayground,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                brush = SolidColor(NerpyBorder)
            ),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = NerpySurface)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NerpyLavenderSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = NerpyLavender,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Python Code Playground",
                color = NerpyTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        PracticeActivityCard(
            activityByDate = activityByDate,
            bestStreak = bestStreak,
            today = currentDate
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
