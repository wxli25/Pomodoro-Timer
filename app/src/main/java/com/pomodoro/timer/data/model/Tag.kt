package com.pomodoro.timer.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.pomodoro.timer.data.local.TagEntity

data class Tag(
    val id: Long = 0,
    val name: String,
    val color: Color,
    val durationMinutes: Int,
    val createdAt: Long = System.currentTimeMillis()
)

fun TagEntity.toTag() = Tag(
    id = id,
    name = name,
    color = Color(colorArgb),
    durationMinutes = durationMinutes,
    createdAt = createdAt
)

fun Tag.toEntity() = TagEntity(
    id = id,
    name = name,
    colorArgb = color.toArgb(),
    durationMinutes = durationMinutes,
    createdAt = createdAt
)
