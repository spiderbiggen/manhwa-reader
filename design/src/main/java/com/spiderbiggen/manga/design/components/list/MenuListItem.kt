package com.spiderbiggen.manga.design.components.list

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.spiderbiggen.manga.design.theme.raisedContainer

/**
 * An entry of a segmented menu on a panel. Pass [shapes] from [ListItemDefaults.segmentedShapes]
 * and space the entries by [ListItemDefaults.SegmentedGap].
 */
@Composable
fun MenuListItem(
    title: String,
    @DrawableRes icon: Int,
    shapes: ListItemShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    isHighlighted: Boolean = false,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier,
        leadingContent = { Icon(painterResource(icon), contentDescription = null) },
        trailingContent = trailingContent,
        supportingContent = supportingText?.let { { Text(it) } },
        colors =
            ListItemDefaults.segmentedColors(
                containerColor = scheme.raisedContainer,
                leadingContentColor = scheme.primary,
                supportingContentColor =
                    if (isHighlighted) scheme.primary else scheme.onSurfaceVariant,
            ),
    ) {
        Text(title)
    }
}
