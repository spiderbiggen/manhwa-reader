package com.spiderbiggen.manga.presentation.ui.profile.overview.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.profile.ProfileCoversViewModel
import com.spiderbiggen.manga.presentation.ui.profile.overview.ProfileNavigationActions
import com.spiderbiggen.manga.presentation.ui.profile.overview.ProfileOverview
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewModel
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable data object ProfileOverviewRoute : NavKey

fun NavBackStack<NavKey>.navigateToProfileOverview() {
    add(ProfileOverviewRoute)
}

fun EntryProviderScope<NavKey>.profileOverviewDestination(
    snackbarHostState: SnackbarHostState,
    navigation: ProfileNavigationActions,
) {
    entry<ProfileOverviewRoute> {
        val coversViewModel: ProfileCoversViewModel = koinViewModel()
        val covers by coversViewModel.covers.collectAsStateWithLifecycle()
        val updateViewModel: UpdateNoticeViewModel = koinViewModel()
        val updateNotice by updateViewModel.notice.collectAsStateWithLifecycle()
        ProfileOverview(
            viewModel = koinViewModel(),
            updateNotice = updateNotice,
            covers = covers,
            snackbarHostState = snackbarHostState,
            navigation = navigation,
        )
    }
}
