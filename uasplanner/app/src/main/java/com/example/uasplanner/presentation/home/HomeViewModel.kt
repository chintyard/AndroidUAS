package com.example.uasplanner.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uasplanner.data.model.ContentPost
import com.example.uasplanner.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository = ContentRepository()

    private val _contents = MutableStateFlow<List<ContentPost>>(emptyList())
    val contents: StateFlow<List<ContentPost>> = _contents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadContents()
    }

    private fun loadContents() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            repository.getUserContents().collect { result ->
                _isLoading.value = false

                result.onSuccess { contentsList ->
                    _contents.value = contentsList
                }

                result.onFailure { error ->
                    _errorMessage.value = error.message
                }
            }
        }
    }

    fun deleteContent(contentId: String) {
        viewModelScope.launch {
            repository.deleteContent(contentId).first()
        }
    }

    // ✅ TAMBAHAN BARU: Toggle Complete
    fun toggleComplete(contentId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleComplete(contentId, isCompleted).first()
        }
    }

    fun retryLoading() {
        loadContents()
    }
}