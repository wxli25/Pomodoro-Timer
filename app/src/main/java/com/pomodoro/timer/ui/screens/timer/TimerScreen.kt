package com.pomodoro.timer.ui.screens.timer

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.timer.ui.components.TomatoMascot
import com.pomodoro.timer.ui.theme.BadgeBackground
import com.pomodoro.timer.ui.theme.BadgeText
import com.pomodoro.timer.ui.theme.ButtonDarkBrown
import com.pomodoro.timer.ui.theme.TimerTextBrown
import com.pomodoro.timer.ui.theme.WarmCream
import com.pomodoro.timer.ui.theme.WarmWhite

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    onStartFocus: (tagId: Long) -> Unit,
    onTagClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WarmCream, WarmWhite),
                    startY = 0f,
                    endY = Float.POSITIVE_INFINITY
                )
            )
    ) {
        // Center - timer display
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Time display
            val tag = state.selectedTag
            val minutes = tag?.durationMinutes ?: 25
            Text(
                text = "%d:%02d".format(minutes, 0),
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                color = TimerTextBrown,
                letterSpacing = (-2).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tag selector
            Row(
                modifier = Modifier
                    .clickable { onTagClick() }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tag?.name ?: "Select Tag",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TimerTextBrown
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Select tag",
                    tint = Color(0xFFBBAA99),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom section
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Start Focus button
            Button(
                onClick = { state.selectedTag?.let { onStartFocus(it.id) } },
                enabled = state.selectedTag != null,
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(60.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonDarkBrown)
            ) {
                Text(
                    text = "Start Focus",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tomato mascot
            TomatoMascot(modifier = Modifier.size(64.dp))
        }
    }
}

@Composable
private fun FocusBadge(totalSeconds: Long, modifier: Modifier = Modifier) {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val timeText = "%d:%02d".format(hours, minutes)

    Row(
        modifier = modifier
            .background(BadgeBackground, RoundedCornerShape(50.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CardGiftcard,
            contentDescription = "Total focus",
            tint = BadgeText,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = timeText,
            color = BadgeText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}
