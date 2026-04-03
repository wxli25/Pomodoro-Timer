package com.pomodoro.timer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [TagEntity::class, SessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tagDao(): TagDao
    abstract fun sessionDao(): SessionDao
}
