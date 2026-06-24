package com.example.universityapp.ui.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.repository.AttendanceRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AttendanceHistoryUiState(
    val isLoading: Boolean = true,
    val attendanceSummary: AttendanceSummary? = null,
    val historyItems: List<AttendanceHistoryItem> = emptyList()
)

class AttendanceHistoryViewModel(
    private val attendanceRepository: AttendanceRepository = DefaultAttendanceRepository(),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceHistoryUiState())
    val uiState: StateFlow<AttendanceHistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            val student = currentUserProvider()
            if (student?.isStudent() != true) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val summary = attendanceRepository.getAttendanceSummaryForStudent(student.id)
            val history = attendanceRepository.getAttendanceHistoryForStudent(student.id)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    attendanceSummary = summary,
                    historyItems = history
                )
            }
        }
    }
}
