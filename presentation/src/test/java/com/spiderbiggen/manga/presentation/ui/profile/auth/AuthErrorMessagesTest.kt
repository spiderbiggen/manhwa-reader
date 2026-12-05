package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthErrorMessagesTest {
    private val format = FormatAppError()

    @Test
    fun `given rejected credentials when signing in then the credentials are blamed`() {
        assertEquals(
            "Incorrect username, email or password.",
            format.forLogin(AppError.Auth.Unauthorized()),
        )
    }

    @Test
    fun `given a conflict when registering then the taken details are named`() {
        assertEquals(
            "That username or email is already taken.",
            format.forRegistration(AppError.Remote.Conflict()),
        )
    }

    @Test
    fun `given an unexplained bad request when registering then the details are blamed`() {
        assertTrue("details" in format.forRegistration(AppError.Remote.BadRequest()))
    }

    @Test
    fun `given no connection when either fails then the general message is used`() {
        val error = AppError.Remote.NoConnection()

        assertEquals(format(error), format.forLogin(error))
        assertEquals(format(error), format.forRegistration(error))
    }
}
