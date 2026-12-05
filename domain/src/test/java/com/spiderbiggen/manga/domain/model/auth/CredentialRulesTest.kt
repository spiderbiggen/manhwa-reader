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
    fun `given passwords around the minimum when checked then 12 characters are needed`() {
        assertEquals(CredentialRules.passwordRules, unmet("abcdefghijk"))
        assertEquals(none, unmet("abcdefghijkl"))
    }

    @Test
    fun `given only lowercase letters or spaces when long enough then nothing else is needed`() {
        assertEquals(none, unmet("correct horse battery staple"))
        assertEquals(none, unmet(" ".repeat(12)))
    }

    @Test
    fun `given decomposed characters when checked then their composed form is counted`() {
        val decomposed = "e\u0301"

        assertEquals(CredentialRules.passwordRules, unmet(decomposed.repeat(11)))
        assertEquals(none, unmet(decomposed.repeat(12)))
    }

    @Test
    fun `given emoji when checked then each counts once`() {
        assertEquals(CredentialRules.passwordRules, unmet("😀".repeat(11)))
        assertEquals(none, unmet("😀".repeat(12)))
    }

    private val none = emptyList<ValidationError>()

    private fun unmet(password: String) = CredentialRules.unmetPasswordRules(password)
}
