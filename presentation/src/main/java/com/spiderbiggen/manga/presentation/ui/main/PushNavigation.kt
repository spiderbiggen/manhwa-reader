package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import kotlinx.coroutines.flow.Flow

/**
 * The back stack after tapping a notification. Both destinations sit on top of home, so going back
 * returns there. The favorites are the library with its filter set.
 */
internal fun pushBackStack(current: List<NavKey>, destination: PushDestination): List<NavKey> =
    when (destination) {
        is PushDestination.Series ->
            tabBackStack(current, MainTab.Home) + SeriesChapterListRoute(destination.id)
        PushDestination.Favorites -> tabBackStack(current, MainTab.Library)
    }

/** Follows tapped notifications. */
@Composable
internal fun PushNavigationEffect(
    destinations: Flow<PushDestination>,
    backStack: NavBackStack<NavKey>,
    onShowFavorites: () -> Unit,
) {
    val showFavorites by rememberUpdatedState(onShowFavorites)
    LaunchedEffect(destinations, backStack) {
        destinations.collect { destination ->
            if (destination == PushDestination.Favorites) showFavorites()
            backStack.replaceWith(pushBackStack(backStack.toList(), destination))
        }
    }
}
