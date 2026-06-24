package com.example.universityapp.ui.schedule

import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.ScheduleRepository
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `teacher state switches schedule when selected group changes`() = runTest {
        val teacher = AuthRepository().getUserById(5)
            ?: error("Expected teacher test user to exist")
        val viewModel = ScheduleViewModel(
            repository = ScheduleRepository(),
            currentUserProvider = { teacher }
        )

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isTeacher)
        assertEquals("CS-101", viewModel.uiState.value.selectedGroup)
        assertTrue(viewModel.uiState.value.scheduleItems.all { it.group == "CS-101" })

        viewModel.selectGroup("CS-102")
        advanceUntilIdle()

        assertEquals("CS-102", viewModel.uiState.value.selectedGroup)
        assertTrue(viewModel.uiState.value.scheduleItems.all { it.group == "CS-102" })
    }

    @Test
    fun `validation requires selected group and non blank fields`() = runTest {
        val teacher = AuthRepository().getUserById(5)
            ?: error("Expected teacher test user to exist")
        val viewModel = ScheduleViewModel(
            repository = ScheduleRepository(),
            currentUserProvider = { teacher }
        )
        advanceUntilIdle()

        val validation = viewModel.validateSchedule(
            subject = "",
            time = "",
            teacher = "",
            room = "",
            group = null
        )

        assertEquals(R.string.error_schedule_subject_required, validation.subjectErrorRes)
        assertEquals(R.string.error_schedule_time_required, validation.timeErrorRes)
        assertEquals(R.string.error_schedule_teacher_required, validation.teacherErrorRes)
        assertEquals(R.string.error_schedule_room_required, validation.roomErrorRes)
        assertEquals(R.string.error_schedule_group_required, validation.groupErrorRes)
    }
}
