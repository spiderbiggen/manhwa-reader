package com.spiderbiggen.manga.presentation.ui.profile.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationValidationTest {
    @Test
    fun `given complete details when validated then the form is valid`() {
        assertTrue(validateRegistration("reader", "reader@example.com", "correct horse").isValid)
    }

    @Test
    fun `given no email address when validated then the form is still valid`() {
        assertTrue(validateRegistration("reader", "  ", "correct horse").isValid)
    }

    @Test
    fun `given spaces around the email address when validated then they are ignored`() {
        assertTrue(validateRegistration("reader", " reader@example.com ", "correct horse").isValid)
    }

    @Test
    fun `given a short username when validated then the form is invalid`() {
        val validation = validateRegistration("ab", "", "correct horse")

        assertFalse(validation.isUsernameValid)
        assertFalse(validation.isValid)
    }

    @Test
    fun `given a malformed email address when validated then the form is invalid`() {
        assertFalse(validateRegistration("reader", "reader", "correct horse").isValid)
    }

    @Test
    fun `given a weak password when validated then the form is invalid`() {
        val validation = validateRegistration("reader", "", "password")

        assertFalse(validation.isPasswordValid)
        assertFalse(validation.isValid)
    }
}
