package com.example.universityapp.ui.attendance

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.R
import com.example.universityapp.data.repository.AttendanceRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceSession
import com.example.universityapp.model.AttendanceSessionState
import com.example.universityapp.model.GroupAttendanceSummary
import com.example.universityapp.model.AttendanceSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AttendanceStudentUiModel(
    val studentId: Int,
    val studentName: String,
    val group: String,
    val status: AttendanceStatus? = null,
    val attendancePercent: Int = 0,
    val riskLevel: AttendanceRiskLevel = AttendanceRiskLevel.LOW,
    val totalAttendanceSessions: Int = 0
)

data class AttendanceSessionUiState(
    val isLoading: Boolean = true,
    val subject: String = "",
    val group: String = "",
    val lessonDate: String = "",
    val sessionId: Int? = null,
    val isClosed: Boolean = false,
    val students: List<AttendanceStudentUiModel> = emptyList(),
    val groupSummary: GroupAttendanceSummary? = null,
    val atRiskStudentsLabel: String = ""
) {
    val markedCount: Int
        get() = students.count { it.status != null }

    val totalCount: Int
        get() = students.size
}

sealed interface AttendanceSessionUiEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : AttendanceSessionUiEffect
    data object NavigateBack : AttendanceSessionUiEffect
}

class AttendanceSessionViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: AttendanceRepository = DefaultAttendanceRepository(),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    constructor(savedStateHandle: SavedStateHandle) : this(
        savedStateHandle = savedStateHandle,
        repository = DefaultAttendanceRepository(),
        currentUserProvider = { SessionManager.currentUser.value }
    )

    private val scheduleId: Int = savedStateHandle["scheduleId"] ?: -1

    private val _uiState = MutableStateFlow(AttendanceSessionUiState())
    val uiState: StateFlow<AttendanceSessionUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<AttendanceSessionUiEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<AttendanceSessionUiEffect> = _effects.asSharedFlow()

    init {
        loadSession()
    }

    fun markAttendance(studentId: Int, status: AttendanceStatus) {
        viewModelScope.launch {
            val sessionId = _uiState.value.sessionId ?: return@launch
            if (_uiState.value.isClosed) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_already_closed))
                return@launch
            }
            val currentStudent = _uiState.value.students.firstOrNull { it.studentId == studentId }
            if (currentStudent == null) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_student_not_found))
                return@launch
            }
            if (currentStudent.status == status) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_status_already_selected))
                return@launch
            }

            try {
                repository.markAttendance(
                    sessionId = sessionId,
                    studentId = studentId,
                    status = status,
                    source = AttendanceSource.MANUAL
                )
            } catch (exception: IllegalArgumentException) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_action_not_allowed))
                return@launch
            } catch (exception: IllegalStateException) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_already_closed))
                return@launch
            }
            val updatedSession = repository.getSession(sessionId) ?: return@launch
            bindSession(updatedSession)
        }
    }

    fun markAllPresent() {
        viewModelScope.launch {
            val sessionId = _uiState.value.sessionId ?: return@launch
            val state = _uiState.value
            if (state.isClosed) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_already_closed))
                return@launch
            }

            val unmarkedStudents = state.students.filter { it.status == null }
            if (unmarkedStudents.isEmpty()) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_all_students_marked))
                return@launch
            }

            try {
                unmarkedStudents.forEach { student ->
                    repository.markAttendance(
                        sessionId = sessionId,
                        studentId = student.studentId,
                        status = AttendanceStatus.PRESENT,
                        source = AttendanceSource.MANUAL
                    )
                }
            } catch (exception: IllegalArgumentException) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_action_not_allowed))
                return@launch
            } catch (exception: IllegalStateException) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_already_closed))
                return@launch
            }

            val updatedSession = repository.getSession(sessionId) ?: return@launch
            bindSession(updatedSession)
            _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_all_present_done))
        }
    }

    fun closeSession() {
        viewModelScope.launch {
            val sessionId = _uiState.value.sessionId ?: return@launch
            if (_uiState.value.isClosed) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_already_closed))
                return@launch
            }

            val closedSession = repository.closeSession(sessionId) ?: return@launch
            bindSession(closedSession)
            _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_session_closed_message))
        }
    }

    private fun loadSession() {
        viewModelScope.launch {
            val currentUser = currentUserProvider()
            if (currentUser?.isTeacher() != true) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_access_denied))
                _effects.emit(AttendanceSessionUiEffect.NavigateBack)
                return@launch
            }

            val session = repository.startOrResumeSession(
                scheduleId = scheduleId,
                teacherId = currentUser.id
            )

            if (session == null) {
                _effects.emit(AttendanceSessionUiEffect.ShowMessage(R.string.attendance_open_failed))
                _effects.emit(AttendanceSessionUiEffect.NavigateBack)
                return@launch
            }

            bindSession(session)
        }
    }

    private suspend fun bindSession(session: AttendanceSession) {
        val insightsByStudentId = repository.getAttendanceInsightsForGroup(session.group)
            .associateBy { it.studentId }
        val recordsByStudentId = repository.getRecordsForSession(session.id).associateBy { it.studentId }
        val studentItems = repository.getStudentsForSession(session)
            .sortedBy { it.name }
            .map { student ->
                val insight = insightsByStudentId[student.id]
                AttendanceStudentUiModel(
                    studentId = student.id,
                    studentName = student.name,
                    group = student.group.orEmpty(),
                    status = recordsByStudentId[student.id]?.status,
                    attendancePercent = insight?.attendanceSummary?.attendancePercent ?: 0,
                    riskLevel = insight?.attendanceSummary?.riskLevel ?: AttendanceRiskLevel.LOW,
                    totalAttendanceSessions = insight?.attendanceSummary?.totalSessions ?: 0
                )
            }
        val groupSummary = repository.getGroupAttendanceSummary(session.group)
        val atRiskStudentsLabel = studentItems
            .filter { it.totalAttendanceSessions > 0 && it.riskLevel != AttendanceRiskLevel.LOW }
            .sortedWith(
                compareBy<AttendanceStudentUiModel> { it.riskLevel.sessionSortPriority }
                    .thenBy { it.attendancePercent }
                    .thenBy { it.studentName }
            )
            .joinToString(separator = ", ") { "${it.studentName} (${it.attendancePercent}%)" }

        _uiState.update {
            it.copy(
                isLoading = false,
                subject = session.subject,
                group = session.group,
                lessonDate = session.lessonDate,
                sessionId = session.id,
                isClosed = session.state == AttendanceSessionState.CLOSED,
                students = studentItems,
                groupSummary = groupSummary,
                atRiskStudentsLabel = atRiskStudentsLabel
            )
        }
    }
}

private val AttendanceRiskLevel.sessionSortPriority: Int
    get() = when (this) {
        AttendanceRiskLevel.HIGH -> 0
        AttendanceRiskLevel.MEDIUM -> 1
        AttendanceRiskLevel.LOW -> 2
    }
