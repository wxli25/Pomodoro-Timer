package com.pomodoro.timer.ui.screens.tags

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pomodoro.timer.data.model.Tag
import com.pomodoro.timer.data.preferences.UserPreferences
import com.pomodoro.timer.data.repository.TagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TagsUiState(
    val tags: List<Tag> = emptyList(),
    val selectedTagId: Long? = null
)

class TagsViewModel(
    private val tagRepository: TagRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _tags = tagRepository.getAllTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTagId = userPreferences.selectedTagId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val uiState: StateFlow<TagsUiState> = combine(_tags, _selectedTagId) { tags, selectedId ->
        TagsUiState(tags = tags, selectedTagId = selectedId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TagsUiState())

    fun selectTag(tag: Tag) {
        viewModelScope.launch {
            userPreferences.setSelectedTagId(tag.id)
        }
    }

    fun addTag(name: String, durationMinutes: Int, color: Color) {
        viewModelScope.launch {
            val newTag = Tag(name = name, color = color, durationMinutes = durationMinutes)
            val id = tagRepository.insertTag(newTag)
            userPreferences.setSelectedTagId(id)
        }
    }

    fun deleteTag(tag: Tag) {
        viewModelScope.launch {
            tagRepository.deleteTag(tag)
            // If deleted tag was selected, clear selection
            if (_selectedTagId.value == tag.id) {
                val remaining = _tags.value.firstOrNull { it.id != tag.id }
                if (remaining != null) {
                    userPreferences.setSelectedTagId(remaining.id)
                }
            }
        }
    }

    class Factory(
        private val tagRepository: TagRepository,
        private val userPreferences: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TagsViewModel(tagRepository, userPreferences) as T
        }
    }
}
