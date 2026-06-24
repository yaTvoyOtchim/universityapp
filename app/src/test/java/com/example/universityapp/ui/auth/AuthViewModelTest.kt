package com.example.universityapp.ui.auth

import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.source.UsersDataSource
import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.User
import com.example.universityapp.R
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login emits start session effect for valid student credentials`() = runTest {
        val viewModel = AuthViewModel(AuthRepository())
        val effectDeferred = async { viewModel.effects.first() }
        runCurrent()

        viewModel.login(
            email = "alice@student.edu",
            password = "password",
            roleFromSelection = "student"
        )
        advanceUntilIdle()

        val effect = effectDeferred.await()
        assertTrue(effect is AuthUiEffect.StartSession)
        assertEquals("alice@student.edu", (effect as AuthUiEffect.StartSession).session.user.email)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `login emits network message and stops loading when repository throws`() = runTest {
        val repository = AuthRepository(
            object : UsersDataSource {
                override suspend fun login(email: String, password: String, roleFromSelection: String?): AuthSession? {
                    error("Backend is unavailable")
                }

                override suspend fun getCurrentUser(): User? = null
                override suspend fun getUserById(userId: Int): User? = null
                override suspend fun getStudentsByGroup(group: String): List<User> = emptyList()
            }
        )
        val viewModel = AuthViewModel(repository)
        val effectDeferred = async { viewModel.effects.first() }
        runCurrent()

        viewModel.login(
            email = "alice@student.edu",
            password = "password",
            roleFromSelection = "student"
        )
        advanceUntilIdle()

        val effect = effectDeferred.await()
        assertTrue(effect is AuthUiEffect.ShowMessage)
        assertEquals(R.string.auth_network_error, (effect as AuthUiEffect.ShowMessage).messageRes)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
