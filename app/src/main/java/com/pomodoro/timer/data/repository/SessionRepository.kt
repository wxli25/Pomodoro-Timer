package com.pomodoro.timer.data.repository

import com.pomodoro.timer.data.local.SessionDao
import com.pomodoro.timer.data.local.SessionEntity
import kotlinx.coroutines.flow.Flow

class SessionRepository(private val sessionDao: SessionDao) {

    suspend fun insertSession(
        tagId: Long?,
        startTime: Long,
        endTime: Long,
        durationSeconds: Int,
        completed: Boolean
    ): Long = sessionDao.insertSession(
        SessionEntity(
            tagId = tagId,
            startTime = startTime,
            endTime = endTime,
            durationSeconds = durationSeconds,
            completed = completed
        )
    )

    fun getTotalFocusSeconds(): Flow<Long> = sessionDao.getTotalFocusSeconds()

    fun getCompletedCount(): Flow<Int> = sessionDao.getCompletedCount()

    fun getSessionsFrom(startTime: Long): Flow<List<SessionEntity>> =
        sessionDao.getSessionsFrom(startTime)
}
