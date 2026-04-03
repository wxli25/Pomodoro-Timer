package com.pomodoro.timer.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.timer.ui.components.PomoIcon

private val BgColor = Color(0xFFF0EDE8)
private val CardBg = Color(0xFFFFFFFF)
private val TextPrimary = Color(0xFF3A2E28)
private val TextSecondary = Color(0xFF9A8A7E)
private val Divider = Color(0xFFE8E0D8)

@Composable
fun DailyStatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showAllTags by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 52.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.ChevronLeft, null,
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp).clickable { viewModel.prevDay() }
                )
                Text(
                    state.dailyDateLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Icon(
                    Icons.Default.ChevronRight, null,
                    tint = if (state.canGoNextDay) TextPrimary else TextSecondary,
                    modifier = Modifier.size(20.dp).let { m ->
                        if (state.canGoNextDay) m.clickable { viewModel.nextDay() } else m
                    }
                )
            }
        }

        // Tag stats card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val visibleTags = if (showAllTags) state.dailyTagStats
                else state.dailyTagStats.take(4)

                if (visibleTags.isEmpty()) {
                    Text(
                        "No focus sessions today",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                } else {
                    // 2-column grid
                    visibleTags.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { stat ->
                                TagStatCell(stat = stat, modifier = Modifier.weight(1f), viewModel = viewModel)
                            }
                            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (state.dailyTagStats.size > 4) {
                    HorizontalDivider(color = Divider)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { showAllTags = !showAllTags }) {
                            Text(
                                if (showAllTags) "Show Less" else "Show All",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pomodoro Details card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Pomodoro Details",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Counts row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PomoCountCell(
                        label = "Pomodoros",
                        count = state.dailyCompleted,
                        completed = true,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(60.dp)
                            .background(Divider)
                    )
                    PomoCountCell(
                        label = "Abandoned",
                        count = state.dailyAbandoned,
                        completed = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Divider)
                Spacer(modifier = Modifier.height(12.dp))

                // Tomato grid
                val allPomos = List(state.dailyCompleted) { true } + List(state.dailyAbandoned) { false }
                if (allPomos.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No sessions yet — start focusing!", color = TextSecondary, fontSize = 13.sp)
                    }
                } else {
                    allPomos.chunked(6).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { done ->
                                PomoIcon(completed = done, size = 44.dp)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Divider)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = {}) {
                        Text("Show All", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun TagStatCell(
    stat: TagStat,
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Pill color indicator
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(stat.tag?.color ?: Color.Gray)
        )
        Column {
            Text(
                text = stat.tag?.name ?: "Unknown",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TextPrimary,
                maxLines = 1
            )
            val h = stat.seconds / 3600
            val m = (stat.seconds % 3600) / 60
            val timeStr = when {
                h > 0 && m > 0 -> "${h}h ${m}m"
                h > 0 -> "${h}h"
                else -> "${m}m"
            }
            val pct = (stat.percentage * 100).toInt()
            Text(
                text = "$timeStr · $pct%",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun PomoCountCell(
    label: String,
    count: Int,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PomoIcon(completed = completed, size = 28.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = count.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = TextPrimary
            )
        }
    }
}
