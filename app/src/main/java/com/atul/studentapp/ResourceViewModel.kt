package com.atul.studentapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ResourceUiState {
    object Loading : ResourceUiState()
    data class Success(val categories: List<ResourceCategory>) : ResourceUiState()
    data class Error(val message: String) : ResourceUiState()
}

class ResourceViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ResourceUiState>(ResourceUiState.Loading)
    val uiState: StateFlow<ResourceUiState> = _uiState

    init {
        fetchResources()
    }

    fun fetchResources() {
        _uiState.value = ResourceUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                ResourceUiState.Success(ResourceApi.service.getCategories())
            } catch (e: Exception) {
                ResourceUiState.Error(e.message ?: "Failed to load resources")
            }
        }
    }
}
