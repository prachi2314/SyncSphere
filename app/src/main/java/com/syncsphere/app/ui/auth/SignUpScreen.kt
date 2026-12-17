package com.syncsphere.app.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syncsphere.app.R
import com.syncsphere.app.ui.AppViewModelProvider
import com.syncsphere.app.ui.components.AuthHeader
import com.syncsphere.app.ui.components.AuthScreenLayout
import com.syncsphere.app.ui.components.CustomTextField
import com.syncsphere.app.ui.components.FormStatusMessage
import com.syncsphere.app.ui.components.LinkPromptButton
import com.syncsphere.app.ui.components.PasswordTextField
import com.syncsphere.app.ui.components.PrimaryActionButton

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    // Block the system back button while a request is running.
    BackHandler(enabled = state.isLoading) { }

    fun submit() {
        focusManager.clearFocus()
        viewModel.onCreateAccountClick()
    }

    val moveToNextField = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Down) }
    )

    AuthScreenLayout(
        onBack = { if (!state.isLoading) onBack() },
        modifier = modifier
    ) {
        AuthHeader(
            title = stringResource(R.string.signup_title),
            description = stringResource(R.string.signup_description)
        )
        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField(
            value = state.fullName,
            onValueChange = viewModel::onNameChange,
            label = stringResource(R.string.label_full_name),
            errorMessage = state.nameError?.let { stringResource(it) },
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = moveToNextField
        )
        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.label_email),
            errorMessage = state.emailError?.let { stringResource(it) },
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = moveToNextField
        )
        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.label_password),
            errorMessage = state.passwordError?.let { stringResource(it) },
            helperText = stringResource(R.string.password_helper),
            enabled = !state.isLoading,
            imeAction = ImeAction.Next,
            keyboardActions = moveToNextField
        )
        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.label_confirm_password),
            errorMessage = state.confirmPasswordError?.let { stringResource(it) },
            enabled = !state.isLoading,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { submit() })
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = state.termsAccepted,
                    enabled = !state.isLoading,
                    role = Role.Checkbox,
                    onValueChange = viewModel::onTermsChange
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.termsAccepted,
                onCheckedChange = null,
                enabled = !state.isLoading
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.terms_checkbox),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        state.termsError?.let { errorRes ->
            Text(
                text = stringResource(errorRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        state.submitError?.let { error ->
            FormStatusMessage(message = stringResource(error.toMessageRes()), isError = true)
            Spacer(modifier = Modifier.height(12.dp))
        }

        PrimaryActionButton(
            text = stringResource(R.string.create_account_button),
            onClick = { submit() },
            isLoading = state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        LinkPromptButton(
            prompt = stringResource(R.string.login_prompt),
            action = stringResource(R.string.login_action),
            onClick = onNavigateToLogin
        )
    }
}