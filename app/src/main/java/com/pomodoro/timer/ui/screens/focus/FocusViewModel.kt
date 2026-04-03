package com.pomodoro.timer.ui.screens.focus

import android.os.CountDownTimer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }

data class FocusUiState(
    val tag: Tag? = null,
    val totalDurationSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val timerState: TimerState = TimerState.IDLE,
    val showCompletionDialog: Boolean = false
)

class FocusViewModel(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var countDownTimer: CountDownTimer? = null
    private var sessionStartTime: Long = 0L
    private var elapsedSeconds: Int = 0

    fun initTimer(tag: Tag) {
        val totalSeconds = tag.durationMinutes * 60
        _uiState.value = FocusUiState(
            tag = tag,
            totalDurationSeconds = totalSeconds,
            remainingSeconds = totalSeconds,
            timerState = TimerState.IDLE
        )
    }

    fun startTimer() {
        if (_uiState.value.timerState == TimerState.RUNNING) return
        sessionStartTime = System.currentTimeMillis()
        _uiState.value = _uiState.value.copy(timerState = TimerState.RUNNING)
        startCountDown(_uiState.value.remainingSeconds)
    }

    fun pauseTimer() {
        countDownTimer?.cancel()
        _uiState.value = _uiState.value.copy(timerState = TimerState.PAUSED)
    }

    fun resumeTimer() {
        _uiState.value = _uiState.value.copy(timerState = TimerState.RUNNING)
        startCountDown(_uiState.value.remainingSeconds)
    }

    fun stopTimer() {
        countDownTimer?.cancel()
        saveSession(completed = false)
        val total = _uiState.value.totalDurationSeconds
        _uiState.value = _uiState.value.copy(
            remainingSeconds = total,
            timerState = TimerState.IDLE
        )
    }

    fun dismissCompletionDialog() {
        _uiState.value = _uiState.value.copy(showCompletionDialog = false)
    }

    private fun startCountDown(seconds: Int) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val remaining = (millisUntilFinished / 1000).toInt()
                elapsedSeconds = _uiState.value.totalDurationSeconds - remaining
                _uiState.value = _uiState.value.copy(remainingSeconds = remaining)
            }

            override fun onFinish() {
                elapsedSeconds = _uiState.value.totalDurationSeconds
                _uiState.value = _uiState.value.copy(
                    remainingSeconds = 0,
                    timerState = TimerState.FINISHED,
                    showCompletionDialog = true
                )
                saveSession(completed = true)
            }
        }.start()
    }

    private fun saveSession(completed: Boolean) {
        val tag = _uiState.value.tag ?: return
        val endTime = System.currentTimeMillis()
        val duration = if (completed) _uiState.value.totalDurationSeconds else elapsedSeconds
        viewModelScope.launch {
            sessionRepository.insertSession(
                tagId = tag.id,
                startTime = sessionStartTime,
                endTime = endTime,
                durationSeconds = duration,
                completed = completed
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }

    class Factory(
        private val sessionRepository: SessionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FocusViewModel(sessionRepository) as T
        }
    }
}
