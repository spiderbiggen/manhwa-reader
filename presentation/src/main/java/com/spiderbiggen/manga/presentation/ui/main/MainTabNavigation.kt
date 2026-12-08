package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.library.navigation.LibraryRoute

/** The tab a destination belongs to, or `null` for destinations that are not top-level. */
fun NavKey.mainTab(): MainTab? =
    when (this) {
        HomeRoute -> MainTab.Home
        LibraryRoute -> MainTab.Library
        else -> null
    }

/**
 * The back stack after selecting [tab]. Home is the start destination and sits at the bottom, so
 * going back from the library returns to home and going back from home leaves the app. Selecting a
 * tab never stacks the same destination twice.
 */
fun tabBackStack(current: List<NavKey>, tab: MainTab): List<NavKey> {
    val homeIndex = current.indexOfFirst { it == HomeRoute }
    val home = if (homeIndex == -1) listOf(HomeRoute) else current.subList(0, homeIndex + 1)
    return when (tab) {
        MainTab.Home -> home
        MainTab.Library ->
            if (homeIndex != -1 && current.last() == LibraryRoute) current else home + LibraryRoute
    }
}

/** Switches to [tab], keeping the entries both tabs share instead of recreating them. */
fun NavBackStack<NavKey>.selectTab(tab: MainTab) = replaceWith(tabBackStack(toList(), tab))

/** Turns this back stack into [target], keeping the entries they start with in common. */
internal fun NavBackStack<NavKey>.replaceWith(target: List<NavKey>) {
    val shared = indices.takeWhile { it < target.size && this[it] == target[it] }.size
    while (size > shared) removeAt(lastIndex)
    addAll(target.drop(shared))
}
