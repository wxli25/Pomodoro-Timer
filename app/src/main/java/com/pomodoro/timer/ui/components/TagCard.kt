package com.pomodoro.timer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.ui.theme.DarkCard
import com.pomodoro.timer.ui.theme.DarkCardSelected

@Composable
fun TagCard(
    tag: Tag,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) DarkCardSelected else DarkCard,
        label = "tagCardBg"
    )
    val textColor = if (isSelected) Color.Black else Color.White
    val subTextColor = if (isSelected) Color(0xFF444400) else Color(0xFFAAAAAA)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) tag.color.copy(alpha = 0.85f) else tag.color
                )
        )
        Spacer(modifier = Modifier.width(16.dp))
        androidx.compose.foundation.layout.Column {
            Text(
                text = tag.name,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Text(
                text = formatDuration(tag.durationMinutes),
                color = subTextColor,
                fontSize = 14.sp
            )
        }
    }
}

fun formatDuration(minutes: Int): String {
    return "%d:%02d".format(minutes, 0)
}
