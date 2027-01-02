package com.nerpy.dsa.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.avatar.NerdsaAvatars
import com.nerpy.dsa.data.AvatarStorage
import com.nerpy.dsa.data.GreetingHelper
import com.nerpy.dsa.data.ProfileStatsCalculator
import com.nerpy.dsa.data.UserPreferences
import com.nerpy.dsa.share.GeneratedShareCard
import com.nerpy.dsa.share.ShareCardGenerator
import com.nerpy.dsa.ui.components.ProfileAvatar
import com.nerpy.dsa.ui.components.rememberBuiltinAvatarBitmap
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyAmberSoft
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCoral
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
import com.nerpy.dsa.ui.theme.categoryColor
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    val prefs by app.preferences.userPreferencesFlow.collectAsState(initial = UserPreferences())
    val progressRows by app.database.appDao().observeAllProgress().collectAsState(initial = emptyList())
    val dailyRows by app.database.appDao().observeDailyActivityCounts().collectAsState(initial = emptyList())

    val patternIndex = remember { app.repository.getPatternIndex() }
    val totalProblems = remember { app.repository.getTotalProblemCount() }
    val stats = remember(patternIndex, progressRows, dailyRows, totalProblems) {
        ProfileStatsCalculator.compute(
            patternIndex = patternIndex,
            progressRows = progressRows,
            dailyRows = dailyRows,
            totalProblemsOverride = totalProblems,
            today = LocalDate.now()
        )
    }

    // Ensure existing users receive a joined date once without asking them to onboard again
    LaunchedEffect(Unit) {
        app.preferences.ensureJoinedDateInitialized()
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var isGeneratingCard by remember { mutableStateOf(false) }
    var isSavingDownload by remember { mutableStateOf(false) }
    var downloadMessage by remember { mutableStateOf<String?>(null) }
    var shareCard by remember { mutableStateOf<GeneratedShareCard?>(null) }
    var shareError by remember { mutableStateOf<String?>(null) }

    if (showEditDialog) {
        EditProfileDialog(
            prefs = prefs,
            onDismiss = { showEditDialog = false },
            onSaved = { showEditDialog = false }
        )
    }

    if (shareCard != null || isGeneratingCard || shareError != null) {
        ShareCardPreviewDialog(
            card = shareCard,
            isLoading = isGeneratingCard,
            isDownloading = isSavingDownload,
            downloadStatus = downloadMessage,
            errorMessage = shareError,
            onDownload = { card ->
                if (isSavingDownload) return@ShareCardPreviewDialog
                isSavingDownload = true
                downloadMessage = null
                shareError = null
                val fingerprint = "${prefs.userName}|${prefs.userBio}|${prefs.avatarType}|${prefs.avatarId}|${prefs.customAvatarPath}|${stats.solvedCount}|${stats.currentStreak}|${stats.longestStreak}|${stats.practiceDays}|${stats.completedPatterns}"
                scope.launch {
                    ShareCardGenerator.saveToGallery(context, card.bitmap, fingerprint)
                        .onSuccess { msg -> downloadMessage = msg }
                        .onFailure { err -> shareError = err.message ?: "Could not save image." }
                    isSavingDownload = false
                }
            },
            onShare = { file ->
                ShareCardGenerator.launchSharesheet(context, file).onFailure { err ->
                    shareError = err.message ?: "Could not open the share sheet."
                }
            },
            onDismiss = {
                shareCard = null
                isGeneratingCard = false
                isSavingDownload = false
                downloadMessage = null
                shareError = null
            }
        )
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text("Profile", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = NerpyPrimary)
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
                    .clip(RoundedCornerShape(20.dp))
                    .background(NerpySurface)
                    .border(1.dp, NerpyBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.clickable { showEditDialog = true },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    ProfileAvatar(
                        avatarType = prefs.avatarType,
                        avatarId = prefs.avatarId,
                        customAvatarPath = prefs.customAvatarPath,
                        size = 92.dp,
                        borderColor = NerpyPrimary.copy(alpha = 0.25f),
                        borderWidth = 2.dp
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(NerpyPrimary)
                            .border(2.dp, NerpySurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Change avatar",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = prefs.userName.ifBlank { "Nerdsa Learner" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = NerpyTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = prefs.userBio.ifBlank { "Tap Edit to add a short bio about your DSA goals." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NerpyTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(NerpySurfaceAlt)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = NerpyTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = ProfileStatsCalculator.formatJoinedDate(prefs.joinedDateIso),
                        style = MaterialTheme.typography.labelMedium,
                        color = NerpyTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        shareError = null
                        shareCard = null
                        isGeneratingCard = true
                        scope.launch {
                            ShareCardGenerator.generate(context, prefs, stats)
                                .onSuccess { generated ->
                                    shareCard = generated
                                }
                                .onFailure { err ->
                                    shareError = err.message ?: "Could not generate your share card."
                                }
                            isGeneratingCard = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share My Work",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            // 2x2 Real Stats Grid
            Text(
                text = "CODING STATS",
                style = MaterialTheme.typography.labelSmall,
                color = NerpyTextSecondary,
                modifier = Modifier.padding(start = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Solved",
                        value = "${stats.solvedCount}/${stats.totalProblems}",
                        accent = NerpyPrimary,
                        softBg = NerpyPrimarySoft,
                        icon = Icons.Rounded.CheckCircle
                    )
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Current Streak",
                        value = "${stats.currentStreak}d",
                        accent = NerpyAmber,
                        softBg = NerpyAmberSoft,
                        icon = Icons.Rounded.LocalFireDepartment
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Longest Streak",
                        value = "${stats.longestStreak}d",
                        accent = NerpyMint,
                        softBg = NerpyMintSoft,
                        icon = Icons.Rounded.EmojiEvents
                    )
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        label = "Practice Days",
                        value = "${stats.practiceDays}",
                        accent = NerpyLavender,
                        softBg = NerpyLavenderSoft,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp
                    )
                }
            }

            // Overall Progress Card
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
                    Text(
                        text = "Overall Learning Progress",
                        style = MaterialTheme.typography.titleSmall,
                        color = NerpyTextPrimary
                    )
                    Text(
                        text = "${stats.progressPercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NerpyPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { (stats.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = NerpyPrimary,
                    trackColor = NerpySurfaceAlt
                )
                Text(
                    text = "${stats.completedPatterns} of ${stats.totalPatterns} DSA patterns completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = NerpyTextSecondary
                )
            }

            // Topic-wise Completion Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NerpySurface)
                    .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Topic-wise Completion",
                    style = MaterialTheme.typography.titleSmall,
                    color = NerpyTextPrimary
                )
                if (!stats.hasAnyProgress) {
                    Text(
                        text = "Solve your first problem to see topic-wise completion across all ${stats.totalPatterns} patterns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NerpyTextSecondary
                    )
                } else {
                    stats.topicProgress.forEach { topic ->
                        val tint = categoryColor(topic.category)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = topic.category,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = NerpyTextPrimary
                                    ),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${topic.solved}/${topic.total}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NerpyTextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { topic.fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = tint,
                                trackColor = NerpySurfaceAlt
                            )
                        }
                    }
                }
            }

            // Earned Achievements Card (only real milestones)
            if (stats.achievements.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(NerpySurface)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Milestones Earned",
                        style = MaterialTheme.typography.titleSmall,
                        color = NerpyTextPrimary
                    )
                    stats.achievements.forEach { badge ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NerpyMintSoft)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = NerpyMint,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NerpyTextPrimary
                                )
                                Text(
                                    text = badge.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NerpyTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier,
    label: String,
    value: String,
    accent: Color,
    softBg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NerpySurface)
            .border(1.dp, NerpyBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(softBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = NerpyTextPrimary,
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

@Composable
private fun EditProfileDialog(
    prefs: UserPreferences,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as NerpyApp
    val scope = rememberCoroutineScope()

    var draftName by remember(prefs.userName) { mutableStateOf(prefs.userName) }
    var draftBio by remember(prefs.userBio) { mutableStateOf(prefs.userBio) }
    var nameError by remember { mutableStateOf(false) }

    var avatarTab by remember {
        mutableIntStateOf(if (prefs.avatarType == ProfileStatsCalculator.AVATAR_TYPE_CUSTOM) 1 else 0)
    }
    var selectedAvatarId by remember(prefs.avatarId) { mutableStateOf(prefs.avatarId) }
    var pendingCustomBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var useCustom by remember(prefs.avatarType) {
        mutableStateOf(prefs.avatarType == ProfileStatsCalculator.AVATAR_TYPE_CUSTOM)
    }
    var removeCustomRequested by remember { mutableStateOf(false) }
    var pickerError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pickerError = null
        scope.launch {
            AvatarStorage.decodePreviewBitmap(context, uri)
                .onSuccess { bmp ->
                    pendingCustomBitmap = bmp
                    useCustom = true
                    removeCustomRequested = false
                }
                .onFailure { err ->
                    pickerError = err.message ?: "Could not load the selected image."
                }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = NerpySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleLarge,
                    color = NerpyTextPrimary
                )

                // Live Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ProfileAvatar(
                        avatarType = if (useCustom && !removeCustomRequested) {
                            ProfileStatsCalculator.AVATAR_TYPE_CUSTOM
                        } else {
                            ProfileStatsCalculator.AVATAR_TYPE_BUILTIN
                        },
                        avatarId = selectedAvatarId,
                        customAvatarPath = if (removeCustomRequested) null else prefs.customAvatarPath,
                        previewBitmap = if (useCustom && !removeCustomRequested) pendingCustomBitmap else null,
                        size = 76.dp,
                        borderColor = NerpyPrimary,
                        borderWidth = 2.dp
                    )
                }

                OutlinedTextField(
                    value = draftName,
                    onValueChange = {
                        if (it.length <= 32) {
                            draftName = it
                            nameError = false
                        }
                    },
                    label = { Text("Display Name") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Please enter at least 2 letters.", color = NerpyCoral) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NerpyPrimary,
                        unfocusedBorderColor = NerpyBorder
                    )
                )

                OutlinedTextField(
                    value = draftBio,
                    onValueChange = {
                        if (it.length <= ProfileStatsCalculator.MAX_BIO_LENGTH) {
                            draftBio = it
                        }
                    },
                    label = { Text("Short Bio (optional)") },
                    supportingText = {
                        Text("${draftBio.length}/${ProfileStatsCalculator.MAX_BIO_LENGTH}")
                    },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NerpyPrimary,
                        unfocusedBorderColor = NerpyBorder
                    )
                )

                TabRow(
                    selectedTabIndex = avatarTab,
                    containerColor = NerpySurface,
                    contentColor = NerpyPrimary,
                    indicator = { tabPositions ->
                        if (avatarTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[avatarTab]),
                                color = NerpyPrimary
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = avatarTab == 0,
                        onClick = { avatarTab = 0 },
                        text = { Text("Built-in Avatars", style = MaterialTheme.typography.labelLarge) }
                    )
                    Tab(
                        selected = avatarTab == 1,
                        onClick = { avatarTab = 1 },
                        text = { Text("From Device", style = MaterialTheme.typography.labelLarge) }
                    )
                }

                if (avatarTab == 0) {
                    // Exact 20 built-in NerdsaAvatars in a 4-column grid
                    val rows = NerdsaAvatars.all.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { avatar ->
                                    val selected = !useCustom && selectedAvatarId == avatar.id
                                    val bmp = rememberBuiltinAvatarBitmap(avatar.id, 144)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) NerpyPrimary else NerpyBorder,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedAvatarId = avatar.id
                                                useCustom = false
                                                pickerError = null
                                            }
                                    ) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = avatar.id,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = NerpyPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (pendingCustomBitmap != null || (!removeCustomRequested && !prefs.customAvatarPath.isNullOrBlank())) {
                                    "Change Photo"
                                } else {
                                    "Choose from Device Storage"
                                },
                                color = NerpyPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (pendingCustomBitmap != null || (!removeCustomRequested && !prefs.customAvatarPath.isNullOrBlank())) {
                            TextButton(
                                onClick = {
                                    pendingCustomBitmap = null
                                    useCustom = false
                                    removeCustomRequested = true
                                    pickerError = null
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = NerpyCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Remove Custom Photo",
                                    color = NerpyCoral,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        pickerError?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = NerpyCoral
                            )
                        }
                        Text(
                            text = "Your photo is cropped locally and saved only on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NerpyTextSecondary
                        )
                    }
                }

                HorizontalDivider(color = NerpyBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !isSaving) {
                        Text("Cancel", color = NerpyTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = !isSaving,
                        onClick = {
                            if (!GreetingHelper.isValidUserName(draftName)) {
                                nameError = true
                                return@Button
                            }
                            isSaving = true
                            scope.launch {
                                app.preferences.setUserName(draftName.trim())
                                app.preferences.setUserBio(draftBio)
                                when {
                                    removeCustomRequested -> {
                                        AvatarStorage.clearSavedAvatar(context)
                                        app.preferences.removeCustomAvatar()
                                        app.preferences.setBuiltinAvatar(selectedAvatarId)
                                    }
                                    useCustom && pendingCustomBitmap != null -> {
                                        val saved = AvatarStorage.saveBitmap(context, pendingCustomBitmap!!)
                                        saved.onSuccess { path ->
                                            app.preferences.setCustomAvatar(path)
                                        }.onFailure { err ->
                                            pickerError = err.message ?: "Failed to save image."
                                            isSaving = false
                                            return@launch
                                        }
                                    }
                                    useCustom && !prefs.customAvatarPath.isNullOrBlank() -> {
                                        app.preferences.setCustomAvatar(prefs.customAvatarPath)
                                    }
                                    else -> {
                                        app.preferences.setBuiltinAvatar(selectedAvatarId)
                                    }
                                }
                                isSaving = false
                                onSaved()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Text("Save", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareCardPreviewDialog(
    card: GeneratedShareCard?,
    isLoading: Boolean,
    isDownloading: Boolean,
    downloadStatus: String?,
    errorMessage: String?,
    onDownload: (GeneratedShareCard) -> Unit,
    onShare: (java.io.File) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = NerpySurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Share My Work",
                    style = MaterialTheme.typography.titleLarge,
                    color = NerpyTextPrimary
                )

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = NerpyPrimary)
                                Text(
                                    text = "Creating showcase image…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NerpyTextSecondary
                                )
                            }
                        }
                    }
                    card != null -> {
                        Image(
                            bitmap = card.bitmap.asImageBitmap(),
                            contentDescription = "Share My Work preview card",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 460.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                        )
                    }
                }

                downloadStatus?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = NerpyMint,
                        textAlign = TextAlign.Center
                    )
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = NerpyCoral,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            brush = SolidColor(NerpyBorder)
                        )
                    ) {
                        Text(
                            text = "Close",
                            color = NerpyTextPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { card?.let(onDownload) },
                        enabled = card != null && !isLoading && !isDownloading,
                        modifier = Modifier.weight(1.15f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            brush = SolidColor(NerpyPrimary.copy(alpha = 0.5f))
                        )
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = NerpyPrimary
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Download,
                                contentDescription = null,
                                tint = NerpyPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Download",
                                color = NerpyPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                    Button(
                        onClick = { card?.file?.let(onShare) },
                        enabled = card != null && !isLoading,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NerpyPrimary)
                    ) {
                        Icon(
                            Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Share",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
