package com.example.universityapp.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.model.AuthSession
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "user_session")

object SessionManager {

    private val authTokenKey = stringPreferencesKey("auth_token")
    private val authRepository = AuthRepository()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    suspend fun restoreSession(context: Context) {
        val appContext = context.applicationContext
        val preferences = appContext.sessionDataStore.data.first()
        val token = preferences[authTokenKey]

        if (token.isNullOrBlank()) {
            AuthTokenStore.updateToken(null)
            _currentUser.value = null
            return
        }

        AuthTokenStore.updateToken(token)
        val restoredUser = authRepository.getCurrentUser()

        if (restoredUser == null) {
            appContext.sessionDataStore.edit { prefs ->
                prefs.remove(authTokenKey)
            }
            AuthTokenStore.updateToken(null)
        }

        _currentUser.value = restoredUser
    }

    suspend fun startSession(context: Context, session: AuthSession) {
        val appContext = context.applicationContext
        appContext.sessionDataStore.edit { preferences ->
            preferences[authTokenKey] = session.accessToken
        }
        AuthTokenStore.updateToken(session.accessToken)
        _currentUser.value = session.user
    }

    suspend fun clearSession(context: Context) {
        val appContext = context.applicationContext
        appContext.sessionDataStore.edit { preferences ->
            preferences.remove(authTokenKey)
        }
        AuthTokenStore.updateToken(null)
        _currentUser.value = null
    }
}
