package com.example.universityapp.ui.profile

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.R
import com.example.universityapp.data.repository.AttendanceRepository
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.Grade
import com.example.universityapp.model.GroupAttendanceSummary
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeacherStudentUiModel(
    val student: User,
    val attendancePercent: Int = 0,
    val riskLevel: AttendanceRiskLevel = AttendanceRiskLevel.LOW,
    val totalAttendanceSessions: Int = 0
)

data class TeacherProfileUiState(
    val teacherName: String = "",
    val managedGroups: List<String> = emptyList(),
    val selectedGroup: String? = null,
    val students: List<TeacherStudentUiModel> = emptyList(),
    val groupAttendanceSummary: GroupAttendanceSummary? = null,
    val atRiskStudents: List<TeacherStudentUiModel> = emptyList()
)

private data class TeacherAttendanceAnalytics(
    val students: List<TeacherStudentUiModel> = emptyList(),
    val groupAttendanceSummary: GroupAttendanceSummary? = null,
    val atRiskStudents: List<TeacherStudentUiModel> = emptyList()
)

data class GradeValidationResult(
    @StringRes val subjectErrorRes: Int? = null,
    @StringRes val scoreErrorRes: Int? = null
) {
    val isValid: Boolean
        get() = subjectErrorRes == null && scoreErrorRes == null
}

sealed interface TeacherProfileUiEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : TeacherProfileUiEffect
}

class TeacherProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val gradesRepository: GradesRepository = GradesRepository(),
    private val attendanceRepository: AttendanceRepository = DefaultAttendanceRepository(
        authRepository = authRepository
    ),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeacherProfileUiState())
    val uiState: StateFlow<TeacherProfileUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<TeacherProfileUiEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<TeacherProfileUiEffect> = _effects.asSharedFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            val teacher = currentUserProvider()
            val managedGroups = teacher?.managedGroups.orEmpty()
            val selectedGroup = _uiState.value.selectedGroup
                ?.takeIf { it in managedGroups }
                ?: managedGroups.firstOrNull()
            val analytics = loadAttendanceAnalytics(selectedGroup)

            _uiState.update {
                it.copy(
                    teacherName = teacher?.name.orEmpty(),
                    managedGroups = managedGroups,
                    selectedGroup = selectedGroup,
                    students = analytics.students,
                    groupAttendanceSummary = analytics.groupAttendanceSummary,
                    atRiskStudents = analytics.atRiskStudents
                )
            }
        }
    }

    fun selectGroup(group: String?) {
        viewModelScope.launch {
            val managedGroups = currentUserProvider()?.managedGroups.orEmpty()
            val selectedGroup = group?.takeIf { it in managedGroups }
            val analytics = loadAttendanceAnalytics(selectedGroup)
            _uiState.update {
                it.copy(
                    selectedGroup = selectedGroup,
                    students = analytics.students,
                    groupAttendanceSummary = analytics.groupAttendanceSummary,
                    atRiskStudents = analytics.atRiskStudents
                )
            }
        }
    }

    fun validateGrade(subject: String, score: String): GradeValidationResult {
        val scoreInt = score.trim().toIntOrNull()
        return GradeValidationResult(
            subjectErrorRes = if (subject.isBlank()) R.string.error_grade_subject_required else null,
            scoreErrorRes = when {
                score.isBlank()                    -> R.string.error_grade_score_required
                scoreInt == null || scoreInt !in 1..5 -> R.string.error_grade_score_invalid
                else                               -> null
            }
        )
    }

    suspend fun getGradesForStudent(studentId: Int): List<Grade> {
        if (!canManageGradesForStudent(studentId)) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.error_grade_manage_denied))
            return emptyList()
        }

        return gradesRepository.getGradesForUser(studentId)
    }

    suspend fun addGrade(studentId: Int, grade: Grade): List<Grade> {
        if (!canManageGradesForStudent(studentId)) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.error_grade_manage_denied))
            return getGradesForStudentSafely(studentId)
        }
        if (!validateGrade(grade.subject, grade.score).isValid) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.validation_fix_fields))
            return getGradesForStudentSafely(studentId)
        }

        gradesRepository.addGrade(studentId, grade)
        return getGradesForStudentSafely(studentId)
    }

    suspend fun updateGrade(studentId: Int, grade: Grade): List<Grade> {
        if (!canManageGradesForStudent(studentId)) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.error_grade_manage_denied))
            return getGradesForStudentSafely(studentId)
        }
        if (!validateGrade(grade.subject, grade.score).isValid) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.validation_fix_fields))
            return getGradesForStudentSafely(studentId)
        }

        gradesRepository.updateGrade(studentId, grade)
        return getGradesForStudentSafely(studentId)
    }

    suspend fun deleteGrade(studentId: Int, gradeId: Int): List<Grade> {
        if (!canManageGradesForStudent(studentId)) {
            _effects.tryEmit(TeacherProfileUiEffect.ShowMessage(R.string.error_grade_manage_denied))
            return getGradesForStudentSafely(studentId)
        }

        gradesRepository.deleteGrade(studentId, gradeId)
        return getGradesForStudentSafely(studentId)
    }

    private suspend fun getGradesForStudentSafely(studentId: Int): List<Grade> {
        return gradesRepository.getGradesForUser(studentId)
    }

    private suspend fun canManageGradesForStudent(studentId: Int): Boolean {
        val teacher = currentUserProvider()
        if (teacher?.isTeacher() != true) return false

        val student = authRepository.getUserById(studentId) ?: return false
        return student.isStudent() && student.group in teacher.managedGroups
    }

    private suspend fun loadAttendanceAnalytics(group: String?): TeacherAttendanceAnalytics {
        if (group == null) return TeacherAttendanceAnalytics()

        val students = authRepository.getStudentsByGroup(group).sortedBy { it.name }
        val insightsByStudentId = attendanceRepository.getAttendanceInsightsForGroup(group)
            .associateBy { it.studentId }
        val studentUiModels = students.map { student ->
            val summary = insightsByStudentId[student.id]?.attendanceSummary
            TeacherStudentUiModel(
                student = student,
                attendancePercent = summary?.attendancePercent ?: 0,
                riskLevel = summary?.riskLevel ?: AttendanceRiskLevel.LOW,
                totalAttendanceSessions = summary?.totalSessions ?: 0
            )
        }
        val atRiskStudents = studentUiModels
            .filter { it.totalAttendanceSessions > 0 && it.riskLevel != AttendanceRiskLevel.LOW }
            .sortedWith(
                compareBy<TeacherStudentUiModel> { it.riskLevel.teacherSortPriority }
                    .thenBy { it.attendancePercent }
                    .thenBy { it.student.name }
            )

        return TeacherAttendanceAnalytics(
            students = studentUiModels,
            groupAttendanceSummary = attendanceRepository.getGroupAttendanceSummary(group),
            atRiskStudents = atRiskStudents
        )
    }
}

private val AttendanceRiskLevel.teacherSortPriority: Int
    get() = when (this) {
        AttendanceRiskLevel.HIGH -> 0
        AttendanceRiskLevel.MEDIUM -> 1
        AttendanceRiskLevel.LOW -> 2
    }
