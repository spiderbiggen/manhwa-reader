package com.spiderbiggen.manga.design.components.list

import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.spiderbiggen.manga.design.theme.readContentAlpha

/** An entry of a segmented list of things to read, which recedes once it has been read. */
@Composable
fun ReadStateListItem(
    isRead: Boolean,
    shapes: ListItemShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable (() -> Unit)? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val contentColor = readStateColor(scheme.onSurface, isRead = isRead, surface = scheme.surface)
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier,
        leadingContent = leadingContent,
        supportingContent = supportingContent,
        colors =
            ListItemDefaults.segmentedColors(
                containerColor = scheme.surfaceContainer,
                contentColor = contentColor,
                leadingContentColor = contentColor,
                supportingContentColor = contentColor,
            ),
        content = content,
    )
}

/** The colour of content in a list on [surface], dimmed when it has been read. */
internal fun readStateColor(color: Color, isRead: Boolean, surface: Color): Color =
    if (isRead) color.copy(alpha = color.alpha * readContentAlpha(surface)) else color
