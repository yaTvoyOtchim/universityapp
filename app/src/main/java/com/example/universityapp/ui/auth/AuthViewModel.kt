package com.example.universityapp.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.model.AuthSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false
)

sealed interface AuthUiEffect {
    data class StartSession(val session: AuthSession) : AuthUiEffect
    data object ShowInvalidCredentials : AuthUiEffect
    data class ShowMessage(@StringRes val messageRes: Int) : AuthUiEffect
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<AuthUiEffect>()
    val effects: SharedFlow<AuthUiEffect> = _effects.asSharedFlow()

    fun login(email: String, password: String, roleFromSelection: String?) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            if (!EMAIL_REGEX.matches(email)) {
                _effects.emit(AuthUiEffect.ShowMessage(R.string.error_auth_email_invalid))
                return@launch
            }

            if (password.isBlank()) {
                _effects.emit(AuthUiEffect.ShowMessage(R.string.error_auth_password_empty))
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }

            val session = try {
                repository.login(email, password, roleFromSelection)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _effects.emit(AuthUiEffect.ShowMessage(R.string.auth_network_error))
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            if (session != null) {
                _effects.emit(AuthUiEffect.StartSession(session))
            } else {
                _effects.emit(AuthUiEffect.ShowInvalidCredentials)
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}

private val EMAIL_REGEX = Regex(
    pattern = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
    option = RegexOption.IGNORE_CASE
)
