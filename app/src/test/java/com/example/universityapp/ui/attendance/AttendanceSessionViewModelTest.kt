package com.example.universityapp.ui.attendance

import androidx.lifecycle.SavedStateHandle
import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.source.InMemoryAttendanceDataSource
import com.example.universityapp.model.AttendanceStatus
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceSessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `mark all present fills only unmarked students`() = runTest {
        val teacher = AuthRepository().getUserById(5)
            ?: error("Expected teacher test user to exist")
        val repository = DefaultAttendanceRepository(
            attendanceDataSource = InMemoryAttendanceDataSource()
        )
        val viewModel = AttendanceSessionViewModel(
            savedStateHandle = SavedStateHandle(mapOf("scheduleId" to 1)),
            repository = repository,
            currentUserProvider = { teacher }
        )
        advanceUntilIdle()
        viewModel.markAttendance(studentId = 1, status = AttendanceStatus.LATE)
        advanceUntilIdle()

        val effectDeferred = async {
            viewModel.effects.first {
                it is AttendanceSessionUiEffect.ShowMessage &&
                    it.messageRes == R.string.attendance_all_present_done
            }
        }
        runCurrent()

        viewModel.markAllPresent()
        advanceUntilIdle()

        val effect = effectDeferred.await()
        val statusesByStudentId = viewModel.uiState.value.students.associate { it.studentId to it.status }

        assertTrue(effect is AttendanceSessionUiEffect.ShowMessage)
        assertEquals(2, viewModel.uiState.value.markedCount)
        assertEquals(AttendanceStatus.LATE, statusesByStudentId[1])
        assertEquals(AttendanceStatus.PRESENT, statusesByStudentId[2])
    }
}
