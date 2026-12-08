package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.chapter.Chapter
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.ChapterRowData
import kotlin.time.Clock.System.now
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

@PreviewLightDark
@PreviewFontScale
@PreviewScreenSizes
@Composable
private fun PreviewChapters(
    @PreviewParameter(ChapterOverviewScreenStateProvider::class) state: SeriesChapterScreenState
) {
    val isRefreshing = remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    InkyTheme {
        ChapterListScreen(
            state = state,
            snackbarHostState = snackbarHostState,
            isRefreshing = isRefreshing.value,
            onRefresh = {
                coroutineScope.launch {
                    isRefreshing.value = true
                    delay(2000.milliseconds)
                    isRefreshing.value = false
                }
            },
            onChapterClick = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Clicked on chapter $it")
                }
            },
        )
    }
}

class ChapterOverviewScreenStateProvider :
    PreviewParameterProvider<SeriesChapterScreenState.Ready> {
    override val values: Sequence<SeriesChapterScreenState.Ready>
        get() {
            val title = "Heavenly Martial God"
            return sequenceOf(
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = false,
                    chapters = ChapterPreviewData.values.take(1).toImmutableList(),
                ),
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = false,
                    chapters = ChapterPreviewData.values.toImmutableList(),
                ),
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = true,
                    chapters = ChapterPreviewData.values.toImmutableList(),
                ),
            )
        }
}

private object ChapterPreviewData {

    private const val CHAPTER_DATE = "2023-04-12"
    private val mapChapterRowData = MapChapterRowData()

    val values: Sequence<ChapterRowData>
        get() =
            sequenceOf(
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000000"),
                                index = 30u,
                                title = null,
                                date = LocalDate.parse("2023-04-16"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000001"),
                                index = 29u,
                                subIndex = 5u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000002"),
                                index = 29u,
                                subIndex = 4u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000003"),
                                index = 29u,
                                subIndex = 3u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000004"),
                                index = 29u,
                                subIndex = 2u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000005"),
                                index = 29u,
                                subIndex = 1u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000006"),
                                index = 29u,
                                title = null,
                                date = LocalDate.parse("2023-03-15"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000007"),
                                index = 28u,
                                title =
                                    "Long title to make the title take two lines at least and just a bit more",
                                date = LocalDate.parse("2023-02-28"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
            )
}
