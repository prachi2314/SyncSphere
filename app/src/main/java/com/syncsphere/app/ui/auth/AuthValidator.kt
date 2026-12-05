package com.syncsphere.app.ui.auth

import androidx.annotation.StringRes
import com.syncsphere.app.R

/** Client-side form rules. Pure Kotlin, so it is easy to unit-test. Nothing here is saved or sent. */
object AuthValidator {

    // If you change this number, also change the "8" in the two password strings in strings.xml.
    const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    @StringRes
    fun validateName(name: String): Int? =
        if (name.isBlank()) R.string.error_name_empty else null

    @StringRes
    fun validateEmail(email: String): Int? = when {
        email.isBlank() -> R.string.error_email_empty
        !EMAIL_REGEX.matches(email.trim()) -> R.string.error_email_invalid
        else -> null
    }

    /** For Login we only check that something was typed. The real check is the server's job later. */
    @StringRes
    fun validateLoginPassword(password: String): Int? =
        if (password.isEmpty()) R.string.error_password_empty else null

    @StringRes
    fun validateSignUpPassword(password: String): Int? = when {
        password.isEmpty() -> R.string.error_password_empty
        password.length < MIN_PASSWORD_LENGTH -> R.string.error_password_too_short
        else -> null
    }

    @StringRes
    fun validateConfirmPassword(password: String, confirmPassword: String): Int? = when {
        confirmPassword.isEmpty() -> R.string.error_confirm_empty
        confirmPassword != password -> R.string.error_password_mismatch
        else -> null
    }

    @StringRes
    fun validateTerms(accepted: Boolean): Int? =
        if (accepted) null else R.string.error_terms_not_accepted
}