package com.spiderbiggen.manga.presentation.ui.profile.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class IdentifierTest {
    @Test
    fun `given an email as username when switching to registration then it moves to email`() {
        assertEquals(
            Identifier(username = "", email = "reader@example.com"),
            switch(username = " reader@example.com ", email = "", isRegistering = true),
        )
    }

    @Test
    fun `given a username or half an email when switching to registration then it stays`() {
        for (username in listOf("reader", "reader@", "@example.com", "a reader@example.com")) {
            assertUnchanged(username = username, email = "", isRegistering = true)
        }
    }

    @Test
    fun `given a filled email when switching to registration then nothing is overwritten`() {
        assertUnchanged("other@example.com", "reader@example.com", isRegistering = true)
    }

    @Test
    fun `given only an email when switching to sign in then it moves back`() {
        assertEquals(
            Identifier(username = "reader@example.com", email = ""),
            switch(username = "", email = "reader@example.com", isRegistering = false),
        )
    }

    @Test
    fun `given a username when switching to sign in then both fields stay`() {
        assertUnchanged("reader", "reader@example.com", isRegistering = false)
    }

    private fun switch(username: String, email: String, isRegistering: Boolean) =
        identifierAfterSwitch(Identifier(username, email), isRegistering)

    private fun assertUnchanged(username: String, email: String, isRegistering: Boolean) {
        assertEquals(Identifier(username, email), switch(username, email, isRegistering))
    }
}
