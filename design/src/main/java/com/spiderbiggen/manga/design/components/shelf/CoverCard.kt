package com.spiderbiggen.manga.design.components.shelf

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A 2:3 cover with a title and one line below it. Used for the cells of the picks grid and for the
 * covers of the shelves.
 *
 * @param cover the image, drawn to fill the cover.
 * @param subtitle the line below the title, for example a chapter number or why it is suggested.
 * @param width the width of the card, or `null` to fill the space it is given.
 * @param badge a short label on the corner of the cover.
 * @param progress how much has been read from 0 to 1, shown as a thin bar on the cover.
 * @param rank a number drawn over the bottom of the cover.
 * @param subtitleColor the color of [subtitle].
 */
@Composable
fun CoverCard(
    cover: @Composable BoxScope.() -> Unit,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    badge: String? = null,
    progress: Float? = null,
    rank: Int? = null,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Column(
        modifier =
            modifier
                .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
                // The card is not clipped, only the cover is: clipping the text below it cuts off
                // the start of the last line at the rounded corner.
                .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .aspectRatio(COVER_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.medium)
        ) {
            cover()
            CoverOverlays(badge = badge, progress = progress, rank = rank)
        }
        // Both lines are reserved, so the height of a card does not depend on its text and a row
        // of covers keeps its height while it is scrolled.
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                minLines = TITLE_LINES,
                maxLines = TITLE_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor,
                minLines = 1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BoxScope.CoverOverlays(badge: String?, progress: Float?, rank: Int?) {
    if (badge != null) {
        Badge(badge, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
    }
    if (progress != null) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .height(4.dp),
            color = Color.White,
            trackColor = Color.Black.copy(alpha = TRACK_ALPHA),
            drawStopIndicator = {},
        )
    }
    if (rank != null) {
        Text(
            text = rank.toString(),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp),
            style =
                MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = RANK_FONT_SIZE,
                    shadow = Shadow(Color.Black.copy(alpha = RANK_SHADOW_ALPHA), blurRadius = 12f),
                ),
            color = Color.White,
        )
    }
}

/** A short label on top of a cover. */
@Composable
fun Badge(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

private const val COVER_ASPECT_RATIO = 2f / 3f
private const val TITLE_LINES = 2
private const val TRACK_ALPHA = 0.5f
private const val RANK_SHADOW_ALPHA = 0.8f
private val RANK_FONT_SIZE = 52.sp
