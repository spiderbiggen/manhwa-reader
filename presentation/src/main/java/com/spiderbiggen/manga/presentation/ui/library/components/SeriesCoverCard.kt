package com.spiderbiggen.manga.presentation.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.compose.dropUnlessStarted
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.ConstraintsSizeResolver
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import com.spiderbiggen.manga.design.components.FavoriteToggle
import com.spiderbiggen.manga.design.components.GappedLinearProgressIndicator
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData

@Composable
fun SeriesCoverCard(
    series: SeriesViewData,
    onSeriesClick: (SeriesId) -> Unit,
    onSeriesFavoriteToggleClick: (SeriesId) -> Unit,
    modifier: Modifier = Modifier,
    coverSizeResolver: ConstraintsSizeResolver = rememberConstraintsSizeResolver(),
) {
    val scrim = MaterialTheme.colorScheme.scrim
    val accentColor =
        remember(series.dominantColor, scrim) { coverAccentColor(series.dominantColor, scrim) }
    val favoriteButtonBrush = remember(accentColor) { favoriteButtonBrush(accentColor) }
    Card(
        onClick = dropUnlessStarted { onSeriesClick(series.id) },
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f)) {
            AsyncImage(
                model =
                    ImageRequest.Builder(LocalPlatformContext.current)
                        .data(series.coverImage)
                        .size(coverSizeResolver)
                        .build(),
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier.fillMaxSize()
                        .alpha(if (series.isRead) 0.55f else 1f)
                        .then(coverSizeResolver),
            )

            CoverDetails(
                title = series.title,
                isRead = series.isRead,
                accentColor = accentColor,
                progress = { series.readProgress },
                unreadBadge = series.unreadBadge,
            )

            IconButton(
                modifier =
                    Modifier.align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(favoriteButtonBrush),
                onClick = { onSeriesFavoriteToggleClick(series.id) },
            ) {
                FavoriteToggle(
                    isFavorite = series.isFavorite,
                    contentColor = Color.White,
                    favoriteContentColor = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun BoxScope.CoverDetails(
    title: String,
    isRead: Boolean,
    accentColor: Color,
    progress: () -> Float,
    unreadBadge: String?,
) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .fillMaxHeight(0.45f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colorStops =
                            arrayOf(
                                0f to Color.Transparent,
                                0.55f to accentColor.copy(alpha = 0.65f),
                                1f to accentColor,
                            )
                    )
                )
                .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
            val titleStyle =
                when {
                    isRead -> MaterialTheme.typography.titleSmall
                    else -> MaterialTheme.typography.titleSmallEmphasized
                }
            Text(
                text = title,
                style =
                    titleStyle.copy(
                        shadow =
                            Shadow(
                                color = Color.Black,
                                offset = Offset(0f, 2f),
                                blurRadius = 4f,
                            )
                    ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            CoverProgress(progress = progress, unreadBadge = unreadBadge)
        }
    }
}

@Composable
private fun CoverProgress(progress: () -> Float, unreadBadge: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        GappedLinearProgressIndicator(
            progress = progress,
            modifier = Modifier.weight(1f),
            // White on a dark track stays visible on any cover colour.
            color = Color.White,
            trackColor = Color.Black.copy(alpha = 0.5f),
            // The unread count takes the place of the stop dot.
            drawStopIndicator =
                if (unreadBadge == null) {
                    {
                        ProgressIndicatorDefaults.drawStopIndicator(
                            drawScope = this,
                            stopSize = ProgressIndicatorDefaults.LinearTrackStopIndicatorSize,
                            color = Color.White,
                            strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                        )
                    }
                } else {
                    {}
                },
        )
        if (unreadBadge != null) {
            Text(
                text = unreadBadge,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

private fun favoriteButtonBrush(accentColor: Color): Brush =
    Brush.radialGradient(colorStops = favoriteButtonColorStops(accentColor).toTypedArray())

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
