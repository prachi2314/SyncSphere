package com.syncsphere.app.ui.auth

import androidx.annotation.StringRes
import com.syncsphere.app.R
import com.syncsphere.app.data.auth.AuthError

/** Turns an [AuthError] into a friendly, safe message. */
@StringRes
fun AuthError.toMessageRes(): Int = when (this) {
    AuthError.INVALID_EMAIL -> R.string.error_email_invalid
    AuthError.WRONG_CREDENTIALS -> R.string.auth_error_wrong_credentials
    AuthError.EMAIL_ALREADY_IN_USE -> R.string.auth_error_email_in_use
    AuthError.WEAK_PASSWORD -> R.string.auth_error_weak_password
    AuthError.USER_DISABLED -> R.string.auth_error_user_disabled
    AuthError.NETWORK -> R.string.auth_error_network
    AuthError.TOO_MANY_REQUESTS -> R.string.auth_error_too_many_requests
    AuthError.UNKNOWN -> R.string.auth_error_unknown
}