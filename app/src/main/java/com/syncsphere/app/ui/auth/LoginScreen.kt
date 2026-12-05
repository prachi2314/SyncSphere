package com.syncsphere.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syncsphere.app.R
import com.syncsphere.app.ui.components.AuthHeader
import com.syncsphere.app.ui.components.AuthScreenLayout
import com.syncsphere.app.ui.components.CustomTextField
import com.syncsphere.app.ui.components.DemoModeNotice
import com.syncsphere.app.ui.components.LinkPromptButton
import com.syncsphere.app.ui.components.PasswordTextField
import com.syncsphere.app.ui.components.PrimaryActionButton
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val authNotConnectedMessage = stringResource(R.string.auth_not_connected_message)
    val forgotPasswordMessage = stringResource(R.string.forgot_password_message)

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun submit() {
        focusManager.clearFocus()
        if (viewModel.onLoginClick()) {
            // PHASE 2: no real login happens. We only tell the user that.
            showMessage(authNotConnectedMessage)
        }
    }

    AuthScreenLayout(
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    ) {
        AuthHeader(
            title = stringResource(R.string.login_title),
            description = stringResource(R.string.login_description)
        )
        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.label_email),
            errorMessage = state.emailError?.let { stringResource(it) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.label_password),
            errorMessage = state.passwordError?.let { stringResource(it) },
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { showMessage(forgotPasswordMessage) }) {
                Text(text = stringResource(R.string.forgot_password))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        PrimaryActionButton(
            text = stringResource(R.string.login_button),
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        DemoModeNotice()
        Spacer(modifier = Modifier.height(8.dp))

        LinkPromptButton(
            prompt = stringResource(R.string.signup_prompt),
            action = stringResource(R.string.signup_action),
            onClick = onNavigateToSignUp
        )
    }
}