package com.spiderbiggen.manga.presentation.ui.manga.list.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.ui.manga.list.MangaListScreen
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewModel
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable data object MangaListRoute : NavKey

fun EntryProviderScope<NavKey>.mangaListDestination(
    snackbarHostState: SnackbarHostState,
    profileState: State<ProfileState>,
    onProfileClick: () -> Unit,
    onMangaClick: (SeriesId) -> Unit,
    onChangelogClick: () -> Unit,
) {
    entry<MangaListRoute> {
        val updateViewModel: UpdateNoticeViewModel = koinViewModel()
        val updateNotice by updateViewModel.notice.collectAsStateWithLifecycle()
        MangaListScreen(
            viewModel = koinViewModel(),
            updateNotice = updateNotice,
            onDismissUpdate = updateViewModel::dismiss,
            onChangelogClick = onChangelogClick,
            snackbarHostState = snackbarHostState,
            profileState = profileState.value,
            onProfileClick = onProfileClick,
            onMangaClick = onMangaClick,
        )
    }
}
