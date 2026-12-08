package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.chapter.Chapter
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.chapter.GetOverviewChapters
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote
import com.spiderbiggen.manga.domain.usecase.series.GetSeries
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.ChapterRowData
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import com.spiderbiggen.manga.presentation.usecases.FormatAppError
import kotlin.time.Instant
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class SeriesChapterListScreenTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given the chapters are loading when shown then a progress indicator is displayed`() {
        setContent(SeriesChapterScreenState.Loading)

        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertIsDisplayed()
    }

    @Test
    fun `given loading failed when shown then the message is displayed`() {
        setContent(SeriesChapterScreenState.Error("No connection"))

        composeTestRule.onNodeWithText("No connection").assertIsDisplayed()
    }

    @Test
    fun `given chapters when shown then the series, numbers, titles and dates are displayed`() {
        setContent(ready(row("a", 29u, subIndex = 5u, title = "The return")))

        listOf("Tower of God", "29", "5", "The return", "date a").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun `given a chapter when its row is clicked then its id is reported`() {
        val clicked = mutableListOf<ChapterId>()
        setContent(ready(row("a", 2u), row("b", 1u)), onChapterClick = { clicked += it })

        composeTestRule.onNodeWithText("date a").performClick()

        assertEquals(listOf(ChapterId("a")), clicked)
    }

    @Test
    fun `given nothing is read when the start button is clicked then the oldest chapter opens`() {
        val clicked = mutableListOf<ChapterId>()
        setContent(ready(row("b", 2u), row("a", 1u)), onChapterClick = { clicked += it })

        composeTestRule.onFab("Start with chapter 1").performClick()

        assertEquals(listOf(ChapterId("a")), clicked)
    }

    @Test
    fun `given a started series when shown then the button offers the next chapter`() {
        setContent(ready(row("b", 29u, subIndex = 5u), row("a", 29u, isRead = true)))

        composeTestRule.onFab("Read chapter 29.5").assertIsDisplayed()
    }

    @Test
    fun `given every chapter is read when shown then there is no button to read on`() {
        setContent(ready(row("a", 1u, isRead = true)))

        composeTestRule.onFab("chapter").assertDoesNotExist()
    }

    @Test
    fun `given the top bar when back and favorite are clicked then both are reported`() {
        var back = 0
        var favorite = 0
        setContent(ready(), onBackClick = { back++ }, onToggleFavorite = { favorite++ })

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.onNodeWithContentDescription("Favorite").performClick()

        assertEquals(1, back)
        assertEquals(1, favorite)
    }

    @Test
    fun `given a favorite series when shown then the button offers to unfavorite`() {
        setContent(ready(isFavorite = true))

        composeTestRule.onNodeWithContentDescription("Unfavorite").assertIsDisplayed()
    }

    @Test
    fun `given the chapters when pulled down then a refresh is requested`() {
        var refreshes = 0
        setContent(ready(row("a", 1u)), onRefresh = { refreshes++ })

        composeTestRule.onRoot().performTouchInput {
            swipeDown(startY = height * 0.3f, endY = height * 0.9f, durationMillis = 1_000)
        }
        composeTestRule.waitForIdle()

        assertEquals(1, refreshes)
    }

    @Test
    fun `given a view model when the update fails then its chapters stay and the error shows`() {
        val error = AppError.Remote.NoConnection()
        val chapter =
            Chapter(
                id = ChapterId("a"),
                index = 12u,
                title = "The return",
                updatedAt = Instant.parse("2024-01-01T00:00:00Z"),
            )
        val viewModel =
            viewModel(
                getOverviewChapters =
                    GetOverviewChapters { flowOf(listOf(ChapterForOverview(chapter, false))) },
                updateChaptersFromRemote = UpdateChaptersFromRemote { _, _ -> error.left() },
            )
        composeTestRule.setContent {
            InkyTheme {
                ChapterListScreen(
                    viewModel = viewModel,
                    snackbarHostState = remember { SnackbarHostState() },
                    onBackClick = {},
                    onChapterClick = {},
                )
            }
        }

        composeTestRule.waitUntilAtLeastOneExists(hasText("The return"), timeoutMillis = 5_000)
        composeTestRule.waitUntilAtLeastOneExists(
            hasText(FormatAppError()(error)),
            timeoutMillis = 5_000,
        )
    }

    @Test
    fun `given a view model when favorite is toggled then its series is toggled`() = runBlocking {
        val toggled = CompletableDeferred<SeriesId>()
        val viewModel =
            viewModel(
                toggleFavorite =
                    ToggleFavorite { id ->
                        val _ = toggled.complete(id)
                        true.right()
                    }
            )

        viewModel.onToggleFavorite()

        assertEquals(SeriesId("series"), withTimeout(5_000) { toggled.await() })
    }

    private fun viewModel(
        getOverviewChapters: GetOverviewChapters = GetOverviewChapters { flowOf(emptyList()) },
        toggleFavorite: ToggleFavorite = ToggleFavorite { false.right() },
        updateChaptersFromRemote: UpdateChaptersFromRemote = UpdateChaptersFromRemote { _, _ ->
            Unit.right()
        },
    ) =
        SeriesChapterListViewModel(
            navKey = SeriesChapterListRoute(SeriesId("series")),
            getOverviewChapters = getOverviewChapters,
            getSeries = GetSeries { flowOf(null) },
            toggleFavorite = toggleFavorite,
            updateChaptersFromRemote = updateChaptersFromRemote,
            mapChapterRowData = MapChapterRowData(),
            formatAppError = FormatAppError(),
        )

    private fun ComposeTestRule.onFab(label: String) =
        onNode(hasClickAction() and hasContentDescription(label, substring = true))

    private fun row(
        id: String,
        index: UInt,
        subIndex: UInt? = null,
        title: String? = null,
        isRead: Boolean = false,
    ) =
        ChapterRowData(
            id = ChapterId(id),
            index = index,
            subIndex = subIndex,
            title = title,
            date = "date $id",
            isRead = isRead,
        )

    private fun ready(vararg chapters: ChapterRowData, isFavorite: Boolean = false) =
        SeriesChapterScreenState.Ready(
            title = "Tower of God",
            isFavorite = isFavorite,
            chapters = chapters.toList().toImmutableList(),
        )

    private fun setContent(
        state: SeriesChapterScreenState,
        onBackClick: () -> Unit = {},
        onRefresh: () -> Unit = {},
        onToggleFavorite: () -> Unit = {},
        onChapterClick: (ChapterId) -> Unit = {},
    ) {
        composeTestRule.setContent {
            InkyTheme {
                ChapterListScreen(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    onBackClick = onBackClick,
                    onRefresh = onRefresh,
                    onToggleFavorite = onToggleFavorite,
                    onChapterClick = onChapterClick,
                )
            }
        }
    }
}
