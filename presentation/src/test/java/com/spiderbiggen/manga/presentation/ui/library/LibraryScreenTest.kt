package com.spiderbiggen.manga.presentation.ui.library

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.Series
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.model.series.SeriesForOverview
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.series.GetOverviewSeries
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class LibraryScreenTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createComposeRule()

    private val actions = mutableListOf<LibraryAction>()

    @Test
    fun `given the library has series when shown then each title is displayed`() {
        setContent(ready(series("1", "Tower of God"), series("2", "Solo Leveling")))

        composeTestRule.onNodeWithText("Tower of God").assertIsDisplayed()
        composeTestRule.onNodeWithText("Solo Leveling").assertIsDisplayed()
    }

    @Test
    fun `given a series with read chapters when shown then its progress is described`() {
        setContent(ready(series("1", "Tower of God", read = 4, total = 10)))

        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.4f, 0f..1f)))
            .assertIsDisplayed()
    }

    @Test
    fun `given a series when its card is clicked then its id is reported`() {
        val clicked = mutableListOf<SeriesId>()
        setContent(ready(series("1", "Tower of God")), onSeriesClick = { clicked += it })

        composeTestRule.onNodeWithText("Tower of God").performClick()

        assertEquals(listOf(SeriesId("1")), clicked)
    }

    @Test
    fun `given a series when its favorite button is clicked then the toggle is requested`() {
        setContent(ready(series("1", "Tower of God")))

        composeTestRule.onNodeWithContentDescription("Favorite").performClick()

        assertEquals(listOf(LibraryAction.FavoriteClicked(SeriesId("1"))), actions)
    }

    @Test
    fun `given a favorite series when shown then the button offers to unfavorite`() {
        setContent(ready(series("1", "Tower of God", isFavorite = true)))

        composeTestRule.onNodeWithContentDescription("Unfavorite").assertIsDisplayed()
    }

    @Test
    fun `given no active filters when the filters are opened then every option is off`() {
        setContent(SeriesScreenData())

        composeTestRule.onNodeWithContentDescription("Filters").performClick()

        composeTestRule.onNodeWithText("Unread chapters").assertIsOff()
        composeTestRule.onNodeWithText("Favorite manga").assertIsOff()
        composeTestRule.onNodeWithText("Clear").assertDoesNotExist()
    }

    @Test
    fun `given an inactive filter when its option is clicked then it is enabled`() {
        setContent(SeriesScreenData())

        composeTestRule.onNodeWithContentDescription("Filters").performClick()
        composeTestRule.onNodeWithText("Favorite manga").performClick()

        assertEquals(
            listOf(LibraryAction.SetFilter(SeriesFilter.Favorites, enabled = true)),
            actions,
        )
    }

    @Test
    fun `given an active filter when its option is clicked then it is disabled`() {
        setContent(SeriesScreenData(activeFilters = persistentSetOf(SeriesFilter.Unread)))

        composeTestRule.onNodeWithContentDescription("Filters, 1 active").performClick()
        composeTestRule.onNodeWithText("Unread chapters").assertIsOn().performClick()

        assertEquals(
            listOf(LibraryAction.SetFilter(SeriesFilter.Unread, enabled = false)),
            actions,
        )
    }

    @Test
    fun `given an active filter when clear is clicked then the filters are cleared`() {
        setContent(SeriesScreenData(activeFilters = persistentSetOf(SeriesFilter.Unread)))

        composeTestRule.onNodeWithContentDescription("Filters, 1 active").performClick()
        composeTestRule.onNodeWithText("Clear").performClick()

        assertEquals(listOf(LibraryAction.ClearFilters), actions)
    }

    @Test
    fun `given the library when pulled down then a refresh is requested`() {
        setContent(ready(series("1", "Tower of God")))

        composeTestRule.onRoot().performTouchInput {
            swipeDown(startY = height * 0.3f, endY = height * 0.9f, durationMillis = 1_000)
        }
        composeTestRule.waitForIdle()

        assertEquals(listOf(LibraryAction.Refresh), actions)
    }

    @Test
    fun `given an update notice when shown then dismiss and changelog report their clicks`() {
        var dismissed = 0
        var changelog = 0
        setContent(
            ready(series("1", "Tower of God")),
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

    @Test
    fun `given the profile icon when clicked then the profile is requested`() {
        var profileClicks = 0
        setContent(SeriesScreenData(), onProfileClick = { profileClicks++ })

        composeTestRule.onNodeWithContentDescription("Profile").performClick()

        assertEquals(1, profileClicks)
    }

    @Test
    fun `given a view model when a change fails then its series stay and the error is shown`() {
        val error = AppError.Remote.NoConnection()
        val viewModel =
            LibraryViewModel(
                getOverviewSeries = GetOverviewSeries { flowOf(listOf(overview("Tower of God"))) },
                mapLibraryViewData = MapLibraryViewData(),
                toggleFavorite = ToggleFavorite { false.right() },
                remoteSync = FakeRemoteSync(),
                formatAppError = FormatAppError(),
                filterSettings = FakeFilterSettings(failure = error),
            )
        composeTestRule.setContent {
            InkyTheme {
                LibraryScreen(
                    viewModel = viewModel,
                    snackbarHostState = remember { SnackbarHostState() },
                    profileState = ProfileState.Unauthenticated,
                    onProfileClick = {},
                    onSeriesClick = {},
                )
            }
        }
        composeTestRule.waitUntilAtLeastOneExists(hasText("Tower of God"), timeoutMillis = 5_000)

        composeTestRule.onNodeWithContentDescription("Filters").performClick()
        composeTestRule.onNodeWithText("Unread chapters").performClick()

        composeTestRule.waitUntilAtLeastOneExists(
            hasText(FormatAppError()(error)),
            timeoutMillis = 5_000,
        )
        composeTestRule.onNodeWithText("Tower of God").assertExists()
    }

    private fun overview(title: String) =
        SeriesForOverview(
            series =
                Series(
                    sources = persistentListOf("Asura"),
                    id = SeriesId(title),
                    title = title,
                    coverImage = "https://example.com/cover.jpg",
                    dominantColor = null,
                    description = null,
                    status = "Ongoing",
                    updatedAt = Instant.parse("2024-01-01T00:00:00Z"),
                ),
            isFavorite = false,
            isRead = false,
            lastChapterId = ChapterId("chapter"),
            readChapterCount = 0,
            totalChapterCount = 1,
        )

    private fun series(
        id: String,
        title: String,
        isFavorite: Boolean = false,
        read: Int = 0,
        total: Int = 10,
    ) =
        SeriesViewData(
            id = SeriesId(id),
            source = "Asura",
            title = title,
            status = "Ongoing",
            coverImage = "https://example.com/$id.jpg",
            updatedAt = null,
            isFavorite = isFavorite,
            isRead = read == total,
            readChapterCount = read,
            totalChapterCount = total,
            dominantColor = null,
        )

    private fun ready(vararg series: SeriesViewData) =
        SeriesScreenData(state = SeriesScreenState.Ready(series.toList().toImmutableList()))

    private fun setContent(
        state: SeriesScreenData,
        onProfileClick: () -> Unit = {},
        onSeriesClick: (SeriesId) -> Unit = {},
        updateNotice: UpdateNoticeViewData? = null,
        onDismissUpdate: () -> Unit = {},
        onChangelogClick: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            InkyTheme {
                LibraryScreen(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    profileState = ProfileState.Unauthenticated,
                    onAction = { actions += it },
                    onProfileClick = onProfileClick,
                    onSeriesClick = onSeriesClick,
                    updateNotice = updateNotice,
                    onDismissUpdate = onDismissUpdate,
                    onChangelogClick = onChangelogClick,
                )
            }
        }
    }
}
