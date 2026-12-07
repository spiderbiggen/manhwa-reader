package com.spiderbiggen.manga.presentation.ui.series.chapter.reader

import android.graphics.Color
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import arrow.core.right
import coil3.ColorImage
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.request.ErrorResult
import coil3.test.FakeImageLoaderEngine
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.chapter.Chapter
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.chapter.SurroundingChapters
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapter
import com.spiderbiggen.manga.domain.usecase.chapter.GetChapterImages
import com.spiderbiggen.manga.domain.usecase.chapter.GetSurroundingChapters
import com.spiderbiggen.manga.domain.usecase.favorite.IsFavoriteFlow
import com.spiderbiggen.manga.domain.usecase.favorite.ToggleFavorite
import com.spiderbiggen.manga.domain.usecase.read.SetRead
import com.spiderbiggen.manga.domain.usecase.read.SetReadUpToChapter
import com.spiderbiggen.manga.presentation.image.ChapterImageLoaderQualifier
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.SeriesChapterReaderRoute
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config

private const val LOADING_PAGE = "loading"
private const val BROKEN_PAGE = "broken"

@OptIn(ExperimentalCoilApi::class)
@Config(qualifiers = "w411dp-h891dp")
@RunWith(AndroidJUnit4::class)
class SeriesChapterReaderScreenTest {
    @get:Rule val composeTestRule = createComposeRule()

    private val loadingIndicator = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

    @Before
    fun provideImageLoader() {
        val engine =
            FakeImageLoaderEngine.Builder()
                .intercept(
                    { it == LOADING_PAGE },
                    FakeImageLoaderEngine.OptionalInterceptor { awaitCancellation() },
                )
                .intercept(
                    { it == BROKEN_PAGE },
                    FakeImageLoaderEngine.OptionalInterceptor {
                        ErrorResult(null, it.request, IllegalStateException())
                    },
                )
                .default(ColorImage(Color.GRAY, width = 100, height = 100))
                .build()
        val loader =
            ImageLoader.Builder(ApplicationProvider.getApplicationContext())
                .components { add(engine) }
                .build()
        val _ = startKoin {
            modules(module { single<ImageLoader>(ChapterImageLoaderQualifier) { loader } })
        }
    }

    @After
    fun stopDependencyInjection() {
        stopKoin()
    }

    @Test
    fun `given the chapter is loading when shown then its title and progress are displayed`() {
        setContent(SeriesChapterReaderScreenState.Loading("12 - The return"))

        composeTestRule.onNodeWithText("12 - The return").assertIsDisplayed()
        composeTestRule.onNode(loadingIndicator).assertIsDisplayed()
    }

    @Test
    fun `given the chapter failed to load when shown then the message is displayed`() {
        setContent(SeriesChapterReaderScreenState.Error("No pages"))

        composeTestRule.onNodeWithText("No pages").assertExists()
    }

    @Test
    fun `given a page that is still loading when shown then progress is displayed`() {
        setContent(ready(pages = listOf(LOADING_PAGE)))

        composeTestRule.onNode(loadingIndicator).assertIsDisplayed()
    }

    @Test
    fun `given loaded and broken pages when shown then no progress is displayed`() {
        setContent(ready(pages = listOf("page", BROKEN_PAGE)))
        composeTestRule.waitForIdle()

        composeTestRule.onNode(loadingIndicator).assertDoesNotExist()
    }

    @Test
    fun `given a long chapter when scrolled to the end then it is marked as read`() {
        var reads = 0
        setContent(ready(pages = (1..10).map { "page $it" }), setRead = { reads++ })
        composeTestRule.waitForIdle()
        assertEquals(0, reads)

        // The scaffold is clickable and merges the list, so look for it in the unmerged tree.
        composeTestRule
            .onNode(hasScrollToNodeAction(), useUnmergedTree = true)
            .performScrollToNode(hasText("Chapter Finished"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Chapter Finished").assertIsDisplayed()
        assertEquals(1, reads)
    }

    @Test
    fun `given an unread chapter when the bottom bar is used then each action is reported`() {
        var favorite = 0
        var readUpToHere = 0
        val opened = mutableListOf<ChapterId>()
        setContent(
            ready(previous = ChapterId("before"), next = ChapterId("after")),
            onChapterClick = { opened += it },
            toggleFavorite = { favorite++ },
            setReadUpToHere = { readUpToHere++ },
        )

        composeTestRule.onNodeWithContentDescription("Favorite").performClick()
        composeTestRule.onNodeWithContentDescription("Mark as read").performClick()
        composeTestRule.onNodeWithContentDescription("Previous chapter").performClick()
        composeTestRule.onNodeWithContentDescription("Next chapter").performClick()

        assertEquals(1, favorite)
        assertEquals(1, readUpToHere)
        assertEquals(listOf(ChapterId("before"), ChapterId("after")), opened)
    }

    @Test
    fun `given the only chapter when shown then there is no chapter to move to`() {
        setContent(ready())

        composeTestRule.onNodeWithContentDescription("Previous chapter").assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription("Next chapter").assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription("Favorite").assertIsEnabled()
    }

    @Test
    fun `given a read favorite chapter when shown then the bar says so`() {
        setContent(ready(isRead = true, isFavorite = true))

        composeTestRule.onNodeWithContentDescription("Read").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mark as read").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Unfavorite").assertIsDisplayed()
    }

    @Test
    fun `given the top bar when back is clicked then going back is requested`() {
        var back = 0
        setContent(ready(), onBackClick = { back++ })

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, back)
    }

    @Test
    fun `given a view model when the bar is used then the use cases are called`() {
        val calls = CopyOnWriteArrayList<String>()
        val viewModel = viewModel(calls)
        composeTestRule.setContent {
            InkyTheme {
                SeriesChapterReaderScreen(
                    viewModel = viewModel,
                    snackbarHostState = remember { SnackbarHostState() },
                    onBackClick = {},
                    onChapterClick = {},
                )
            }
        }
        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Chapter Finished"),
            timeoutMillis = 5_000,
        )

        composeTestRule.onNodeWithContentDescription("Favorite").performClick()
        composeTestRule.onNodeWithContentDescription("Mark as read").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            calls.toSet() == setOf("read", "favorite", "read up to here")
        }
    }

    private fun viewModel(calls: MutableList<String>) =
        SeriesChapterReaderViewModel(
            navKey = SeriesChapterReaderRoute(SeriesId("series"), ChapterId("chapter")),
            getChapter =
                GetChapter {
                    flowOf(
                        ChapterForOverview(
                            chapter =
                                Chapter(
                                    id = ChapterId("chapter"),
                                    index = 1u,
                                    title = null,
                                    updatedAt = Instant.fromEpochSeconds(0),
                                ),
                            isRead = false,
                        )
                    )
                },
            getSurroundingChapters = GetSurroundingChapters { SurroundingChapters().right() },
            getChapterImages = GetChapterImages { persistentListOf("page").right() },
            isFavorite = IsFavoriteFlow { flowOf(false) },
            toggleFavorite =
                ToggleFavorite {
                    calls += "favorite"
                    true.right()
                },
            setRead = SetRead { _, _ -> Unit.also { calls += "read" }.right() },
            setReadUpToChapter =
                SetReadUpToChapter { Unit.also { calls += "read up to here" }.right() },
        )

    private fun ready(
        pages: List<String> = listOf("page"),
        isRead: Boolean = false,
        isFavorite: Boolean = false,
        previous: ChapterId? = null,
        next: ChapterId? = null,
    ) =
        SeriesChapterReaderScreenState.Ready(
            title = "12 - The return",
            isFavorite = isFavorite,
            isRead = isRead,
            surrounding = SurroundingChapters(previous = previous, next = next),
            images = pages.toImmutableList(),
        )

    private fun setContent(
        state: SeriesChapterReaderScreenState,
        onBackClick: () -> Unit = {},
        onChapterClick: (ChapterId) -> Unit = {},
        toggleFavorite: () -> Unit = {},
        setRead: () -> Unit = {},
        setReadUpToHere: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            InkyTheme {
                SeriesChapterReaderScreen(
                    state = state,
                    onBackClick = onBackClick,
                    onChapterClick = onChapterClick,
                    toggleFavorite = toggleFavorite,
                    setRead = setRead,
                    setReadUpToHere = setReadUpToHere,
                )
            }
        }
    }
}
