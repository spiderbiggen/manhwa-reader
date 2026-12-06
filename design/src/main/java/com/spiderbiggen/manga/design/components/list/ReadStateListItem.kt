package com.spiderbiggen.manga.design.components.list

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.theme.readContentAlpha

private val MinHeight = 48.dp
private val ContentPadding = PaddingValues(start = 8.dp, top = 8.dp, end = 16.dp, bottom = 8.dp)

/**
 * An entry of a segmented list of things to read, which recedes once it has been read.
 *
 * This is deliberately more compact than [androidx.compose.material3.SegmentedListItem], whose
 * minimum height of 56dp (72dp with supporting content) cannot be lowered and makes long lists of
 * short entries sprawl. Pass [shapes] from [androidx.compose.material3.ListItemDefaults].
 */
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = if (isPressed) shapes.pressedShape else shapes.shape,
        color = scheme.surfaceContainer,
        contentColor = readStateColor(scheme.onSurface, isRead = isRead, surface = scheme.surface),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = MinHeight).padding(ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingContent?.invoke()
            Column(verticalArrangement = Arrangement.Center) {
                content()
                supportingContent?.invoke()
            }
        }
    }
}

/** The colour of content in a list on [surface], dimmed when it has been read. */
internal fun readStateColor(color: Color, isRead: Boolean, surface: Color): Color =
    if (isRead) color.copy(alpha = color.alpha * readContentAlpha(surface)) else color
