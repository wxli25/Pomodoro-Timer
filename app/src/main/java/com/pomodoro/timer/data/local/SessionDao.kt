package com.pomodoro.timer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Query("SELECT * FROM sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM sessions WHERE completed = 1")
    fun getTotalFocusSeconds(): Flow<Long>

    @Query("SELECT COUNT(*) FROM sessions WHERE completed = 1")
    fun getCompletedCount(): Flow<Int>

    @Query("SELECT * FROM sessions WHERE startTime >= :startTime ORDER BY startTime ASC")
    fun getSessionsFrom(startTime: Long): Flow<List<SessionEntity>>
}
