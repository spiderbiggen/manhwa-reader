package com.spiderbiggen.manga.presentation.ui.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun PreviewSeriesCoverCard(
    @PreviewParameter(SeriesCardViewDataProvider::class) state: SeriesViewData
) {
    val context = LocalPlatformContext.current
    val previewHandler = AsyncImagePreviewHandler {
        ResourcesCompat.getDrawable(context.resources, R.mipmap.preview_cover_placeholder, null)!!
            .asImage()
    }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        InkyTheme {
            Surface {
                SeriesCoverCard(
                    series = state,
                    onSeriesClick = {},
                    onSeriesFavoriteToggleClick = {},
                    modifier = Modifier.padding(8.dp).width(105.dp),
                )
            }
        }
    }
}

internal class SeriesCardViewDataProvider : SeriesViewDataProvider() {
    override val values: Sequence<SeriesViewData>
        get() =
            super.values.flatMap {
                sequenceOf(
                    it.copy(totalChapterCount = 200),
                    it.copy(readChapterCount = 1, totalChapterCount = 200),
                    it.copy(readChapterCount = 100, totalChapterCount = 200),
                    it.copy(readChapterCount = 199, totalChapterCount = 200),
                    it.copy(readChapterCount = 200, totalChapterCount = 200),
                )
            } +
                listOf(LIGHT_DOMINANT_COLOR, DARK_DOMINANT_COLOR).map {
                    super.values.first().copy(dominantColor = it, totalChapterCount = 200)
                }
}

private const val LIGHT_DOMINANT_COLOR = 0xFFF8D890.toInt()
private const val DARK_DOMINANT_COLOR = 0xFF201818.toInt()

internal open class SeriesViewDataProvider : PreviewParameterProvider<SeriesViewData> {

    override val values: Sequence<SeriesViewData>
        get() {
            return sequenceOf(
                SeriesViewData(
                    source = "Asura",
                    id = SeriesId("1"),
                    title = TITLE,
                    coverImage = COVER_IMAGE,
                    status = "Ongoing",
                    updatedAt = DATE_STRING,
                    isFavorite = false,
                    isRead = false,
                    dominantColor = WARM_DOMINANT_COLOR,
                ),
                SeriesViewData(
                    source = "Asura",
                    id = SeriesId("2"),
                    title = TITLE,
                    coverImage = COVER_IMAGE,
                    status = "Ongoing",
                    updatedAt = DATE_STRING,
                    isFavorite = true,
                    isRead = true,
                    dominantColor = COOL_DOMINANT_COLOR,
                ),
            )
        }

    private companion object {
        private const val DATE_STRING = "2023-04-23"
        private const val TITLE = "Heavenly Martial God"
        private const val COVER_IMAGE =
            "https://www.asurascans.com/wp-content/uploads/2021/09/martialgod.jpg"
        private const val WARM_DOMINANT_COLOR = 0xFF8B4513.toInt()
        private const val COOL_DOMINANT_COLOR = 0xFF2F4F4F.toInt()
    }
}
