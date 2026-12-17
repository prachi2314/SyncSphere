package com.syncsphere.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.syncsphere.app.R
import com.syncsphere.app.ui.AppViewModelProvider
import com.syncsphere.app.ui.auth.AuthState
import com.syncsphere.app.ui.auth.AuthViewModel
import com.syncsphere.app.ui.auth.ForgotPasswordScreen
import com.syncsphere.app.ui.auth.LoginScreen
import com.syncsphere.app.ui.auth.SignUpScreen
import com.syncsphere.app.ui.home.HomeScreen
import com.syncsphere.app.ui.welcome.WelcomeScreen

/**
 * Root of the UI. Waits until Firebase reports the session state, so a logged-in user
 * never sees the Welcome screen flash on app start.
 */
@Composable
fun SyncSphereNavHost(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val authState by authViewModel.authState.collectAsState()

    if (authState is AuthState.Loading) {
        SessionLoadingScreen(modifier = modifier)
    } else {
        AppNavigation(authViewModel = authViewModel, modifier = modifier)
    }
}

@Composable
private fun AppNavigation(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val authState by authViewModel.authState.collectAsState()
    val navController = rememberNavController()

    // Chosen once: where the app starts depends on whether a session was restored.
    val startDestination = remember {
        if (authState is AuthState.Authenticated) Routes.HOME else Routes.WELCOME
    }

    // Moves between the signed-in and signed-out parts of the app when the session changes.
    LaunchedEffect(authState) {
        navController.syncWithAuthState(authState)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigateTo(Routes.SIGN_UP) },
                onLogIn = { navController.navigateTo(Routes.LOGIN) }
            )
        }

        composable(route = Routes.LOGIN) {
            LoginScreen(
                onBack = { navController.goBack() },
                onNavigateToSignUp = {
                    navController.switchAuthScreen(to = Routes.SIGN_UP, replacing = Routes.LOGIN)
                },
                onForgotPassword = { navController.navigateTo(Routes.FORGOT_PASSWORD) }
            )
        }

        composable(route = Routes.SIGN_UP) {
            SignUpScreen(
                onBack = { navController.goBack() },
                onNavigateToLogin = {
                    navController.switchAuthScreen(to = Routes.LOGIN, replacing = Routes.SIGN_UP)
                }
            )
        }

        composable(route = Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(onBack = { navController.goBack() })
        }

        composable(route = Routes.HOME) {
            val currentState by authViewModel.authState.collectAsState()
            HomeScreen(
                userEmail = (currentState as? AuthState.Authenticated)?.user?.email,
                onLogout = authViewModel::onLogoutClick
            )
        }
    }
}

@Composable
private fun SessionLoadingScreen(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics { contentDescription = description }
        )
    }
}

/**
 * Signed in but not on Home → go Home. Signed out but on Home → go to Welcome.
 * The whole back stack is cleared, so Back can never return to Login or Sign Up after
 * signing in, or to Home after logging out. Does nothing if already in the right place.
 */
private fun NavController.syncWithAuthState(authState: AuthState) {
    val onHome = currentDestination?.route == Routes.HOME
    val target = when {
        authState is AuthState.Authenticated && !onHome -> Routes.HOME
        authState is AuthState.Unauthenticated && onHome -> Routes.WELCOME
        else -> return
    }
    navigate(target) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** Opens a screen on top of the current one. launchSingleTop stops double-tap duplicates. */
private fun NavController.navigateTo(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

/** Switches between Login and Sign Up by REPLACING the current screen. */
private fun NavController.switchAuthScreen(to: String, replacing: String) {
    navigate(to) {
        popUpTo(replacing) { inclusive = true }
        launchSingleTop = true
    }
}

/** Goes back only if the current screen is fully visible, so a double-tap can't pop twice. */
private fun NavController.goBack() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        popBackStack()
    }
}