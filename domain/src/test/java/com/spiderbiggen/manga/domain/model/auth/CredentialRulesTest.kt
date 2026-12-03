package com.spiderbiggen.manga.domain.model.auth

import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialRulesTest {
    @Test
    fun `given usernames around the length limits when validated then only 3 to 20 pass`() {
        assertFalse(CredentialRules.isValidUsername("ab"))
        assertTrue(CredentialRules.isValidUsername("abc"))
        assertTrue(CredentialRules.isValidUsername("a".repeat(20)))
        assertFalse(CredentialRules.isValidUsername("a".repeat(21)))
    }

    @Test
    fun `given characters outside the basic plane when validated then each counts once`() {
        assertTrue(CredentialRules.isValidUsername("😀".repeat(20)))
        assertFalse(CredentialRules.isValidUsername("😀".repeat(2)))
    }

    @Test
    fun `given email addresses when validated then they need a local part and a domain`() {
        assertTrue(CredentialRules.isValidEmail("reader@example.com"))
        assertFalse(CredentialRules.isValidEmail("reader"))
        assertFalse(CredentialRules.isValidEmail("@example.com"))
        assertFalse(CredentialRules.isValidEmail("reader@"))
        assertFalse(CredentialRules.isValidEmail("rea der@example.com"))
        assertFalse(CredentialRules.isValidEmail("a@b@c"))
    }

    @Test
    fun `given an empty password when checked then every rule is unmet`() {
        assertEquals(CredentialRules.passwordRules, CredentialRules.unmetPasswordRules(""))
    }

    @Test
    fun `given a strong password when checked then no rule is unmet`() {
        assertEquals(emptyList<ValidationError>(), CredentialRules.unmetPasswordRules("Passw0rd!"))
    }

    @Test
    fun `given only ascii letters and digits when checked then a special character is missing`() {
        assertEquals(
            listOf(ValidationError.Special),
            CredentialRules.unmetPasswordRules("Passw0rds"),
        )
    }

    @Test
    fun `given a non ascii letter when checked then it counts as special`() {
        assertEquals(
            emptyList<ValidationError>(),
            CredentialRules.unmetPasswordRules("Passw0rdé"),
        )
    }
}
