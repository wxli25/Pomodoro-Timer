package com.pomodoro.timer.ui.screens.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.data.preferences.UserPreferences
import com.pomodoro.timer.data.repository.SessionRepository
import com.pomodoro.timer.data.repository.TagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerUiState(
    val selectedTag: Tag? = null,
    val totalFocusSeconds: Long = 0L
)

class TimerViewModel(
    private val tagRepository: TagRepository,
    private val sessionRepository: SessionRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _allTags = tagRepository.getAllTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTagId = userPreferences.selectedTagId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _totalFocusSeconds = sessionRepository.getTotalFocusSeconds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val uiState: StateFlow<TimerUiState> = combine(
        _allTags, _selectedTagId, _totalFocusSeconds
    ) { tags, selectedId, totalSeconds ->
        val selected = if (selectedId != null) tags.find { it.id == selectedId } else tags.firstOrNull()
        TimerUiState(selectedTag = selected, totalFocusSeconds = totalSeconds)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TimerUiState())

    class Factory(
        private val tagRepository: TagRepository,
        private val sessionRepository: SessionRepository,
        private val userPreferences: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TimerViewModel(tagRepository, sessionRepository, userPreferences) as T
        }
    }
}
