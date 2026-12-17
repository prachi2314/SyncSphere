package com.syncsphere.app

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.syncsphere.app.data.auth.AuthRepository
import com.syncsphere.app.data.auth.FirebaseAuthRepository

/** Runs once when the app process starts. Owns objects shared by the whole app. */
class SyncSphereApp : Application() {

    val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(FirebaseAuth.getInstance())
    }

    override fun onCreate() {
        super.onCreate()
        // Quick check that google-services.json was found. Look for this line in Logcat.
        Log.i("SyncSphere", "Firebase initialized: ${FirebaseApp.getApps(this).isNotEmpty()}")
    }
}