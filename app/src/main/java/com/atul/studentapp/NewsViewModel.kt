package com.atul.studentapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class NewsUiState {
    object Loading : NewsUiState()
    data class Success(val news: List<NewsItem>) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}

class NewsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState

    init {
        fetchNews()
    }

    fun fetchNews() {
        _uiState.value = NewsUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val news = NewsApi.service.getNews()
                NewsUiState.Success(news)
            } catch (e: Exception) {
                NewsUiState.Error(e.message ?: "Failed to load news")
            }
        }
    }
}
