package com.syncsphere.app.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syncsphere.app.data.auth.AuthError
import com.syncsphere.app.data.auth.AuthOutcome
import com.syncsphere.app.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Held in memory only. Never log or persist this object: it contains the password. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    val isLoading: Boolean = false,
    val submitError: AuthError? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, submitError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, submitError = null) }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return // ignore repeated taps while a request is running

        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateLoginPassword(current.password)
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, submitError = null)
            }
            return
        }

        _uiState.update {
            it.copy(emailError = null, passwordError = null, submitError = null, isLoading = true)
        }
        viewModelScope.launch {
            when (val outcome = authRepository.signIn(current.email.trim(), current.password)) {
                // Success: the auth state changes and navigation leaves this screen,
                // so the loading state is deliberately left on until then.
                AuthOutcome.Success -> Unit
                is AuthOutcome.Failure ->
                    _uiState.update { it.copy(isLoading = false, submitError = outcome.error) }
            }
        }
    }
}