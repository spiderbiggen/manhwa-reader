package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.collections.immutable.ImmutableList

private const val VEIL_ALPHA = 0.7f
private val tileSpacing = 12.dp

/** How far up each column is shifted, repeating across the wall. */
private val columnShifts = listOf(0.dp, (-48).dp, (-24).dp, (-72).dp, (-12).dp, (-60).dp)

/**
 * A staggered wall of covers, veiled so that it stays in the background. Without covers it shows
 * plain tiles. It is decoration, so screen readers skip it.
 */
@Composable
internal fun CoverWall(covers: ImmutableList<String>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.clipToBounds().clearAndSetSemantics {}) {
        val grid = coverWallGrid(maxWidth, maxHeight)
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .padding(horizontal = tileSpacing),
            horizontalArrangement = Arrangement.spacedBy(tileSpacing),
        ) {
            repeat(grid.columns) { column ->
                Column(
                    modifier =
                        Modifier.weight(1f).offset(y = columnShifts[column % columnShifts.size]),
                    verticalArrangement = Arrangement.spacedBy(tileSpacing),
                ) {
                    repeat(grid.rows) { row ->
                        // Too few covers to fill the wall are repeated.
                        val index = row * grid.columns + column
                        CoverTile(covers.getOrNull(index % covers.size.coerceAtLeast(1)))
                    }
                }
            }
        }
        Box(
            Modifier.matchParentSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = VEIL_ALPHA))
        )
    }
}

@Composable
private fun CoverTile(cover: String?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(COVER_ASPECT_RATIO)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        if (cover != null) {
            AsyncImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
