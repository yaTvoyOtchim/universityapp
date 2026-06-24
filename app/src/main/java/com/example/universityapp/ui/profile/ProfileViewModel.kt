package com.example.universityapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val currentUser: User? = null,
    val isTeacher: Boolean = false,
    val isLoggingOut: Boolean = false
)

sealed interface ProfileUiEffect {
    data object Logout : ProfileUiEffect
}

class ProfileViewModel(
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ProfileUiEffect>()
    val effects: SharedFlow<ProfileUiEffect> = _effects.asSharedFlow()

    init {
        refreshProfile()
    }

    fun refreshProfile() {
        val currentUser = currentUserProvider()
        _uiState.update {
            it.copy(
                currentUser = currentUser,
                isTeacher = currentUser?.isTeacher() == true
            )
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            _effects.emit(ProfileUiEffect.Logout)
        }
    }

    fun onLogoutHandled() {
        _uiState.update {
            it.copy(
                currentUser = null,
                isTeacher = false,
                isLoggingOut = false
            )
        }
    }
}
