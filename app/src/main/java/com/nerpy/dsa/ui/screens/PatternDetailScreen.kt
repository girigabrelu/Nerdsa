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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.ui.components.PythonCodeBlock
import com.nerpy.dsa.ui.theme.NerpyBg
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import com.nerpy.dsa.ui.theme.categoryColor
import com.nerpy.dsa.ui.theme.difficultyColor
import com.nerpy.dsa.ui.theme.difficultySoftColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternDetailScreen(
    patternId: String,
    onBack: () -> Unit,
    onSelectProblem: (String) -> Unit
) {
    val app = LocalContext.current.applicationContext as NerpyApp
    val pattern = remember(patternId) { app.repository.getPattern(patternId) }
    val allProgress by app.database.appDao().observeAllProgress().collectAsState(initial = emptyList())
    val solvedIds = remember(allProgress) {
        allProgress.filter { it.solved }.map { it.problemId }.toSet()
    }

    Scaffold(
        containerColor = NerpyBg,
        topBar = {
            TopAppBar(
                title = { Text(pattern?.name ?: "Pattern", fontWeight = FontWeight.SemiBold) },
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
        if (pattern == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Pattern not found.", color = NerpyTextSecondary)
            }
            return@Scaffold
        }

        val accent = categoryColor(pattern.category)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SectionCard("CORE IDEA", accent) {
                Text(pattern.idea, color = NerpyTextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionCard("WHEN TO USE", accent) {
                pattern.whenToUse.forEach { bullet ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("• ", color = accent, fontWeight = FontWeight.Bold)
                        Text(bullet, color = NerpyTextPrimary, fontSize = 13.5.sp, lineHeight = 19.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionCard("PYTHON TEMPLATE", accent) {
                PythonCodeBlock(code = pattern.template)
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionCard("DRY RUN", accent) {
                Text(pattern.dryRun, color = NerpyTextPrimary, fontSize = 13.5.sp, lineHeight = 20.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionCard("TYPICAL COMPLEXITY", accent) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    Column {
                        Text("Time", color = NerpyTextSecondary, fontSize = 11.sp)
                        Text(pattern.timeComplexity, color = NerpyTextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text("Space", color = NerpyTextSecondary, fontSize = 11.sp)
                        Text(pattern.spaceComplexity, color = NerpyTextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "PRACTICE PROBLEMS (${pattern.problems.size})",
                style = MaterialTheme.typography.labelSmall,
                color = NerpyTextSecondary,
                modifier = Modifier.padding(start = 2.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            pattern.problems.forEach { problem ->
                val isSolved = problem.id in solvedIds
                val diffCol = difficultyColor(problem.difficulty)
                val diffBg = difficultySoftColor(problem.difficulty)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .shadow(1.dp, RoundedCornerShape(14.dp), ambientColor = NerpyPrimary.copy(alpha = 0.04f))
                        .clip(RoundedCornerShape(14.dp))
                        .background(NerpySurface)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(14.dp))
                        .clickable { onSelectProblem(problem.id) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSolved) NerpyMint else NerpyTextSecondary.copy(alpha = 0.55f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${problem.lcNumber}  ${problem.title}",
                            color = NerpyTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "${problem.tests.size} tests · ${problem.mode}",
                            color = NerpyTextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(diffBg)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = problem.difficulty,
                            color = diffCol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp), ambientColor = NerpyPrimary.copy(alpha = 0.04f))
            .clip(RoundedCornerShape(16.dp))
            .background(NerpySurface)
            .border(1.dp, NerpyBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}
