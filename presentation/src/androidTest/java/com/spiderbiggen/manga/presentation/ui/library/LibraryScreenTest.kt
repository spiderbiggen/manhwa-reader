package com.spiderbiggen.manga.presentation.ui.library

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryScreenTest {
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
        var action: LibraryAction? = null
        setContent(
            SeriesScreenData(
                activeFilters = persistentSetOf(SeriesFilter.Unread),
                state = SeriesScreenState.Ready(series = persistentListOf()),
            ),
            onAction = { action = it },
        )

        composeTestRule.onNodeWithContentDescription("Filters, 1 active").performClick()
        composeTestRule.onNodeWithText("Clear").performClick()

        assertEquals(LibraryAction.ClearFilters, action)
    }

    private fun setContent(
        state: SeriesScreenData,
        onAction: (LibraryAction) -> Unit = {},
    ) {
        composeTestRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            InkyTheme {
                LibraryScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    profileState = ProfileState.Unauthenticated,
                    onAction = onAction,
                )
            }
        }
    }
}
