package com.example.universityapp.ui.profile

import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `logout emits effect and switches button state`() = runTest {
        val student = AuthRepository().getUserById(1)
            ?: error("Expected student test user to exist")
        val viewModel = ProfileViewModel(currentUserProvider = { student })
        val effectDeferred = async { viewModel.effects.first() }
        runCurrent()

        viewModel.logout()
        advanceUntilIdle()

        assertTrue(effectDeferred.await() is ProfileUiEffect.Logout)
        assertTrue(viewModel.uiState.value.isLoggingOut)
    }
}
