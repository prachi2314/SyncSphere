package com.syncsphere.app.data.auth

/** The signed-in user, as the rest of the app sees it (no Firebase types leak out). */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)

/** Every failure the UI knows how to explain. Raw Firebase messages never reach the user. */
enum class AuthError {
    INVALID_EMAIL,
    WRONG_CREDENTIALS,
    EMAIL_ALREADY_IN_USE,
    WEAK_PASSWORD,
    USER_DISABLED,
    NETWORK,
    TOO_MANY_REQUESTS,
    UNKNOWN
}

/** Result of one auth action (sign up, log in, reset email). */
sealed interface AuthOutcome {
    data object Success : AuthOutcome
    data class Failure(val error: AuthError) : AuthOutcome
}