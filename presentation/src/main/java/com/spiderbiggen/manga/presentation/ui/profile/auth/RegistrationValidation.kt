package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.runtime.Immutable
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toImmutableSet

/** What is still wrong with the registration form. */
@Immutable
internal data class RegistrationValidation(
    val isUsernameValid: Boolean,
    val isEmailValid: Boolean,
    val unmetPasswordRules: ImmutableSet<ValidationError>,
) {
    val isPasswordValid: Boolean
        get() = unmetPasswordRules.isEmpty()

    val isValid: Boolean
        get() = isUsernameValid && isEmailValid && isPasswordValid
}

/** The email address is optional, so leaving it empty is fine. */
internal fun validateRegistration(
    username: String,
    email: String,
    password: String,
): RegistrationValidation =
    RegistrationValidation(
        isUsernameValid = CredentialRules.isValidUsername(username),
        isEmailValid = email.isBlank() || CredentialRules.isValidEmail(email.trim()),
        unmetPasswordRules = CredentialRules.unmetPasswordRules(password).toImmutableSet(),
    )
