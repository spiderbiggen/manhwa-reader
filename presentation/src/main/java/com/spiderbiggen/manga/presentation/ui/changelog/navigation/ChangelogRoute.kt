package com.spiderbiggen.manga.presentation.ui.changelog.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.changelog.ChangelogScreen
import kotlinx.serialization.Serializable
import org.koin.androidx.compose.koinViewModel

@Serializable data object ChangelogRoute : NavKey

fun NavBackStack<NavKey>.navigateToChangelog() {
    add(ChangelogRoute)
}

fun EntryProviderScope<NavKey>.changelogDestination(onBackClick: () -> Unit) {
    entry<ChangelogRoute> {
        ChangelogScreen(viewModel = koinViewModel(), onBackClick = onBackClick)
    }
}
