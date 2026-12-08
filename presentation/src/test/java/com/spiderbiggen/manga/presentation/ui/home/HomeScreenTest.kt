package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.ui.home.model.HomeScreenState
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

// A tall screen, so the lazy list composes every shelf without scrolling.
@Config(qualifiers = "w411dp-h4000dp")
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

    @Test
    fun `given every shelf is filled when shown then every shelf header is displayed`() {
        setContent(HomeScreenState.Content(fullShelves()))

        listOf(
                "Pick for you",
                "Top picks for you",
                "Continue reading",
                "Because you read Solo Leveling",
                "Top rated by genre",
                "Back from hiatus",
            )
            .forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun `given only a hero when shown then the other shelves are not displayed`() {
        setContent(HomeScreenState.Content(HomeViewData(hero = pick("hero", "Tower of God"))))

        composeTestRule.onNodeWithText("Tower of God").assertIsDisplayed()
        composeTestRule.onNodeWithText("Top picks for you").assertDoesNotExist()
        composeTestRule.onNodeWithText("Continue reading").assertDoesNotExist()
        composeTestRule.onNodeWithText("Back from hiatus").assertDoesNotExist()
    }

    @Test
    fun `given a series is clicked in a shelf when clicked then its id is reported`() {
        val clicked = mutableListOf<SeriesId>()
        setContent(HomeScreenState.Content(fullShelves()), onSeriesClick = { clicked += it })

        composeTestRule.onNodeWithText("Tower of God").performClick()
        composeTestRule.onNodeWithText("Reading One").performClick()
        composeTestRule.onNodeWithText("Hiatus One").performClick()

        assertEquals(listOf(SeriesId("hero"), SeriesId("reading"), SeriesId("hiatus")), clicked)
    }

    @Test
    fun `given a continue reading series with a chapter when shown then the chapter is displayed`() {
        setContent(HomeScreenState.Content(fullShelves()))

        composeTestRule.onNodeWithText("Chapter 7").assertIsDisplayed()
    }

    @Test
    fun `given several genres when another genre is selected then its shelf is shown`() {
        setContent(HomeScreenState.Content(fullShelves()))

        composeTestRule.onNodeWithText("Action One").assertIsDisplayed()
        composeTestRule.onNodeWithText("Romance One").assertDoesNotExist()

        composeTestRule.onNodeWithText("Romance").performClick()

        composeTestRule.onNodeWithText("Romance One").assertIsDisplayed()
        composeTestRule.onNodeWithText("Action One").assertDoesNotExist()
    }

    @Test
    fun `given an update notice and shelves when shown then the notice actions work`() {
        assertUpdateNoticeWorks(HomeScreenState.Content(fullShelves()))
    }

    @Test
    fun `given an update notice while loading when shown then the notice actions work`() {
        assertUpdateNoticeWorks(HomeScreenState.Loading)

        composeTestRule.onNodeWithContentDescription("Loading your shelves").assertIsDisplayed()
    }

    @Test
    fun `given an update notice and no shelves when shown then the notice actions work`() {
        assertUpdateNoticeWorks(HomeScreenState.Empty)

        composeTestRule.onNodeWithText("Nothing here yet", substring = true).assertIsDisplayed()
    }

    @Test
    fun `given an update notice and a failure when shown then the notice actions work`() {
        assertUpdateNoticeWorks(HomeScreenState.Error("No connection"))

        composeTestRule.onNodeWithText("No connection").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp")
    fun `given a short screen with an update notice when retry is clicked then retry is requested`() {
        var retries = 0
        setContent(
            HomeScreenState.Error("No connection"),
            onRetry = { retries++ },
            updateNotice = UpdateNoticeViewData.Updated("1.37.2"),
        )

        composeTestRule.onNodeWithText("Try again").performScrollTo().performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `given no update notice when shown then no update card is displayed`() {
        setContent(HomeScreenState.Content(fullShelves()))

        composeTestRule.onNodeWithText("Dismiss").assertDoesNotExist()
    }

    @Test
    fun `given the profile icon when clicked then the profile is requested`() {
        var profileClicks = 0
        setContent(HomeScreenState.Loading, onProfileClick = { profileClicks++ })

        composeTestRule.onNodeWithContentDescription("Profile").performClick()

        assertEquals(1, profileClicks)
    }

    private fun assertUpdateNoticeWorks(state: HomeScreenState) {
        var dismissed = 0
        var changelog = 0
        setContent(
            state,
            updateNotice = UpdateNoticeViewData.Updated("1.37.2"),
            onDismissUpdate = { dismissed++ },
            onChangelogClick = { changelog++ },
        )

        composeTestRule.onNodeWithText("Updated to 1.37.2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dismiss").performClick()
        composeTestRule.onNodeWithText("See what's new").performClick()

        assertEquals(1, dismissed)
        assertEquals(1, changelog)
    }

    private fun setContent(
        state: HomeScreenState,
        onRetry: () -> Unit = {},
        onProfileClick: () -> Unit = {},
        onSeriesClick: (SeriesId) -> Unit = {},
        updateNotice: UpdateNoticeViewData? = null,
        onDismissUpdate: () -> Unit = {},
        onChangelogClick: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            InkyTheme {
                HomeScreen(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    profileState = ProfileState.Unauthenticated,
                    onProfileClick = onProfileClick,
                    onSeriesClick = onSeriesClick,
                    onRetry = onRetry,
                    updateNotice = updateNotice,
                    onDismissUpdate = onDismissUpdate,
                    onChangelogClick = onChangelogClick,
                )
            }
        }
    }
}
