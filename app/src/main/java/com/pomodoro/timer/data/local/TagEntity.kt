package com.pomodoro.timer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val colorArgb: Int,
    val durationMinutes: Int,
    val createdAt: Long = System.currentTimeMillis()
)
