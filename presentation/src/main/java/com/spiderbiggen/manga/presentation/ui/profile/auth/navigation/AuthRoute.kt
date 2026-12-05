package com.spiderbiggen.manga.presentation.ui.profile.auth.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthScreen
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable data object AuthRoute : NavKey

fun NavBackStack<NavKey>.navigateToAuth() {
    add(AuthRoute)
}

fun EntryProviderScope<NavKey>.authDestination(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
) {
    entry<AuthRoute> {
        AuthScreen(
            viewModel = koinViewModel(),
            onBackClick = onBackClick,
            onSuccess = onSuccess,
        )
    }
}
