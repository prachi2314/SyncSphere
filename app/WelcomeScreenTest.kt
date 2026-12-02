package com.syncsphere.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syncsphere.app.ui.theme.SyncSphereTheme
import com.syncsphere.app.ui.welcome.WelcomeScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun welcomeScreen_showsBrandingAndActions() {
        composeTestRule.setContent {
            SyncSphereTheme {
                WelcomeScreen(onGetStarted = {}, onLogIn = {})
            }
        }

        composeTestRule.onNodeWithText("SyncSphere").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Your projects. Your people. One workspace.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Get Started").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Already have an account? Log in")
            .assertIsDisplayed()
    }

    @Test
    fun tappingButtons_invokesCallbacks() {
        var getStartedClicks = 0
        var logInClicks = 0

        composeTestRule.setContent {
            SyncSphereTheme {
                WelcomeScreen(
                    onGetStarted = { getStartedClicks++ },
                    onLogIn = { logInClicks++ }
                )
            }
        }

        composeTestRule.onNodeWithText("Get Started").performClick()
        composeTestRule.onNodeWithText("Already have an account? Log in").performClick()

        assertEquals(1, getStartedClicks)
        assertEquals(1, logInClicks)
    }
}