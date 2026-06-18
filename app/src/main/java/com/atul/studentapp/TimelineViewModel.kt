package com.atul.studentapp

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TimelineUiState {
    object Loading : TimelineUiState()
    data class Success(val timelines: List<TimelineItem>) : TimelineUiState()
    data class Error(val message: String) : TimelineUiState()
}

class TimelineViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("studentapp", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow<TimelineUiState>(TimelineUiState.Loading)
    val uiState: StateFlow<TimelineUiState> = _uiState

    private val _pinnedIds = MutableStateFlow(
        prefs.getStringSet("pinned_timelines", emptySet())?.toSet() ?: emptySet()
    )
    val pinnedIds: StateFlow<Set<String>> = _pinnedIds

    init {
        fetchTimelines()
    }

    fun fetchTimelines() {
        _uiState.value = TimelineUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val timelines = TimelineApi.service.getTimelines()
                TimelineUiState.Success(timelines)
            } catch (e: Exception) {
                TimelineUiState.Error(e.message ?: "Failed to load timelines")
            }
        }
    }

    fun togglePin(id: String) {
        val updated = _pinnedIds.value.toMutableSet()
        if (id in updated) updated.remove(id) else updated.add(id)
        prefs.edit().putStringSet("pinned_timelines", updated).apply()
        _pinnedIds.value = updated
    }
}
