package com.syncsphere.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.syncsphere.app.ui.auth.LoginScreen
import com.syncsphere.app.ui.auth.SignUpScreen
import com.syncsphere.app.ui.welcome.WelcomeScreen

@Composable
fun SyncSphereNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME,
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
                }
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
    }
}

/** Opens a screen on top of the current one. launchSingleTop stops double-tap duplicates. */
private fun NavController.navigateTo(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Switches between Login and Sign Up by REPLACING the current screen,
 * so the back stack stays [Welcome, current] instead of growing.
 */
private fun NavController.switchAuthScreen(to: String, replacing: String) {
    navigate(to) {
        popUpTo(replacing) { inclusive = true }
        launchSingleTop = true
    }
}

/**
 * Goes back only if the current screen is fully visible (RESUMED).
 * Prevents a fast double-tap on Back from popping two screens.
 */
private fun NavController.goBack() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        popBackStack()
    }
}