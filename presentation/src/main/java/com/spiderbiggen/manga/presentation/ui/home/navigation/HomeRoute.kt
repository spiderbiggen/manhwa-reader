package com.spiderbiggen.manga.presentation.ui.home.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.State
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.ui.home.HomeScreen
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable data object HomeRoute : NavKey

fun EntryProviderScope<NavKey>.homeDestination(
    snackbarHostState: SnackbarHostState,
    profileState: State<ProfileState>,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    onLibraryClick: () -> Unit,
) {
    entry<HomeRoute> {
        HomeScreen(
            viewModel = koinViewModel(),
            snackbarHostState = snackbarHostState,
            profileState = profileState.value,
            onProfileClick = onProfileClick,
            onSeriesClick = onSeriesClick,
            onLibraryClick = onLibraryClick,
        )
    }
}
