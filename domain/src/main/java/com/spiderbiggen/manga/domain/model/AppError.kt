package com.spiderbiggen.manga.domain.model

import arrow.core.NonEmptyList
import kotlin.time.Duration

sealed class AppError(override val message: String? = null, override val cause: Throwable? = null) :
    Throwable(message, cause) {

    data class Multi(val errors: NonEmptyList<AppError>) :
        AppError(message = errors.joinToString("\n") { it.message ?: it.toString() })

    sealed class Remote(message: String? = null, cause: Throwable? = null) :
        AppError(message, cause) {

        data class BadRequest(override val cause: Throwable? = null) : Remote("Bad Request", cause)

        data class NotFound(override val cause: Throwable? = null) :
            Remote("Resource Not Found", cause)

        data class NoConnection(override val cause: Throwable? = null) :
            Remote("No Connection", cause)

        data class Conflict(override val cause: Throwable? = null) : Remote("Conflict", cause)

        /**
         * Refused for having been tried too often. [retryAfter] is how long, when the server says.
         */
        data class TooManyRequests(
            val retryAfter: Duration? = null,
            override val cause: Throwable? = null,
        ) : Remote("Too Many Requests", cause)

        /** Fall back http error */
        data class Http(
            val code: Int,
            val httpMessage: String?,
            override val cause: Throwable? = null,
        ) : Remote("HTTP $code: $httpMessage", cause)

        /** Fall back io error */
        data class Io(override val cause: Throwable) : Remote(cause.message, cause)
    }

    sealed class Database(message: String? = null, cause: Throwable? = null) :
        AppError(message, cause) {
        data class Io(override val cause: Throwable) : Database(cause.message, cause)
    }

    sealed class Auth(message: String? = null, cause: Throwable? = null) : Remote(message, cause) {
        data class Unauthorized(override val cause: Throwable? = null) : Auth("Unauthorized", cause)

        data class Forbidden(override val cause: Throwable? = null) : Auth("Forbidden", cause)

        /** The account was created, but signing in to it didn't finish. */
        data class SignInRequired(override val cause: Throwable? = null) :
            Auth("Sign In Required", cause)

        /** The password is right, but has to be replaced before it signs the user in. */
        data class PasswordChangeRequired(override val cause: Throwable? = null) :
            Auth("Password Change Required", cause)

        /** The password given as the current one isn't it. */
        data class WrongPassword(override val cause: Throwable? = null) :
            Auth("Wrong Password", cause)

        /** The session is over, so the user is signed out and has to sign in again. */
        data class SessionExpired(override val cause: Throwable? = null) :
            Auth("Session Expired", cause)

        data class Invalid(
            val username: List<ValidationError> = emptyList(),
            val email: List<ValidationError> = emptyList(),
            val password: List<ValidationError> = emptyList(),
            override val cause: Throwable? = null,
        ) : Auth("Invalid Credentials", cause)

        sealed interface ValidationError {
            data class Length(val min: Int, val max: Int?) : ValidationError

            /** Made up of the username, the email address or the name of the service. */
            data object Context : ValidationError

            /** A repeated or sequential pattern. */
            data object Pattern : ValidationError

            /** Found in a known data breach. */
            data object Breached : ValidationError

            /** The same as the password it should replace. */
            data object Unchanged : ValidationError

            /** A reason this version of the app doesn't know about. */
            data class Unknown(val code: String) : ValidationError
        }
    }

    data class Unknown(override val cause: Throwable) : AppError(cause.message, cause)
}
