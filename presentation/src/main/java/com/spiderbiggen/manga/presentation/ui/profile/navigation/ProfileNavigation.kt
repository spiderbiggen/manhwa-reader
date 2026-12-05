package com.spiderbiggen.manga.presentation.ui.profile.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.navigation.popUpToInclusive
import com.spiderbiggen.manga.presentation.ui.changelog.navigation.navigateToChangelog
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.AuthRoute
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.authDestination
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.navigateToAuth
import com.spiderbiggen.manga.presentation.ui.profile.overview.ProfileNavigationActions
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.ProfileOverviewRoute
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.navigateToProfileOverview
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.profileOverviewDestination
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordRoute
import com.spiderbiggen.manga.presentation.ui.profile.password.changePasswordDestination
import com.spiderbiggen.manga.presentation.ui.profile.password.navigateToChangePassword
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState

fun NavBackStack<NavKey>.navigateToProfile(state: ProfileState) {
    if (state is ProfileState.Authenticated) navigateToProfileOverview() else navigateToAuth()
}

fun EntryProviderScope<NavKey>.profile(
    backStack: NavBackStack<NavKey>,
    snackbarHostState: SnackbarHostState,
) {
    profileOverviewDestination(
        snackbarHostState = snackbarHostState,
        navigation =
            ProfileNavigationActions(
                onBack = { backStack.popUpToInclusive<ProfileOverviewRoute>() },
                onChangePassword = { backStack.navigateToChangePassword() },
                onChangelog = { backStack.navigateToChangelog() },
                onSignedOut = { backStack[backStack.lastIndex] = AuthRoute },
            ),
    )
    changePasswordDestination(
        onBackClick = {
            val _ = backStack.remove(ChangePasswordRoute)
        }
    )
    authDestination(
        onBackClick = { backStack.removeLastOrNull() },
        onSuccess = { backStack[backStack.lastIndex] = ProfileOverviewRoute },
    )
}
