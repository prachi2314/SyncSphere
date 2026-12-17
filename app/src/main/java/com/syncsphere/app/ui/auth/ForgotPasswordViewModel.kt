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

data class ForgotPasswordUiState(
    val email: String = "",
    @StringRes val emailError: Int? = null,
    val isLoading: Boolean = false,
    val isLinkSent: Boolean = false,
    val submitError: AuthError? = null
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, submitError = null, isLinkSent = false)
        }
    }

    fun onSendLinkClick() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = AuthValidator.validateEmail(current.email)
        if (emailError != null) {
            _uiState.update {
                it.copy(emailError = emailError, submitError = null, isLinkSent = false)
            }
            return
        }

        _uiState.update {
            it.copy(emailError = null, submitError = null, isLinkSent = false, isLoading = true)
        }
        viewModelScope.launch {
            when (val outcome = authRepository.sendPasswordResetEmail(current.email.trim())) {
                AuthOutcome.Success ->
                    _uiState.update { it.copy(isLoading = false, isLinkSent = true) }
                is AuthOutcome.Failure ->
                    _uiState.update { it.copy(isLoading = false, submitError = outcome.error) }
            }
        }
    }
}