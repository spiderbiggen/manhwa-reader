package com.spiderbiggen.manga.design.components.skeleton

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/**
 * Sweeps a soft highlight over what it is applied to, to show that the content is still loading.
 */
@Composable
fun Modifier.shimmer(): Modifier {
    val highlight = MaterialTheme.colorScheme.surface.copy(alpha = HIGHLIGHT_ALPHA)
    val progress =
        rememberInfiniteTransition(label = "shimmer")
            .animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(SWEEP_MILLIS, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                label = "shimmer progress",
            )
    return drawWithContent {
        drawContent()
        // The band starts and ends outside of the bounds, so the sweep enters and leaves cleanly.
        val travel = size.width + size.height
        val start = -size.height + travel * progress.value
        drawRect(
            Brush.linearGradient(
                colors = listOf(Color.Transparent, highlight, Color.Transparent),
                start = Offset(start, 0f),
                end = Offset(start + size.height, size.height),
            )
        )
    }
}

/** A shimmering placeholder in the shape of the content that is still loading. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.medium) {
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .shimmer()
    )
}

private const val HIGHLIGHT_ALPHA = 0.45f
private const val SWEEP_MILLIS = 1400
