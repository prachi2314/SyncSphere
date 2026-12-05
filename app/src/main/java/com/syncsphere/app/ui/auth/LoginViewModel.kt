package com.syncsphere.app.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Everything the Login screen shows. Held in memory only.
 * Never log or persist this object: it contains the password.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    /**
     * Validates the form and shows any errors.
     * Returns true only if the form is valid.
     *
     * PHASE 2: AUTHENTICATION IS NOT REAL. This only checks the form.
     * Nothing is sent to a server and nothing is saved.
     */
    fun onLoginClick(): Boolean {
        val current = _uiState.value
        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateLoginPassword(current.password)

        _uiState.update {
            it.copy(emailError = emailError, passwordError = passwordError)
        }
        return emailError == null && passwordError == null
    }
}