package com.example.universityapp.ui.schedule

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.R
import com.example.universityapp.data.repository.ScheduleRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.Schedule
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StudentScheduleMode {
    TODAY,
    SUBJECTS
}

data class ScheduleUiState(
    val isTeacher: Boolean = false,
    val canManageSchedule: Boolean = false,
    val groups: List<String> = emptyList(),
    val selectedGroup: String? = null,
    val teacherName: String = "",
    val scheduleItems: List<Schedule> = emptyList(),
    val subjects: List<String> = emptyList(),
    val studentMode: StudentScheduleMode = StudentScheduleMode.TODAY
)

data class ScheduleValidationResult(
    @StringRes val subjectErrorRes: Int? = null,
    @StringRes val timeErrorRes: Int? = null,
    @StringRes val teacherErrorRes: Int? = null,
    @StringRes val roomErrorRes: Int? = null,
    @StringRes val groupErrorRes: Int? = null
) {
    val isValid: Boolean
        get() = subjectErrorRes == null &&
            timeErrorRes == null &&
            teacherErrorRes == null &&
            roomErrorRes == null &&
            groupErrorRes == null
}

sealed interface ScheduleUiEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : ScheduleUiEffect
}

class ScheduleViewModel(
    private val repository: ScheduleRepository = ScheduleRepository(),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ScheduleUiEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<ScheduleUiEffect> = _effects.asSharedFlow()

    init {
        refreshSchedule()
    }

    fun refreshSchedule() {
        viewModelScope.launch {
            val currentUser = currentUserProvider()
            val isTeacher = currentUser?.isTeacher() == true
            val selectedGroup = _uiState.value.selectedGroup
                ?: if (isTeacher) {
                    currentUser?.managedGroups?.firstOrNull()
                } else {
                    currentUser?.group
                }

            applyScheduleState(
                currentUser = currentUser,
                isTeacher = isTeacher,
                selectedGroup = selectedGroup
            )
        }
    }

    fun selectGroup(group: String?) {
        viewModelScope.launch {
            val currentUser = currentUserProvider()
            applyScheduleState(
                currentUser = currentUser,
                isTeacher = currentUser?.isTeacher() == true,
                selectedGroup = group
            )
        }
    }

    fun selectStudentMode(mode: StudentScheduleMode) {
        _uiState.update { currentState ->
            if (currentState.isTeacher) {
                currentState
            } else {
                currentState.copy(studentMode = mode)
            }
        }
    }

    fun validateSchedule(
        subject: String,
        time: String,
        teacher: String,
        room: String,
        group: String?
    ): ScheduleValidationResult {
        return ScheduleValidationResult(
            subjectErrorRes = if (subject.isBlank()) R.string.error_schedule_subject_required else null,
            timeErrorRes = when {
                time.isBlank()             -> R.string.error_schedule_time_required
                !TIME_SLOT_REGEX.matches(time) -> R.string.error_schedule_time_format
                else                       -> null
            },
            teacherErrorRes = if (teacher.isBlank()) R.string.error_schedule_teacher_required else null,
            roomErrorRes = if (room.isBlank()) R.string.error_schedule_room_required else null,
            groupErrorRes = if (group.isNullOrBlank()) R.string.error_schedule_group_required else null
        )
    }

    companion object {
        // Accepts "HH:MM-HH:MM", e.g. "09:00-10:30"
        private val TIME_SLOT_REGEX = Regex("""^\d{2}:\d{2}-\d{2}:\d{2}$"""
        )
    }

    fun addSchedule(item: Schedule) {
        viewModelScope.launch {
            if (!canManageSchedule()) {
                _effects.emit(ScheduleUiEffect.ShowMessage(R.string.error_schedule_manage_denied))
                return@launch
            }

            if (!validateSchedule(item.subject, item.time, item.teacher, item.room, item.group).isValid) {
                _effects.emit(ScheduleUiEffect.ShowMessage(R.string.validation_fix_fields))
                return@launch
            }

            repository.add(item)
            refreshSchedule()
        }
    }

    fun updateSchedule(item: Schedule) {
        viewModelScope.launch {
            if (!canManageSchedule()) {
                _effects.emit(ScheduleUiEffect.ShowMessage(R.string.error_schedule_manage_denied))
                return@launch
            }

            if (!validateSchedule(item.subject, item.time, item.teacher, item.room, item.group).isValid) {
                _effects.emit(ScheduleUiEffect.ShowMessage(R.string.validation_fix_fields))
                return@launch
            }

            repository.update(item)
            refreshSchedule()
        }
    }

    fun deleteSchedule(scheduleId: Int) {
        viewModelScope.launch {
            if (!canManageSchedule()) {
                _effects.emit(ScheduleUiEffect.ShowMessage(R.string.error_schedule_manage_denied))
                return@launch
            }

            repository.delete(scheduleId)
            refreshSchedule()
        }
    }

    private suspend fun applyScheduleState(
        currentUser: User?,
        isTeacher: Boolean,
        selectedGroup: String?
    ) {
        val items = selectedGroup?.let { repository.getForGroup(it) }.orEmpty()

        _uiState.update { currentState ->
            currentState.copy(
                isTeacher = isTeacher,
                canManageSchedule = isTeacher,
                groups = if (isTeacher) currentUser?.managedGroups.orEmpty() else emptyList(),
                selectedGroup = selectedGroup,
                teacherName = currentUser?.name.orEmpty(),
                scheduleItems = items,
                subjects = items.map { it.subject }.distinct(),
                studentMode = if (isTeacher) StudentScheduleMode.TODAY else currentState.studentMode
            )
        }
    }

    private fun canManageSchedule(): Boolean = currentUserProvider()?.isTeacher() == true
}
