package com.syncsphere.app.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Everything the Sign Up screen shows. Held in memory only.
 * Never log or persist this object: it contains passwords.
 */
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
    @StringRes val termsError: Int? = null
)

class SignUpViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, nameError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        // Changing the password also makes an old "do not match" message out of date.
        _uiState.update {
            it.copy(password = value, passwordError = null, confirmPasswordError = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun onTermsChange(accepted: Boolean) {
        _uiState.update { it.copy(termsAccepted = accepted, termsError = null) }
    }

    /**
     * Validates the whole form and shows any errors.
     * Returns true only if every field is valid.
     *
     * PHASE 2: NO ACCOUNT IS CREATED. This only checks the form.
     * Nothing is sent to a server and nothing is saved.
     */
    fun onCreateAccountClick(): Boolean {
        val current = _uiState.value
        val nameError = AuthValidator.validateName(current.fullName)
        val emailError = AuthValidator.validateEmail(current.email)
        val passwordError = AuthValidator.validateSignUpPassword(current.password)
        val confirmPasswordError =
            AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)
        val termsError = AuthValidator.validateTerms(current.termsAccepted)

        _uiState.update {
            it.copy(
                nameError = nameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
                termsError = termsError
            )
        }

        return nameError == null &&
                emailError == null &&
                passwordError == null &&
                confirmPasswordError == null &&
                termsError == null
    }
}