package com.spiderbiggen.manga.presentation.ui.main

import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.NewChaptersPush
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.domain.model.push.destination
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.library.navigation.LibraryRoute
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.ProfileOverviewRoute
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import org.junit.Assert.assertEquals
import org.junit.Test

private val newest = SeriesId("0198a1")

class PushNavigationTest {
    private val push = NewChaptersPush(1, "Solo Leveling", listOf(newest, SeriesId("0198b2")))
    private val elsewhere: List<NavKey> = listOf(HomeRoute, LibraryRoute, ProfileOverviewRoute)

    @Test
    fun `given one updated series then its chapters are the destination`() {
        assertEquals(PushDestination.Series(newest), push.destination)
    }

    @Test
    fun `given several updated series or no id then the favorites are the destination`() {
        assertEquals(PushDestination.Favorites, push.copy(seriesCount = 2).destination)
        assertEquals(PushDestination.Favorites, push.copy(seriesIds = emptyList()).destination)
    }

    @Test
    fun `given any screen when a series is opened then it sits on top of home`() {
        assertEquals(
            listOf(HomeRoute, SeriesChapterListRoute(newest)),
            pushBackStack(elsewhere, PushDestination.Series(newest)),
        )
    }

    @Test
    fun `given any screen when the favorites are opened then the library sits on home`() {
        assertEquals(
            listOf(HomeRoute, LibraryRoute),
            pushBackStack(elsewhere, PushDestination.Favorites),
        )
    }
}
