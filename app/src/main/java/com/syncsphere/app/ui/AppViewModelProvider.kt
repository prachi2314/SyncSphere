package com.syncsphere.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.syncsphere.app.SyncSphereApp
import com.syncsphere.app.ui.auth.AuthViewModel
import com.syncsphere.app.ui.auth.ForgotPasswordViewModel
import com.syncsphere.app.ui.auth.LoginViewModel
import com.syncsphere.app.ui.auth.SignUpViewModel

/** Builds ViewModels that need the repository (manual dependency injection). */
object AppViewModelProvider {

    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AuthViewModel(syncSphereApp().authRepository) }
        initializer { LoginViewModel(syncSphereApp().authRepository) }
        initializer { SignUpViewModel(syncSphereApp().authRepository) }
        initializer { ForgotPasswordViewModel(syncSphereApp().authRepository) }
    }
}

private fun CreationExtras.syncSphereApp(): SyncSphereApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SyncSphereApp