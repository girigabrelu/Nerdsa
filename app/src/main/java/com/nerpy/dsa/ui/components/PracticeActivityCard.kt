package com.nerpy.dsa.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nerpy.dsa.ui.theme.NerpyAmber
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpyPrimary
import com.nerpy.dsa.ui.theme.NerpySurface
import com.nerpy.dsa.ui.theme.NerpySurfaceAlt
import com.nerpy.dsa.ui.theme.NerpyTextPrimary
import com.nerpy.dsa.ui.theme.NerpyTextSecondary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val HEAT_LEVEL_0 = Color(0xFFEDF1F5)
private val HEAT_LEVEL_1 = Color(0xFFC5DCF2)
private val HEAT_LEVEL_2 = Color(0xFF8FBBE6)
private val HEAT_LEVEL_3_4 = Color(0xFF4F7CAC)
private val HEAT_LEVEL_5_PLUS = Color(0xFF2C4F78)

val HEATMAP_PALETTE = listOf(
    HEAT_LEVEL_0,
    HEAT_LEVEL_1,
    HEAT_LEVEL_2,
    HEAT_LEVEL_3_4,
    HEAT_LEVEL_5_PLUS
)

fun heatmapColorForCount(count: Int): Color = when {
    count <= 0 -> HEAT_LEVEL_0
    count == 1 -> HEAT_LEVEL_1
    count == 2 -> HEAT_LEVEL_2
    count <= 4 -> HEAT_LEVEL_3_4
    else -> HEAT_LEVEL_5_PLUS
}

fun formatActivityTooltip(count: Int, date: LocalDate): String {
    val label = if (count == 1) "1 problem solved" else "$count problems solved"
    val dateStr = date.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    return "$label · $dateStr"
}

@Composable
fun PracticeActivityCard(
    activityByDate: Map<String, Int>,
    bestStreak: Int,
    today: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val seenAnimatedKeys = remember { mutableSetOf<String>() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(18.dp), ambientColor = NerpyPrimary.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(18.dp))
            .background(NerpySurface)
            .border(1.dp, NerpyBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        // Header: "Practice Activity" left, "Best: N days" chip right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Practice Activity",
                style = MaterialTheme.typography.titleMedium,
                color = NerpyTextPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(NerpySurfaceAlt)
                    .border(1.dp, NerpyBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Best: $bestStreak day${if (bestStreak == 1) "" else "s"}",
                    color = NerpyTextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val dayLabelWidth = 18.dp
            val gap: Dp = 3.dp
            val cellSize: Dp = 13.dp
            val availableForGrid = (maxWidth - dayLabelWidth - 4.dp).coerceAtLeast(cellSize)
            val weekCount = (((availableForGrid + gap) / (cellSize + gap)).toInt())
                .coerceIn(10, 20)

            val currentWeekMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val startMonday = currentWeekMonday.minusWeeks((weekCount - 1).toLong())
            val weeks = remember(weekCount, today) {
                List(weekCount) { w ->
                    val mon = startMonday.plusWeeks(w.toLong())
                    List(7) { d -> mon.plusDays(d.toLong()) }
                }
            }

            Column {
                // Month labels aligned above week columns
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = dayLabelWidth + 4.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    var lastMonth = -1
                    weeks.forEachIndexed { wIdx, days ->
                        val refDay = days.firstOrNull { it.dayOfMonth == 1 } ?: days.first()
                        val month = refDay.monthValue
                        val showLabel = (wIdx == 0 && month != weeks.getOrNull(1)?.first()?.monthValue) ||
                            (month != lastMonth && !refDay.isAfter(today))
                        if (showLabel) lastMonth = month
                        Box(modifier = Modifier.width(cellSize)) {
                            if (showLabel) {
                                Text(
                                    text = refDay.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                    color = NerpyTextSecondary,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                    }
                }

                // Grid rows: Monday..Sunday, newest week on the right
                Row(verticalAlignment = Alignment.Top) {
                    // Compact weekday labels on left — dp-based sizing prevents clipping at fontScale 1.0 and 1.3
                    val density = LocalDensity.current
                    val weekdayFontSize = remember(cellSize, density.density, density.fontScale) {
                        with(density) { (cellSize * 0.72f).toPx() / (density.density * density.fontScale) }.sp
                    }
                    val weekdayTextStyle = remember(weekdayFontSize) {
                        ComposeTextStyle(
                            fontSize = weekdayFontSize,
                            lineHeight = weekdayFontSize,
                            fontWeight = FontWeight.Medium,
                            color = NerpyTextSecondary.copy(alpha = 0.75f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    }
                    Column(
                        modifier = Modifier.width(dayLabelWidth),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        val labels = listOf("M", "", "W", "", "F", "", "S")
                        labels.forEach { lbl ->
                            Box(
                                modifier = Modifier.height(cellSize),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (lbl.isNotEmpty()) {
                                    Text(
                                        text = lbl,
                                        style = weekdayTextStyle,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        weeks.forEach { weekDays ->
                            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                                weekDays.forEach { date ->
                                    if (date.isAfter(today)) {
                                        // Future days in the current week are not drawn
                                        Spacer(modifier = Modifier.size(cellSize))
                                    } else {
                                        val iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        val count = activityByDate[iso] ?: 0
                                        val isToday = date == today
                                        val isSelected = selectedDate == date
                                        val animKey = "$iso:$count"

                                        HeatmapCell(
                                            size = cellSize,
                                            color = heatmapColorForCount(count),
                                            isToday = isToday,
                                            isSelected = isSelected,
                                            shouldAnimate = count > 0 && seenAnimatedKeys.add(animKey),
                                            onClick = {
                                                selectedDate = if (selectedDate == date) null else date
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected day tooltip
        AnimatedVisibility(visible = selectedDate != null) {
            selectedDate?.let { d ->
                val iso = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val count = activityByDate[iso] ?: 0
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NerpySurfaceAlt)
                        .border(1.dp, NerpyBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formatActivityTooltip(count, d),
                        color = NerpyTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Footer legend: Less [5 squares] More
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Less", color = NerpyTextSecondary, fontSize = 10.5.sp)
            Spacer(modifier = Modifier.width(5.dp))
            HEATMAP_PALETTE.forEach { swatch ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(swatch)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text("More", color = NerpyTextSecondary, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun HeatmapCell(
    size: Dp,
    color: Color,
    isToday: Boolean,
    isSelected: Boolean,
    shouldAnimate: Boolean,
    onClick: () -> Unit
) {
    val progress = remember { Animatable(if (shouldAnimate) 0f else 1f) }
    LaunchedEffect(shouldAnimate) {
        if (shouldAnimate && progress.value < 1f) {
            progress.animateTo(1f, tween(durationMillis = 280))
        }
    }

    val shape = RoundedCornerShape(3.dp)
    val outlineModifier = when {
        isToday -> Modifier.border(1.5.dp, NerpyAmber, shape)
        isSelected -> Modifier.border(1.2.dp, NerpyPrimary, shape)
        else -> Modifier
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                alpha = 0.25f + 0.75f * progress.value
                val scale = 0.65f + 0.35f * progress.value
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(color)
            .then(outlineModifier)
            .clickable(onClick = onClick)
    )
}
