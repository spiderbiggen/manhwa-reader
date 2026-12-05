package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.AuthRoute
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.ProfileOverviewRoute
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordRoute

/** What to do about an ended session, which depends on the screen that is shown. */
internal enum class SessionEndResponse {
    /** The screen works without an account, so signing in again is only offered. */
    OfferSignIn,
    /** The screen needs an account, and leaving it for the profile leads to signing in. */
    LeaveScreen,
    /** The screen already leads to signing in, or is it. */
    None,
}

internal fun sessionEndResponse(shown: NavKey?): SessionEndResponse =
    when (shown) {
        ChangePasswordRoute -> SessionEndResponse.LeaveScreen
        ProfileOverviewRoute,
        AuthRoute -> SessionEndResponse.None
        else -> SessionEndResponse.OfferSignIn
    }
