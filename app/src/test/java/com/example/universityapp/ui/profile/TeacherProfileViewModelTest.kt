package com.example.universityapp.ui.profile

import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.GradesRepository
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TeacherProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `select group updates visible students`() = runTest {
        val teacher = AuthRepository().getUserById(5)
            ?: error("Expected teacher test user to exist")
        val viewModel = TeacherProfileViewModel(
            authRepository = AuthRepository(),
            gradesRepository = GradesRepository(),
            currentUserProvider = { teacher }
        )
        advanceUntilIdle()

        assertEquals("CS-101", viewModel.uiState.value.selectedGroup)
        assertTrue(viewModel.uiState.value.students.all { it.student.group == "CS-101" })
        assertEquals(62, viewModel.uiState.value.groupAttendanceSummary?.averageAttendancePercent)
        assertTrue(viewModel.uiState.value.atRiskStudents.isNotEmpty())
        assertEquals(AttendanceRiskLevel.HIGH, viewModel.uiState.value.atRiskStudents.first().riskLevel)

        viewModel.selectGroup("CS-102")
        advanceUntilIdle()

        assertEquals("CS-102", viewModel.uiState.value.selectedGroup)
        assertTrue(viewModel.uiState.value.students.all { it.student.group == "CS-102" })
    }

    @Test
    fun `grade validation requires subject and score`() = runTest {
        val teacher = AuthRepository().getUserById(5)
            ?: error("Expected teacher test user to exist")
        val viewModel = TeacherProfileViewModel(
            authRepository = AuthRepository(),
            gradesRepository = GradesRepository(),
            currentUserProvider = { teacher }
        )

        val validation = viewModel.validateGrade(subject = "", score = "")

        assertEquals(R.string.error_grade_subject_required, validation.subjectErrorRes)
        assertEquals(R.string.error_grade_score_required, validation.scoreErrorRes)
    }
}
