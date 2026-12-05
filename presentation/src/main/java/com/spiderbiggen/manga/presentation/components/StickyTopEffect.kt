package com.spiderbiggen.manga.presentation.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import kotlinx.collections.immutable.ImmutableCollection

/**
 * Keeps a list that shows its first item at the top when [items] change, so that items added at the
 * start come into view. A keyed list would otherwise stay on the item it showed first. A list that
 * was scrolled further keeps its place.
 */
@Composable
fun StickyTopEffect(items: ImmutableCollection<*>, listState: LazyListState) {
    // A side effect runs before the new items are measured, so the list jumps without first showing
    // the old position.
    SideEffect(items) {
        if (listState.firstVisibleItemIndex == 0) {
            listState.requestScrollToItem(0)
        }
    }
}
