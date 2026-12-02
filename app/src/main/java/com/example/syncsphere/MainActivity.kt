package com.syncsphere.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.syncsphere.app.ui.theme.SyncSphereTheme
import com.syncsphere.app.ui.welcome.WelcomeScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyncSphereTheme {
                WelcomeScreen(
                    onGetStarted = ::showComingSoonMessage,
                    onLogIn = ::showComingSoonMessage
                )
            }
        }
    }

    private fun showComingSoonMessage() {
        Toast.makeText(this, R.string.coming_soon_message, Toast.LENGTH_SHORT).show()
    }
}