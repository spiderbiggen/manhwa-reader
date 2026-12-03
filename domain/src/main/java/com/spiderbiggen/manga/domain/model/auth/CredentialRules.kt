package com.spiderbiggen.manga.domain.model.auth

import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError

/** The requirements the server puts on new credentials, so that they can be checked up front. */
object CredentialRules {
    val usernameLength = ValidationError.Length(min = 3, max = 20)
    val passwordLength = ValidationError.Length(min = 8, max = null)

    val passwordRules: List<ValidationError> =
        listOf(
            passwordLength,
            ValidationError.Uppercase,
            ValidationError.Lowercase,
            ValidationError.Numeric,
            ValidationError.Special,
        )

    private val emailPattern = Regex("""[^@\s]+@[^@\s]+""")

    fun isValidUsername(username: String): Boolean = username.satisfies(usernameLength)

    /** Deliberately lenient, the server has the final say on what an email address is. */
    fun isValidEmail(email: String): Boolean = emailPattern.matches(email)

    fun unmetPasswordRules(password: String): List<ValidationError> = passwordRules.filterNot {
        password.satisfies(it)
    }

    private fun String.satisfies(rule: ValidationError): Boolean =
        when (rule) {
            // The server counts characters, not UTF-16 code units.
            is ValidationError.Length -> {
                val length = codePointCount(0, length)
                length >= rule.min && length <= (rule.max ?: Int.MAX_VALUE)
            }
            ValidationError.Uppercase -> any { it.isUpperCase() }
            ValidationError.Lowercase -> any { it.isLowerCase() }
            ValidationError.Numeric -> any { it.isDigit() }
            // Anything but an ASCII letter or digit, which includes spaces and accented letters.
            ValidationError.Special -> any { it !in 'a'..'z' && it !in 'A'..'Z' && it !in '0'..'9' }
        }
}
