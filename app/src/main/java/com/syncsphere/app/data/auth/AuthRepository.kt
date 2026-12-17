package com.syncsphere.app.data.auth

import kotlinx.coroutines.flow.Flow

/** The only door to authentication. UI code talks to this, never to Firebase directly. */
interface AuthRepository {

    /** Emits the current user (or null) right away, then again on every sign-in or sign-out. */
    fun observeCurrentUser(): Flow<AuthUser?>

    suspend fun signUp(fullName: String, email: String, password: String): AuthOutcome

    suspend fun signIn(email: String, password: String): AuthOutcome

    suspend fun sendPasswordResetEmail(email: String): AuthOutcome

    fun signOut()
}