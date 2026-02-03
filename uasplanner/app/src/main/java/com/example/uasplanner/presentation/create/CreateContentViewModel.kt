package com.example.uasplanner.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uasplanner.data.model.ContentPost
import com.example.uasplanner.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class CreateContentViewModel : ViewModel() {

    private val repository = ContentRepository()

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _platform = MutableStateFlow("Instagram")
    val platform: StateFlow<String> = _platform.asStateFlow()

    // ✅ FIX: Set default ke besok jam 9 pagi (bukan waktu sekarang)
    private val _scheduledDate = MutableStateFlow(getDefaultScheduledDate())
    val scheduledDate: StateFlow<Long> = _scheduledDate.asStateFlow()

    private val _createState = MutableStateFlow<Result<String>?>(null)
    val createState: StateFlow<Result<String>?> = _createState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ✅ Function untuk set default scheduled date (besok jam 9 pagi)
    private fun getDefaultScheduledDate(): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, 1) // Besok
        calendar.set(Calendar.HOUR_OF_DAY, 9) // Jam 9 pagi
        calendar.set(Calendar.MINUTE, 0) // Menit 0
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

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

    fun createContent() {
        if (!validateInput()) {
            _createState.value = Result.failure(Exception("Please fill all fields"))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            val content = ContentPost(
                title = _title.value,
                description = _description.value,
                platform = _platform.value,
                scheduledDate = _scheduledDate.value
            )

            val result = repository.createContent(content).first()

            _createState.value = result
            _isLoading.value = false

            if (result.isSuccess) {
                resetForm()
            }
        }
    }

    private fun validateInput(): Boolean {
        return _title.value.isNotBlank() &&
                _description.value.isNotBlank() &&
                _platform.value.isNotBlank()
    }

    fun resetForm() {
        _title.value = ""
        _description.value = ""
        _platform.value = "Instagram"
        _scheduledDate.value = getDefaultScheduledDate() // Reset ke default
    }

    fun resetCreateState() {
        _createState.value = null
    }
}