package com.spiderbiggen.manga.presentation.usecases

import com.spiderbiggen.manga.domain.model.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatAppErrorTest {
    @Test
    fun `given a created account that isn't signed in when formatted then signing in is asked for`() {
        assertEquals(
            "Your account was created, but signing in failed. Please sign in.",
            FormatAppError()(AppError.Auth.SignInRequired()),
        )
    }
}
