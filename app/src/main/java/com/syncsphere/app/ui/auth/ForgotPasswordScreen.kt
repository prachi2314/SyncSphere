package com.syncsphere.app.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syncsphere.app.R
import com.syncsphere.app.ui.AppViewModelProvider
import com.syncsphere.app.ui.components.AuthHeader
import com.syncsphere.app.ui.components.AuthScreenLayout
import com.syncsphere.app.ui.components.CustomTextField
import com.syncsphere.app.ui.components.FormStatusMessage
import com.syncsphere.app.ui.components.PrimaryActionButton

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = state.isLoading) { }

    fun submit() {
        focusManager.clearFocus()
        viewModel.onSendLinkClick()
    }

    AuthScreenLayout(
        onBack = { if (!state.isLoading) onBack() },
        modifier = modifier
    ) {
        AuthHeader(
            title = stringResource(R.string.forgot_title),
            description = stringResource(R.string.forgot_description)
        )
        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.label_email),
            errorMessage = state.emailError?.let { stringResource(it) },
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() })
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLinkSent) {
            FormStatusMessage(message = stringResource(R.string.reset_link_sent), isError = false)
            Spacer(modifier = Modifier.height(12.dp))
        }
        state.submitError?.let { error ->
            FormStatusMessage(message = stringResource(error.toMessageRes()), isError = true)
            Spacer(modifier = Modifier.height(12.dp))
        }

        PrimaryActionButton(
            text = stringResource(R.string.send_reset_link),
            onClick = { submit() },
            isLoading = state.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
    }
}