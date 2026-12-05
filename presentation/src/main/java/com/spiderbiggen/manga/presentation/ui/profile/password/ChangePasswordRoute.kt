package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.profile.ProfileCoversViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable data object ChangePasswordRoute : NavKey

fun NavBackStack<NavKey>.navigateToChangePassword() {
    add(ChangePasswordRoute)
}

fun EntryProviderScope<NavKey>.changePasswordDestination(onBackClick: () -> Unit) {
    entry<ChangePasswordRoute> {
        val coversViewModel: ProfileCoversViewModel = koinViewModel()
        val covers by coversViewModel.covers.collectAsStateWithLifecycle()
        ChangePasswordScreen(
            viewModel = koinViewModel(),
            covers = covers,
            onBackClick = onBackClick,
            onDone = onBackClick,
        )
    }
}
