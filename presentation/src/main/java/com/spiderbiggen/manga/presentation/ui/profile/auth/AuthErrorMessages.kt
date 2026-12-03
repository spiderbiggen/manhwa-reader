package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.presentation.usecases.FormatAppError

/** Explains a failed sign in. The server doesn't tell an unknown account from a wrong password. */
internal fun FormatAppError.forLogin(error: AppError): String =
    when (error) {
        is AppError.Auth.Unauthorized -> "Incorrect username, email or password."
        else -> invoke(error)
    }

/** Explains a failed registration, in terms of what the server can reject about it. */
internal fun FormatAppError.forRegistration(error: AppError): String =
    when (error) {
        is AppError.Remote.Conflict -> "That username or email is already taken."
        is AppError.Remote.BadRequest ->
            "Those details weren't accepted. Check your email address, or try another password: " +
                "this one may have appeared in a data breach."
        else -> invoke(error)
    }
