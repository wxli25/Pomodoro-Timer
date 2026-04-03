package com.pomodoro.timer.ui.screens.focus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.ui.components.CircularTimer
import com.pomodoro.timer.ui.components.TomatoMascot
import com.pomodoro.timer.ui.theme.ButtonDarkBrown
import com.pomodoro.timer.ui.theme.TagYellowGreen
import com.pomodoro.timer.ui.theme.TimerTextBrown
import com.pomodoro.timer.ui.theme.WarmCream
import com.pomodoro.timer.ui.theme.WarmWhite

@Composable
fun FocusScreen(
    tag: Tag,
    viewModel: FocusViewModel,
    onFinish: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(tag) {
        viewModel.initTimer(tag)
        viewModel.startTimer()
    }

    val progress = if (state.totalDurationSeconds > 0) {
        state.remainingSeconds.toFloat() / state.totalDurationSeconds.toFloat()
    } else 1f

    val minutes = state.remainingSeconds / 60
    val seconds = state.remainingSeconds % 60

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WarmCream, WarmWhite)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Tag name
            Text(
                text = tag.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = TimerTextBrown.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Circular timer
            CircularTimer(
                progress = progress,
                color = tag.color,
                size = 260.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%02d:%02d".format(minutes, seconds),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = TimerTextBrown,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = when (state.timerState) {
                            TimerState.RUNNING -> "Focus"
                            TimerState.PAUSED -> "Paused"
                            TimerState.FINISHED -> "Done!"
                            TimerState.IDLE -> "Ready"
                        },
                        fontSize = 16.sp,
                        color = TimerTextBrown.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Stop button
                IconButton(
                    onClick = {
                        viewModel.stopTimer()
                        onFinish()
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0xFFEEDDCC), CircleShape)
                ) {
                    Icon(
                        Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = TimerTextBrown,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Pause/Resume button
                IconButton(
                    onClick = {
                        when (state.timerState) {
                            TimerState.RUNNING -> viewModel.pauseTimer()
                            TimerState.PAUSED -> viewModel.resumeTimer()
                            else -> {}
                        }
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .background(ButtonDarkBrown, CircleShape)
                ) {
                    Icon(
                        imageVector = if (state.timerState == TimerState.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.timerState == TimerState.RUNNING) "Pause" else "Resume",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            TomatoMascot(modifier = Modifier.size(56.dp))
        }
    }

    // Completion dialog
    if (state.showCompletionDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissCompletionDialog()
                onFinish()
            },
            containerColor = Color(0xFF3D2B1F),
            title = {
                Text("Focus Complete!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TomatoMascot(modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Great job! You completed a ${tag.durationMinutes}-minute focus session.",
                        color = Color(0xFFCCBBAA),
                        fontSize = 15.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissCompletionDialog()
                    onFinish()
                }) {
                    Text("Done", color = TagYellowGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
