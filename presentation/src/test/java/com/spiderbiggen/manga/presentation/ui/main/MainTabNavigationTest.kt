package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.ui.changelog.navigation.ChangelogRoute
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.library.navigation.LibraryRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MainTabNavigationTest {
    @Test
    fun `given the home tab when selecting library then library goes on top of home`() {
        val result = tabBackStack(listOf(HomeRoute), MainTab.Library)

        assertEquals(listOf<NavKey>(HomeRoute, LibraryRoute), result)
    }

    @Test
    fun `given the library tab when selecting home then only home is left`() {
        val result = tabBackStack(listOf(HomeRoute, LibraryRoute), MainTab.Home)

        assertEquals(listOf<NavKey>(HomeRoute), result)
    }

    @Test
    fun `given the library tab when selecting library then nothing changes`() {
        val stack = listOf<NavKey>(HomeRoute, LibraryRoute)

        assertEquals(stack, tabBackStack(stack, MainTab.Library))
    }

    @Test
    fun `given the home tab when selecting home then nothing changes`() {
        assertEquals(listOf<NavKey>(HomeRoute), tabBackStack(listOf(HomeRoute), MainTab.Home))
    }

    @Test
    fun `given a stack without home when selecting a tab then home is the start`() {
        assertEquals(listOf<NavKey>(HomeRoute), tabBackStack(emptyList(), MainTab.Home))
        assertEquals(
            listOf<NavKey>(HomeRoute, LibraryRoute),
            tabBackStack(listOf(LibraryRoute), MainTab.Library),
        )
    }

    @Test
    fun `given screens above a tab when selecting home then they are dropped`() {
        val stack = listOf<NavKey>(HomeRoute, LibraryRoute, ChangelogRoute)

        assertEquals(listOf<NavKey>(HomeRoute), tabBackStack(stack, MainTab.Home))
        assertEquals(
            listOf<NavKey>(HomeRoute, LibraryRoute),
            tabBackStack(stack, MainTab.Library),
        )
    }

    @Test
    fun `given a destination when asking for its tab then only top-level ones have one`() {
        assertEquals(MainTab.Home, HomeRoute.mainTab())
        assertEquals(MainTab.Library, LibraryRoute.mainTab())
        assertNull(ChangelogRoute.mainTab())
    }
}
