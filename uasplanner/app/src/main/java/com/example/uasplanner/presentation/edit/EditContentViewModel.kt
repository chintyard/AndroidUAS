package com.example.uasplanner.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uasplanner.data.model.ContentPost
import com.example.uasplanner.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditContentViewModel : ViewModel() {

    private val repository = ContentRepository()

    private val _contentId = MutableStateFlow("")

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _platform = MutableStateFlow("Instagram")
    val platform: StateFlow<String> = _platform.asStateFlow()

    private val _scheduledDate = MutableStateFlow(System.currentTimeMillis())
    val scheduledDate: StateFlow<Long> = _scheduledDate.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateState = MutableStateFlow<Result<Unit>?>(null)
    val updateState: StateFlow<Result<Unit>?> = _updateState.asStateFlow()

    private val _deleteState = MutableStateFlow<Result<Unit>?>(null)
    val deleteState: StateFlow<Result<Unit>?> = _deleteState.asStateFlow()

    // ================= LOAD =================
    fun loadContent(contentId: String) {
        if (contentId.isBlank()) {
            _updateState.value = Result.failure(Exception("Invalid content ID"))
            return
        }

        _contentId.value = contentId

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val result = repository.getContentById(contentId).first()

                result.onSuccess { content ->
                    _title.value = content.title
                    _description.value = content.description
                    _platform.value = content.platform
                    _scheduledDate.value = content.scheduledDate
                }

                result.onFailure {
                    _updateState.value = Result.failure(it)
                }

            } catch (e: Exception) {
                _updateState.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ================= UPDATE =================
    fun updateContent() {
        if (!validateInput()) {
            _updateState.value = Result.failure(Exception("Please fill all fields"))
            return
        }

        if (_contentId.value.isBlank()) {
            _updateState.value = Result.failure(Exception("Content ID not found"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val content = ContentPost(
                    id = _contentId.value,
                    title = _title.value,
                    description = _description.value,
                    platform = _platform.value,
                    scheduledDate = _scheduledDate.value
                )

                val result = repository.updateContent(content).first()

                _updateState.value = result

            } catch (e: Exception) {
                _updateState.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ================= DELETE =================
    fun deleteContent() {
        if (_contentId.value.isBlank()) {
            _deleteState.value = Result.failure(Exception("Content ID not found"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val result = repository.deleteContent(_contentId.value).first()
                _deleteState.value = result

            } catch (e: Exception) {
                _deleteState.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ================= INPUT =================
    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }

    fun onDescriptionChange(newDescription: String) {
        _description.value = newDescription
    }

    fun onPlatformChange(newPlatform: String) {
        _platform.value = newPlatform
    }

    fun onScheduledDateChange(newDate: Long) {
        _scheduledDate.value = newDate
    }

    // ================= UTIL =================
    private fun validateInput(): Boolean {
        return _title.value.isNotBlank() &&
                _description.value.isNotBlank() &&
                _platform.value.isNotBlank()
    }

    fun resetUpdateState() {
        _updateState.value = null
    }

    fun resetDeleteState() {
        _deleteState.value = null
    }
}
