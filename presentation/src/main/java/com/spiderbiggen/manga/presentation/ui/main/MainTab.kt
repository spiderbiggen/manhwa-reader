package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.scene.Scene

private const val TAB_METADATA_KEY = "main-tab"

/** Marks the entries of the tabs, so a switch between two of them can get its own transition. */
internal val TabEntryMetadata: Map<String, Any> = mapOf(TAB_METADATA_KEY to true)

internal fun Scene<*>.isTab(): Boolean = metadata.containsKey(TAB_METADATA_KEY)

/** How the screens move when the destination changes. */
internal enum class NavTransitionKind {
    /** Both screens are tabs: they cross-fade, so their top bars do not slide. */
    Fade,
    /** A new screen opens: it slides in from the end. */
    SlideForward,
    /** A screen is left: it slides out to the end. */
    SlideBack,
}

internal fun navTransitionKind(tabSwitch: Boolean, forward: Boolean): NavTransitionKind =
    when {
        tabSwitch -> NavTransitionKind.Fade
        forward -> NavTransitionKind.SlideForward
        else -> NavTransitionKind.SlideBack
    }

/** The tabs of the app: [Home] and [Library]. */
enum class MainTab {
    Home,
    Library,
}
