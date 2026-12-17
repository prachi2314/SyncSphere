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

/** Held in memory only. Never log or persist this object: it contains passwords. */
data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    @StringRes val nameError: Int? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val confirmPasswordError: Int? = null,
    @StringRes val termsError: Int? = null,
    val isLoading: Boolean = false,
    val submitError: AuthError? = null
)

class SignUpViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, nameError = null, submitError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, submitError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                confirmPasswordError = null,
                submitError = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, submitError = null)
        }
    }

    fun onTermsChange(accepted: Boolean) {
        _uiState.update { it.copy(termsAccepted = accepted, termsError = null, submitError = null) }
    }

    fun onCreateAccountClick() {
        val current = _uiState.value
        if (current.isLoading) return // ignore repeated taps while a request is running

        val nameError = AuthValidator.validateName(current.fullName)
        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateSignUpPassword(current.password)
        val confirmPasswordError =
            AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)
        val termsError = AuthValidator.validateTerms(current.termsAccepted)

        val hasErrors = nameError != null || emailError != null || passwordError != null ||
                confirmPasswordError != null || termsError != null
        if (hasErrors) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    termsError = termsError,
                    submitError = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                nameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                termsError = null,
                submitError = null,
                isLoading = true
            )
        }
        viewModelScope.launch {
            val outcome = authRepository.signUp(
                fullName = current.fullName.trim(),
                email = current.email.trim(),
                password = current.password
            )
            when (outcome) {
                // Success: Firebase signs the new user in, the auth state changes and
                // navigation leaves this screen, so loading stays on until then.
                AuthOutcome.Success -> Unit
                is AuthOutcome.Failure ->
                    _uiState.update { it.copy(isLoading = false, submitError = outcome.error) }
            }
        }
    }
}