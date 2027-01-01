package com.nerpy.dsa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.nerpy.dsa.ui.theme.JetBrainsMonoFontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.data.JudgeVerdict
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyAmberSoft
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyCodeBg
import com.nerpy.dsa.ui.theme.NerpyCoral
import com.nerpy.dsa.ui.theme.NerpyCoralSoft
import com.nerpy.dsa.ui.theme.NerpyMint
import com.nerpy.dsa.ui.theme.NerpyMintSoft
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpySurfaceAlt
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary

@Composable
fun ResultCard(
    verdict: JudgeVerdict,
    isSampleRun: Boolean,
    expectedTime: String,
    expectedSpace: String,
    userTimeInput: String,
    userSpaceInput: String,
    onUserTimeChange: (String) -> Unit,
    onUserSpaceChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, softBg) = when (verdict.status) {
        "Accepted" -> NerpyMint to NerpyMintSoft
        "Time Limit Exceeded" -> NerpyAmber to NerpyAmberSoft
        else -> NerpyCoral to NerpyCoralSoft
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NerpySurface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(softBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    isSampleRun && verdict.status == "Accepted" -> "Samples Passed"
                    isSampleRun && verdict.status == "Wrong Answer" -> "Sample Failed"
                    else -> verdict.status
                },
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            if (verdict.total > 0) {
                Text(
                    text = "${verdict.passed}/${verdict.total} tests",
                    color = accent,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricChip("Runtime", "%.2f ms".format(verdict.runtimeMs), Modifier.weight(1f))
            MetricChip(
                "Memory",
                if (verdict.memoryKb >= 1024.0) "%.2f MB".format(verdict.memoryKb / 1024.0)
                else "%.1f KB".format(verdict.memoryKb),
                Modifier.weight(1f)
            )
        }

        // Hidden test case failure — never reveal input/expected/actual
        if (!isSampleRun && verdict.failingIsHidden && verdict.status == "Wrong Answer") {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(NerpyCoralSoft)
                    .border(1.dp, NerpyCoral.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = NerpyCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (verdict.failingIndex > 0) {
                        "Hidden test case #${verdict.failingIndex} failed. Hidden inputs and expected outputs are kept private — check edge cases."
                    } else {
                        "A hidden test case failed. Hidden inputs and expected outputs are kept private — check edge cases."
                    },
                    color = NerpyTextPrimary,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }
        } else if (verdict.failingInput.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            DetailBox("Failing Input", verdict.failingInput)
            Spacer(modifier = Modifier.height(6.dp))
            DetailBox("Expected", verdict.expected)
            Spacer(modifier = Modifier.height(6.dp))
            DetailBox("Actual", verdict.actual)
        }

        if (verdict.error.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            DetailBox("Error Details", verdict.error)
        }

        if (verdict.stdout.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            DetailBox("Stdout", verdict.stdout)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(NerpySurfaceAlt)
                .border(1.dp, NerpyBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "Complexity Self-Check",
                style = MaterialTheme.typography.labelLarge,
                color = NerpyTextPrimary
            )
            Text(
                text = "Expected — Time: $expectedTime · Space: $expectedSpace",
                color = NerpyTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "Enter your own Big-O estimate below to compare (not auto-detected).",
                color = NerpyTextSecondary.copy(alpha = 0.85f),
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = userTimeInput,
                    onValueChange = onUserTimeChange,
                    label = { Text("Your Time", fontSize = 11.sp) },
                    placeholder = { Text("e.g. O(n)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NerpyPrimary,
                        unfocusedBorderColor = NerpyBorder,
                        focusedContainerColor = NerpySurface,
                        unfocusedContainerColor = NerpySurface
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = userSpaceInput,
                    onValueChange = onUserSpaceChange,
                    label = { Text("Your Space", fontSize = 11.sp) },
                    placeholder = { Text("e.g. O(1)", fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NerpyPrimary,
                        unfocusedBorderColor = NerpyBorder,
                        focusedContainerColor = NerpySurface,
                        unfocusedContainerColor = NerpySurface
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NerpySurfaceAlt)
            .border(1.dp, NerpyBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(label, color = NerpyTextSecondary, fontSize = 11.sp)
        Text(value, color = NerpyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
    }
}

@Composable
private fun DetailBox(label: String, content: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NerpyCodeBg)
            .border(1.dp, NerpyBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(label, color = NerpyTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            color = NerpyTextPrimary,
            fontSize = 12.sp,
            fontFamily = JetBrainsMonoFontFamily
        )
    }
}
