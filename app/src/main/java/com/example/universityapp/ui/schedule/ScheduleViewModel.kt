package com.example.universityapp.ui.schedule

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.repository.ScheduleRepository
import com.example.universityapp.model.Schedule
import kotlinx.coroutines.launch

class ScheduleViewModel : ViewModel() {
    private val repository = ScheduleRepository()

    private val _scheduleItems = MutableLiveData<List<Schedule>>()
    val scheduleItems: LiveData<List<Schedule>> = _scheduleItems

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadSchedule(group: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val items = if (group != null) {
                    repository.getForGroup(group)
                } else {
                    repository.getAll()
                }
                _scheduleItems.value = items
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}