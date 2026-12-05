package com.spiderbiggen.manga.data.usecase.auth

import arrow.core.raise.Raise
import arrow.core.raise.catch
import com.spiderbiggen.manga.data.usecase.toAppError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

private const val CHANGE_REQUIRED = "change_required"

/** Runs a request to the authentication endpoints, which explain some of their refusals. */
internal suspend inline fun <A> Raise<AppError>.authRequest(request: () -> A): A =
    catch({ request() }) { raise(it.toAuthError()) }

internal suspend fun Throwable.toAuthError(): AppError {
    if (this !is ClientRequestException) return toAppError()
    return when (response.status) {
        HttpStatusCode.BadRequest -> invalidInput(rejections(), this) ?: toAppError()
        HttpStatusCode.Forbidden -> {
            val isRequired = rejections()["password"].orEmpty().any { it.code == CHANGE_REQUIRED }
            if (isRequired) AppError.Auth.PasswordChangeRequired(this) else toAppError()
        }
        else -> toAppError()
    }
}

private data class Rejection(val code: String, val min: Int?, val max: Int?)

/** The reasons given per field, read leniently: anything unexpected is left out. */
private suspend fun ClientRequestException.rejections(): Map<String, List<Rejection>> {
    val body =
        try {
            Json.parseToJsonElement(response.bodyAsText())
        } catch (_: SerializationException) {
            null
        }
    val fields = (body as? JsonObject)?.get("errors") as? JsonObject
    return fields.orEmpty().mapValues { (_, reasons) ->
        (reasons as? JsonArray).orEmpty().mapNotNull { it.toRejection() }
    }
}

private fun JsonElement.toRejection(): Rejection? {
    val reason = this as? JsonObject
    val params = reason?.get("params") as? JsonObject
    return (reason?.get("code") as? JsonPrimitive)?.contentOrNull?.let { code ->
        Rejection(
            code = code,
            min = (params?.get("min") as? JsonPrimitive)?.intOrNull,
            max = (params?.get("max") as? JsonPrimitive)?.intOrNull,
        )
    }
}

private fun invalidInput(
    rejections: Map<String, List<Rejection>>,
    cause: Throwable,
): AppError.Auth.Invalid? {
    fun errorsFor(field: String, length: ValidationError.Length?) =
        rejections[field].orEmpty().map { it.toValidationError(length) }

    val invalid =
        AppError.Auth.Invalid(
            username = errorsFor("username", CredentialRules.usernameLength),
            email = errorsFor("email", null),
            password = errorsFor("password", CredentialRules.passwordLength),
            cause = cause,
        )
    return invalid.takeUnless {
        it.username.isEmpty() && it.email.isEmpty() && it.password.isEmpty()
    }
}

/** [length] is what the field needs, for a refusal that doesn't repeat it. */
private fun Rejection.toValidationError(length: ValidationError.Length?): ValidationError =
    when (code) {
        "length" ->
            if (length == null) ValidationError.Unknown(code)
            else ValidationError.Length(min ?: length.min, max ?: length.max)
        "context" -> ValidationError.Context
        "pattern" -> ValidationError.Pattern
        "breached" -> ValidationError.Breached
        "unchanged" -> ValidationError.Unchanged
        else -> ValidationError.Unknown(code)
    }
