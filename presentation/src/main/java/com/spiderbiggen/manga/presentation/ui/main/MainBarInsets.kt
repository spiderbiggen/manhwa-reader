package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/**
 * The space [MainNavigationBar] covers when it is fully shown. It stays the same while the bar
 * hides, so the content of a tab does not move when the tab is left.
 */
@Stable
internal class MainBarInsets : WindowInsets {
    var height by mutableIntStateOf(0)

    override fun getLeft(density: Density, layoutDirection: LayoutDirection): Int = 0

    override fun getTop(density: Density): Int = 0

    override fun getRight(density: Density, layoutDirection: LayoutDirection): Int = 0

    override fun getBottom(density: Density): Int = height
}

/**
 * The insets a tab pads its scaffold with. The scaffold has to end above the bar: a list does not
 * count its content padding when it scrolls to a focused item, so the item would end up behind the
 * bar, and the focus could not move down to the bar.
 */
// Only the scaffolds of the tabs need this, several layers below the host that knows the bar.
@Suppress("CompositionLocalAllowlist")
internal val LocalMainBarInsets = staticCompositionLocalOf<WindowInsets> { WindowInsets(0) }
