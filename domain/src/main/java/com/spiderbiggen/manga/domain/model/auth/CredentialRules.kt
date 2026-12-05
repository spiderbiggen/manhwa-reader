package com.spiderbiggen.manga.domain.model.auth

import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import java.text.Normalizer

/** The requirements the server puts on new credentials, so that they can be checked up front. */
object CredentialRules {
    val usernameLength = ValidationError.Length(min = 3, max = 20)
    val passwordLength = ValidationError.Length(min = 12, max = null)

    /** What can be checked before sending a new password. The server has more reasons to refuse. */
    val passwordRules: List<ValidationError.Length> = listOf(passwordLength)

    private val emailPattern = Regex("""[^@\s]+@[^@\s]+""")

    fun isValidUsername(username: String): Boolean = username.hasLength(usernameLength)

    /** Deliberately lenient, the server has the final say on what an email address is. */
    fun isValidEmail(email: String): Boolean = emailPattern.matches(email)

    fun unmetPasswordRules(password: String): List<ValidationError> {
        // The server counts the normalized form. What gets sent stays exactly as typed.
        val normalized = Normalizer.normalize(password, Normalizer.Form.NFC)
        return if (normalized.hasLength(passwordLength)) emptyList() else passwordRules
    }

    // The server counts characters, not UTF-16 code units.
    private fun String.hasLength(rule: ValidationError.Length): Boolean {
        val length = codePointCount(0, length)
        return length >= rule.min && length <= (rule.max ?: Int.MAX_VALUE)
    }
}
