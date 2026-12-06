package com.spiderbiggen.manga.presentation.ui.series.navigation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.State
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.navigation.popUpTo
import com.spiderbiggen.manga.presentation.navigation.popUpToInclusive
import com.spiderbiggen.manga.presentation.ui.changelog.navigation.ChangelogRoute
import com.spiderbiggen.manga.presentation.ui.changelog.navigation.changelogDestination
import com.spiderbiggen.manga.presentation.ui.changelog.navigation.navigateToChangelog
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.home.navigation.homeDestination
import com.spiderbiggen.manga.presentation.ui.library.navigation.navigateToLibrary
import com.spiderbiggen.manga.presentation.ui.library.navigation.seriesListDestination
import com.spiderbiggen.manga.presentation.ui.profile.navigation.navigateToProfile
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.navigateToSeriesChapterList
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.seriesChapterListDestination
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.SeriesChapterReaderRoute
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.navigateToSeriesChapterReader
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.seriesChapterReaderDestination

fun EntryProviderScope<NavKey>.series(
    backStack: NavBackStack<NavKey>,
    profileState: State<ProfileState>,
    snackbarHostState: SnackbarHostState,
    floatAnimationSpec: FiniteAnimationSpec<Float>,
) {
    homeDestination(
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        onProfileClick = { backStack.navigateToProfile(profileState.value) },
        onSeriesClick = backStack::navigateToSeriesChapterList,
        onLibraryClick = backStack::navigateToLibrary,
    )
    seriesListDestination(
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        onProfileClick = { backStack.navigateToProfile(profileState.value) },
        onSeriesClick = backStack::navigateToSeriesChapterList,
        onChangelogClick = backStack::navigateToChangelog,
        onHomeClick = { backStack.popUpTo<HomeRoute>() },
    )
    changelogDestination(onBackClick = { backStack.popUpToInclusive<ChangelogRoute>() })
    seriesChapterListDestination(
        snackbarHostState = snackbarHostState,
        onBackClick = { backStack.popUpToInclusive<SeriesChapterListRoute>() },
        onChapterClick = backStack::navigateToSeriesChapterReader,
    )
    seriesChapterReaderDestination(
        snackbarHostState = snackbarHostState,
        floatAnimationSpec = floatAnimationSpec,
        onBackClick = { backStack.popUpToInclusive<SeriesChapterReaderRoute>() },
        onChapterClick = backStack::navigateToSeriesChapterReader,
    )
}
