package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError

/** Why the server refused a new password, with what to do about it. */
internal fun passwordRejection(errors: List<ValidationError>): String =
    when (val error = errors.firstOrNull()) {
        is ValidationError.Length -> "Use at least ${error.min} characters."
        ValidationError.Context ->
            "Too close to your username, email or the app name. Try an unrelated phrase."
        ValidationError.Pattern ->
            "Repeated or sequential characters are easy to guess. Try a longer passphrase."
        ValidationError.Breached ->
            "This password has appeared in a data breach. Choose one you haven't used anywhere."
        ValidationError.Unchanged -> "That's your current password. Choose a different one."
        is ValidationError.Unknown,
        null -> "That password wasn't accepted. Try a longer passphrase."
    }

internal fun usernameRejection(errors: List<ValidationError>): String? =
    errors.firstOrNull()?.let { error ->
        if (error is ValidationError.Length && error.max != null) {
            "Use ${error.min} to ${error.max} characters."
        } else {
            "That username wasn't accepted. Try another one."
        }
    }

internal fun emailRejection(errors: List<ValidationError>): String? =
    errors.firstOrNull()?.let { "That email address wasn't accepted." }
