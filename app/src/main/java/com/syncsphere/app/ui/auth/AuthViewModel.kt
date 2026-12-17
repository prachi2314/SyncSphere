package com.syncsphere.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syncsphere.app.data.auth.AuthRepository
import com.syncsphere.app.data.auth.AuthUser
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Whether anyone is signed in. Navigation follows this. */
sealed interface AuthState {
    /** Firebase has not told us yet (app just started). */
    data object Loading : AuthState
    data class Authenticated(val user: AuthUser) : AuthState
    data object Unauthenticated : AuthState
}

/** One instance for the whole Activity. Holds the session state and handles logout. */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    // One Firebase listener for the lifetime of this ViewModel. It is removed when the
    // ViewModel is cleared (viewModelScope is cancelled, so awaitClose runs).
    val authState: StateFlow<AuthState> = authRepository.observeCurrentUser()
        .map { user -> user.toAuthState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AuthState.Loading
        )

    fun onLogoutClick() {
        authRepository.signOut()
    }
}

private fun AuthUser?.toAuthState(): AuthState =
    if (this != null) AuthState.Authenticated(this) else AuthState.Unauthenticated