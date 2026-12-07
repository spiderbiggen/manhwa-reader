package com.spiderbiggen.manga.design.components.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The big card at the top of the home screen that suggests one series.
 *
 * @param label what kind of suggestion it is, for example "Pick for you".
 * @param genres the genres of the series on one line.
 * @param reason why it is suggested, for example the rating and the series it is like.
 */
@Composable
fun HeroCard(
    cover: @Composable BoxScope.() -> Unit,
    label: String,
    title: String,
    genres: String?,
    reason: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(HERO_HEIGHT.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .clickable(onClick = onClick)
    ) {
        cover()
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            SCRIM_START to Color.Black.copy(alpha = SCRIM_MIDDLE_ALPHA),
                            1f to Color.Black.copy(alpha = SCRIM_END_ALPHA),
                        )
                    )
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Badge(label)
            Text(
                text = title,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (genres != null) {
                Text(genres, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
            if (reason != null) {
                Text(
                    reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = REASON_ALPHA),
                )
            }
        }
    }
}

internal const val HERO_HEIGHT = 400
private const val SCRIM_START = 0.28f
private const val SCRIM_MIDDLE_ALPHA = 0.55f
private const val SCRIM_END_ALPHA = 0.88f
private const val REASON_ALPHA = 0.9f
