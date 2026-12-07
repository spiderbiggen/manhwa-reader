package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.ui.home.model.HomeScreenState
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given the shelves are loading when shown then the loading skeleton is described`() {
        setContent(HomeScreenState.Loading)

        composeTestRule.onNodeWithContentDescription("Loading your shelves").assertIsDisplayed()
    }

    @Test
    fun `given the shelves are empty when shown then the empty message is displayed`() {
        setContent(HomeScreenState.Empty)

        composeTestRule.onNodeWithText("Nothing here yet", substring = true).assertIsDisplayed()
    }

    @Test
    fun `given the shelves failed to load when retry is clicked then retry is requested`() {
        var retries = 0
        setContent(HomeScreenState.Error("No connection"), onRetry = { retries++ })

        composeTestRule.onNodeWithText("No connection").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try again").performClick()

        assertEquals(1, retries)
    }

    private fun setContent(state: HomeScreenState, onRetry: () -> Unit = {}) {
        composeTestRule.setContent {
            InkyTheme {
                HomeScreen(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    profileState = ProfileState.Unauthenticated,
                    onProfileClick = {},
                    onSeriesClick = {},
                    onRetry = onRetry,
                )
            }
        }
    }
}
