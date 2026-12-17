package com.syncsphere.app.data.auth

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "SyncSphereAuth"

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override fun observeCurrentUser(): Flow<AuthUser?> = callbackFlow<AuthUser?> {
        // Firebase calls this on registration and whenever the user signs in or out.
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toAuthUser())
        }
        firebaseAuth.addAuthStateListener(listener)
        // Runs when nobody collects the flow any more: removes the listener (no leaks).
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signUp(fullName: String, email: String, password: String): AuthOutcome =
        runAuthOperation("signUp") {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).awaitResult()
            result.user?.let { user -> saveDisplayName(user, fullName) }
        }

    override suspend fun signIn(email: String, password: String): AuthOutcome =
        runAuthOperation("signIn") {
            firebaseAuth.signInWithEmailAndPassword(email, password).awaitResult()
        }

    override suspend fun sendPasswordResetEmail(email: String): AuthOutcome =
        try {
            firebaseAuth.sendPasswordResetEmail(email).awaitResult()
            AuthOutcome.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthInvalidUserException) {
            // Unknown email: report success anyway so the app never reveals which emails have accounts.
            Log.i(TAG, "passwordReset: ${e.describe()}")
            AuthOutcome.Success
        } catch (e: Exception) {
            Log.w(TAG, "passwordReset failed: ${e.describe()}")
            AuthOutcome.Failure(e.toAuthError())
        }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    private suspend fun runAuthOperation(name: String, block: suspend () -> Unit): AuthOutcome =
        try {
            block()
            AuthOutcome.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Only the exception type and Firebase error code are logged, never emails or passwords.
            Log.w(TAG, "$name failed: ${e.describe()}")
            AuthOutcome.Failure(e.toAuthError())
        }

    /**
     * Saves the full name on the Firebase user.
     * NonCancellable: the screen is closed as soon as login state changes, which would otherwise
     * cancel this call before it is sent. A failure here does not undo the created account.
     */
    private suspend fun saveDisplayName(user: FirebaseUser, fullName: String) {
        withContext(NonCancellable) {
            try {
                val request = UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName)
                    .build()
                user.updateProfile(request).awaitResult()
            } catch (e: Exception) {
                Log.w(TAG, "updateProfile failed: ${e.describe()}")
            }
        }
    }
}

private fun FirebaseUser.toAuthUser(): AuthUser =
    AuthUser(uid = uid, email = email, displayName = displayName)

private fun Throwable.describe(): String =
    "${javaClass.simpleName} code=${(this as? FirebaseAuthException)?.errorCode}"

private fun Throwable.toAuthError(): AuthError = when (this) {
    // Weak-password exceptions extend InvalidCredentials, so they must be checked first.
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_ALREADY_IN_USE
    is FirebaseAuthInvalidUserException ->
        if (errorCode == "ERROR_USER_DISABLED") AuthError.USER_DISABLED else AuthError.WRONG_CREDENTIALS
    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.WRONG_CREDENTIALS
    is FirebaseNetworkException -> AuthError.NETWORK
    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
    else -> AuthError.UNKNOWN
}

/** Waits for a Firebase Task without blocking a thread. Avoids adding another library. */
private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result -> continuation.resume(result) }
    addOnFailureListener { error -> continuation.resumeWithException(error) }
    addOnCanceledListener { continuation.cancel() }
}