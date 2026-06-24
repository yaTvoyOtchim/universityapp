package com.example.universityapp.ui.profile

import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.DefaultAttendanceRepository
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudentProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `load profile exposes student identity and grades`() = runTest {
        val student = AuthRepository().getUserById(1)
            ?: error("Expected student test user to exist")
        val viewModel = StudentProfileViewModel(
            gradesRepository = GradesRepository(),
            attendanceRepository = DefaultAttendanceRepository(),
            currentUserProvider = { student }
        )
        advanceUntilIdle()

        assertEquals(student.name, viewModel.uiState.value.studentName)
        assertEquals(student.group, viewModel.uiState.value.group)
        assertTrue(viewModel.uiState.value.grades.isNotEmpty())
        assertNotNull(viewModel.uiState.value.attendanceSummary)
        assertTrue(viewModel.uiState.value.recentAttendance.isNotEmpty())
        assertEquals(AttendanceRiskLevel.HIGH, viewModel.uiState.value.attendanceSummary?.riskLevel)
    }
}
