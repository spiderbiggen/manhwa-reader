package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.scene.Scene

/** Marks the entries of the tabs, so a switch between two of them can get its own transition. */
internal val TabEntryMetadata: Map<String, Any> = mapOf("main-tab" to true)

internal fun Scene<*>.isTab(): Boolean =
    entries.lastOrNull()?.metadata?.containsKey("main-tab") == true

/** The tabs of the app: [Home] and [Library]. */
enum class MainTab {
    Home,
    Library,
}
