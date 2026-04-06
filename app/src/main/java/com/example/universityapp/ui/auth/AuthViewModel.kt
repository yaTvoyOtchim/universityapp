package com.example.universityapp.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.model.User
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<User>>()
    val loginResult: LiveData<Result<User>> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, password: String, roleFromSelection: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            val user = repository.login(email, password, roleFromSelection)
            if (user != null) {
                _loginResult.value = Result.success(user)
            } else {
                _loginResult.value = Result.failure(Exception("Invalid credentials or role"))
            }
            _isLoading.value = false
        }
    }
}
