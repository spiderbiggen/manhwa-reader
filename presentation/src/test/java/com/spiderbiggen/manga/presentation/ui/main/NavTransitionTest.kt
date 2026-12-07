package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavTransitionTest {
    @Test
    fun `given an entry marked as a tab when asked then its scene is a tab`() {
        assertTrue(sceneOf(NavEntry("home", metadata = TabEntryMetadata) {}).isTab())
    }

    @Test
    fun `given an entry without the tab mark when asked then its scene is not a tab`() {
        assertFalse(sceneOf(NavEntry("series") {}).isTab())
    }

    @Test
    fun `given a scene without entries when asked then it is not a tab`() {
        assertFalse(sceneOf().isTab())
    }

    @Test
    fun `given several entries when the last is a tab then the scene is a tab`() {
        val scene = sceneOf(NavEntry("series") {}, NavEntry("home", metadata = TabEntryMetadata) {})

        assertTrue(scene.isTab())
    }

    @Test
    fun `given a switch between tabs when going forward or back then the screens fade`() {
        assertEquals(NavTransitionKind.Fade, navTransitionKind(tabSwitch = true, forward = true))
        assertEquals(NavTransitionKind.Fade, navTransitionKind(tabSwitch = true, forward = false))
    }

    @Test
    fun `given a new screen opens when it is not a tab switch then it slides forward`() {
        assertEquals(
            NavTransitionKind.SlideForward,
            navTransitionKind(tabSwitch = false, forward = true),
        )
    }

    @Test
    fun `given a screen is left when it is not a tab switch then it slides back`() {
        assertEquals(
            NavTransitionKind.SlideBack,
            navTransitionKind(tabSwitch = false, forward = false),
        )
    }

    private fun sceneOf(vararg entries: NavEntry<String>): Scene<String> =
        object : Scene<String> {
            override val key: Any = entries.size
            override val entries: List<NavEntry<String>> = entries.toList()
            override val previousEntries: List<NavEntry<String>> = emptyList()
            override val content: @Composable () -> Unit = {}
        }
}
