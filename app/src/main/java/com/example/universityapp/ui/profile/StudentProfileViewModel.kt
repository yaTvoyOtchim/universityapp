package com.example.universityapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.repository.AttendanceRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.AttendanceHistoryItem
import com.example.universityapp.model.AttendanceSummary
import com.example.universityapp.model.Grade
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentProfileUiState(
    val studentName: String = "",
    val group: String? = null,
    val grades: List<Grade> = emptyList(),
    val attendanceSummary: AttendanceSummary? = null,
    val recentAttendance: List<AttendanceHistoryItem> = emptyList()
)

class StudentProfileViewModel(
    private val gradesRepository: GradesRepository = GradesRepository(),
    private val attendanceRepository: AttendanceRepository = DefaultAttendanceRepository(),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentProfileUiState())
    val uiState: StateFlow<StudentProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            val student = currentUserProvider()
            val grades = student?.let { currentStudent ->
                gradesRepository.getGradesForUser(currentStudent.id)
            }.orEmpty()
            val attendanceSummary = student?.let { currentStudent ->
                attendanceRepository.getAttendanceSummaryForStudent(currentStudent.id)
            }
            val recentAttendance = student?.let { currentStudent ->
                attendanceRepository.getAttendanceHistoryForStudent(currentStudent.id).take(3)
            }.orEmpty()

            _uiState.update {
                it.copy(
                    studentName = student?.name.orEmpty(),
                    group = student?.group,
                    grades = grades,
                    attendanceSummary = attendanceSummary,
                    recentAttendance = recentAttendance
                )
            }
        }
    }
}
