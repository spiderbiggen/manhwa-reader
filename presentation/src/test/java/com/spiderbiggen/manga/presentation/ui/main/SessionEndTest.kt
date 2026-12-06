package com.spiderbiggen.manga.presentation.ui.main

import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.AuthRoute
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.ProfileOverviewRoute
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordRoute
import com.spiderbiggen.manga.presentation.ui.series.list.navigation.SeriesListRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionEndTest {
    @Test
    fun `given a screen without an account when the session ends then signing in is offered`() {
        assertEquals(SessionEndResponse.OfferSignIn, sessionEndResponse(SeriesListRoute))
    }

    @Test
    fun `given the change password screen when the session ends then it is left`() {
        assertEquals(SessionEndResponse.LeaveScreen, sessionEndResponse(ChangePasswordRoute))
    }

    @Test
    fun `given the profile or signing in when the session ends then nothing is offered`() {
        assertEquals(SessionEndResponse.None, sessionEndResponse(ProfileOverviewRoute))
        assertEquals(SessionEndResponse.None, sessionEndResponse(AuthRoute))
    }

    @Test
    fun `given an ended session when observed then it is passed on once`() = runBlocking {
        val viewModel = SessionEndViewModel(FakeSessionEndNotice(pending = true))

        withTimeout(5_000) { viewModel.ended.first() }

        assertNull(withTimeoutOrNull(100) { viewModel.ended.first() })
    }
}
