package com.pomodoro.timer.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val BgColor = Color(0xFFF0EDE8)
private val CardBg = Color(0xFFFFFFFF)
private val TextPrimary = Color(0xFF3A2E28)
private val TextSecondary = Color(0xFF9A8A7E)
private val AccentOrange = Color(0xFFE07040)
private val DividerColor = Color(0xFFE8E0D8)

@Composable
fun SummaryScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 52.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Summary",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = TextPrimary
                    )
                }
                Text(state.selectedDateLabel, color = TextSecondary, fontSize = 13.sp)
            }
        }

        // Totals card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TotalStatCell(
                    label = "Total Pomodoros",
                    value = state.totalPomodoros.toString(),
                    modifier = Modifier.weight(1f),
                    showIcon = true
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(56.dp)
                        .background(DividerColor)
                )
                TotalStatCell(
                    label = "Total Focus",
                    value = "${state.totalFocusSeconds / 3600}",
                    unit = "h",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Focus Trend card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Focus Trend", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                // Today vs This week
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Focus", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        FocusTimeDisplay(seconds = state.todayFocusSeconds)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("This Week", color = TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        FocusTimeDisplay(seconds = state.weekFocusSeconds)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bar chart
                if (state.weekBars.isNotEmpty()) {
                    WeekBarChart(bars = state.weekBars, maxSeconds = state.maxBarSeconds)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Daily avg
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Avg  ", color = TextSecondary, fontSize = 13.sp)
                    FocusTimeDisplay(seconds = state.dailyAvgSeconds, fontSize = 18)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tag breakdown
        if (state.todayTagStats.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    state.todayTagStats.take(4).forEachIndexed { i, stat ->
                        if (i > 0) HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 8.dp))
                        TagStatRow(stat = stat)
                    }
                    if (state.todayTagStats.size > 4) {
                        HorizontalDivider(color = DividerColor)
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(onClick = {}) {
                                Text("Show All", color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calendar section
        CalendarSection(state = state, viewModel = viewModel)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun WeekBarChart(bars: List<DayBar>, maxSeconds: Int) {
    val barAreaHeight = 120.dp
    val labelHeight = 24.dp

    Column {
        // Bars canvas
        Row(
            modifier = Modifier.fillMaxWidth().height(barAreaHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { bar ->
                val totalSec = bar.segments.sumOf { it.second }
                val heightFraction = if (maxSeconds > 0) totalSec.toFloat() / maxSeconds else 0f

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (bar.isFuture || totalSec == 0) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFE0D8D0))
                        )
                    } else {
                        val barHeightDp = barAreaHeight * heightFraction
                        Column(
                            modifier = Modifier
                                .width(20.dp)
                                .height(barHeightDp.coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            bar.segments.sortedByDescending { it.second }.forEach { (tag, secs) ->
                                val segFraction = secs.toFloat() / totalSec
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .weight(segFraction)
                                        .background(tag?.color ?: Color(0xFFAAAAAA))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bars.forEach { bar ->
                Box(
                    modifier = Modifier.weight(1f).height(labelHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bar.label,
                        fontSize = 12.sp,
                        fontWeight = if (bar.isToday) FontWeight.ExtraBold else FontWeight.Normal,
                        color = if (bar.isToday) AccentOrange else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun GranularityTab(selected: Granularity, onSelect: (Granularity) -> Unit) {
    Box(
        modifier = Modifier
            .background(Color(0xFFF0EDE8), RoundedCornerShape(20.dp))
            .padding(2.dp)
    ) {
        Row {
            listOf(Granularity.Day, Granularity.Week, Granularity.Month).forEach { g ->
                val isSelected = g == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable { onSelect(g) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        g.name,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) TextPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarSection(state: StatsUiState, viewModel: StatsViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: date label (Day) or period navigation (Week/Month)
                if (state.granularity == Granularity.Day) {
                    Text(
                        state.selectedDateLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous",
                            tint = TextPrimary,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { viewModel.prevPeriod() }
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            state.periodHeader,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = if (state.canGoNextPeriod) TextPrimary else Color(0xFFCCBBAA),
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .let { m ->
                                    if (state.canGoNextPeriod) m.clickable { viewModel.nextPeriod() } else m
                                }
                        )
                    }
                }

                // Right: granularity tabs + add button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GranularityTab(selected = state.granularity, onSelect = { viewModel.setGranularity(it) })
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFF0EDE8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (state.granularity == Granularity.Day) {
                // Week day selector
                val today = LocalDate.now()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
                    state.weekDates.forEachIndexed { i, date ->
                        val isSelected = date == state.selectedDate
                        val isToday = date == today
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) AccentOrange else Color.Transparent)
                                .clickable { viewModel.selectDate(date) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dayLabels[i],
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                date.dayOfMonth.toString(),
                                fontSize = 14.sp,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = DividerColor)
                Spacer(modifier = Modifier.height(12.dp))

                // Session list
                if (state.selectedDateSessions.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No sessions on this day", color = TextSecondary, fontSize = 13.sp)
                    }
                } else {
                    state.selectedDateSessions.forEach { item ->
                        val tagColor = item.tag?.color ?: Color(0xFFBBAA99)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                item.timeLabel,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.width(44.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tagColor.copy(alpha = if (item.session.completed) 1f else 0.4f)),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.tag?.name ?: "Unknown",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        item.durationLabel,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Week / Month view
                if (state.periodBars.isNotEmpty()) {
                    WeekBarChart(bars = state.periodBars, maxSeconds = state.periodMaxBarSeconds)
                    Spacer(Modifier.height(16.dp))
                }

                HorizontalDivider(color = DividerColor)
                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Focus  ", color = TextSecondary, fontSize = 13.sp)
                    FocusTimeDisplay(seconds = state.periodFocusSeconds, fontSize = 18)
                }

                if (state.periodTagStats.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = DividerColor)
                    Spacer(Modifier.height(8.dp))
                    state.periodTagStats.take(4).forEachIndexed { i, stat ->
                        if (i > 0) HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 6.dp))
                        TagStatRow(stat = stat)
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No focus data for this period", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusTimeDisplay(seconds: Int, fontSize: Int = 24) {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    Row(verticalAlignment = Alignment.Bottom) {
        if (h > 0) {
            Text(
                h.toString(),
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize.sp,
                color = TextPrimary
            )
            Text(
                "h ",
                fontWeight = FontWeight.Normal,
                fontSize = (fontSize - 6).sp,
                color = TextSecondary
            )
        }
        Text(
            m.toString(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize.sp,
            color = TextPrimary
        )
        Text(
            "m",
            fontWeight = FontWeight.Normal,
            fontSize = (fontSize - 6).sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun TotalStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String = "",
    showIcon: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showIcon) {
                Text("🍅", fontSize = 22.sp)
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = TextPrimary
            )
            if (unit.isNotEmpty()) {
                Text(
                    unit,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun TagStatRow(stat: TagStat) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(stat.tag?.color ?: Color.Gray)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(stat.tag?.name ?: "Unknown", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
        }
        val h = stat.seconds / 3600
        val m = (stat.seconds % 3600) / 60
        val timeStr = when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
        Text("$timeStr · ${(stat.percentage * 100).toInt()}%", color = TextSecondary, fontSize = 13.sp)
    }
}
