package com.spiderbiggen.manga.presentation.ui.series.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.MangaReaderTheme
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.series.list.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.series.list.model.SeriesScreenState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeriesListScreenTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun givenNoActiveFiltersWhenFilterActionIsClickedThenFilterOptionsAreShown() {
        setContent(SeriesScreenData())

        composeTestRule.onNodeWithContentDescription("Filters").performClick()

        composeTestRule.onNodeWithText("Filters").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unread chapters").assertIsDisplayed()
        composeTestRule.onNodeWithText("Favorite manga").assertIsDisplayed()
    }

    @Test
    fun givenAnActiveFilterWhenClearIsClickedThenClearActionIsDispatched() {
        var action: SeriesListAction? = null
        setContent(
            SeriesScreenData(
                activeFilters = persistentSetOf(SeriesFilter.Unread),
                state = SeriesScreenState.Ready(series = persistentListOf()),
            ),
            onAction = { action = it },
        )

        composeTestRule.onNodeWithContentDescription("Filters, 1 active").performClick()
        composeTestRule.onNodeWithText("Clear").performClick()

        assertEquals(SeriesListAction.ClearFilters, action)
    }

    private fun setContent(
        state: SeriesScreenData,
        onAction: (SeriesListAction) -> Unit = {},
    ) {
        composeTestRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            MangaReaderTheme {
                SeriesListScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    profileState = ProfileState.Unauthenticated,
                    onAction = onAction,
                )
            }
        }
    }
}
