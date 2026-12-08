package com.spiderbiggen.manga.presentation.ui.series.chapter.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.core.content.res.ResourcesCompat
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePainter
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import coil3.compose.asPainter
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.chapter.SurroundingChapters
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.presentation.R
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@PreviewDynamicColors
@PreviewFontScale
@PreviewScreenSizes
@Composable
private fun PreviewReadChapterScreen(
    @PreviewParameter(ReadChapterScreenProvider::class) data: SeriesChapterReaderScreenState.Ready
) {
    val context = LocalPlatformContext.current
    val previewHandler =
        remember(context) {
            AsyncImagePreviewHandler { _, request ->
                when (request.data.toString()) {
                    "1" -> {
                        val image =
                            ResourcesCompat.getDrawable(
                                    context.resources,
                                    R.mipmap.preview_cover_placeholder,
                                    null,
                                )!!
                                .asImage()
                        AsyncImagePainter.State.Success(
                            image.asPainter(context),
                            SuccessResult(image, request),
                        )
                    }

                    "2" -> AsyncImagePainter.State.Loading(null)

                    "3" ->
                        AsyncImagePainter.State.Error(
                            null,
                            ErrorResult(null, request, IllegalStateException("test exception")),
                        )

                    else -> AsyncImagePainter.State.Empty
                }
            }
        }

    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        InkyTheme {
            SeriesChapterReaderScreen(state = data)
        }
    }
}

class ReadChapterScreenProvider : PreviewParameterProvider<SeriesChapterReaderScreenState.Ready> {
    override val values: Sequence<SeriesChapterReaderScreenState.Ready>
        get() =
            sequenceOf(
                SeriesChapterReaderScreenState.Ready(
                    title = "Heavenly Martial God",
                    isFavorite = false,
                    isRead = false,
                    surrounding =
                        SurroundingChapters(
                            previous = null,
                            next = null,
                        ),
                    images =
                        persistentListOf(
                            "1",
                            "2",
                            "3",
                            "4",
                        ),
                ),
                SeriesChapterReaderScreenState.Ready(
                    title = "Heavenly Martial God",
                    isFavorite = true,
                    isRead = true,
                    surrounding =
                        SurroundingChapters(
                            previous = ChapterId(""),
                            next = ChapterId(""),
                        ),
                    images = persistentListOf("1"),
                ),
            )
}
