package com.spiderbiggen.manga.presentation.ui.library

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.core.content.res.ResourcesCompat
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@PreviewFontScale
@PreviewScreenSizes
@Composable
private fun PreviewSeries(
    @PreviewParameter(SeriesOverviewScreenDataProvider::class) state: SeriesScreenData
) {
    val context = LocalPlatformContext.current
    val previewHandler = AsyncImagePreviewHandler {
        ResourcesCompat.getDrawable(context.resources, R.mipmap.preview_cover_placeholder, null)!!
            .asImage()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        InkyTheme {
            LibraryScreen(
                state = state,
                snackbarHostState = snackbarHostState,
                profileState = ProfileState.Unauthenticated,
            )
        }
    }
}

class SeriesOverviewScreenDataProvider : PreviewParameterProvider<SeriesScreenData> {
    override val values
        get() =
            sequenceOf(
                SeriesScreenData(),
                SeriesScreenData(
                    state =
                        SeriesScreenState.Ready(series = SeriesPreviewData.values.toImmutableList())
                ),
                SeriesScreenData(
                    activeFilters = persistentSetOf(SeriesFilter.Unread),
                    state =
                        SeriesScreenState.Ready(
                            series =
                                SeriesPreviewData.values.filter { !it.isRead }.toImmutableList()
                        ),
                ),
                SeriesScreenData(
                    activeFilters = persistentSetOf(SeriesFilter.Favorites),
                    state =
                        SeriesScreenState.Ready(
                            series =
                                SeriesPreviewData.values.filter { it.isFavorite }.toImmutableList()
                        ),
                ),
            )
}

object SeriesPreviewData {
    private val baseViewData =
        SeriesViewData(
            source = "Asura",
            id = SeriesId("7df204a8-2d37-42d1-a2e0-e795ae618388"),
            title = "Heavenly Martial God",
            coverImage = "https://www.asurascans.com/wp-content/uploads/2021/09/martialgod.jpg",
            status = "Ongoing",
            updatedAt = "2023-04-23",
            isFavorite = false,
            isRead = false,
            readChapterCount = 4,
            totalChapterCount = 10,
            dominantColor = 0xFF7A4E9B.toInt(),
        )

    val values
        get() =
            sequenceOf(
                baseViewData,
                baseViewData.copy(
                    id = SeriesId("2"),
                    status = "Dropped",
                    isFavorite = true,
                    isRead = false,
                    readChapterCount = 0,
                    totalChapterCount = 10,
                ),
                baseViewData.copy(
                    id = SeriesId("3"),
                    isFavorite = true,
                    isRead = true,
                    readChapterCount = 10,
                    totalChapterCount = 10,
                ),
                baseViewData.copy(
                    id = SeriesId("4"),
                    isFavorite = false,
                    isRead = false,
                    readChapterCount = 334,
                    totalChapterCount = 335,
                    dominantColor = 0xFF3F6E8C.toInt(),
                ),
            )
}
