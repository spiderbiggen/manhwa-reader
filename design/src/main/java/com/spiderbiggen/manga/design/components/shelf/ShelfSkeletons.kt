package com.spiderbiggen.manga.design.components.shelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.components.skeleton.SkeletonBlock
import com.spiderbiggen.manga.design.theme.InkyTheme

/**
 * The home screen before any shelf has data: a hero and two shelves of covers that take the same
 * space as the real content, so nothing moves when the shelves replace it.
 *
 * The placeholders are hidden from accessibility services, so the screen that shows it should
 * describe the loading state itself.
 */
@Composable
fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        HeroCardSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
        CoverShelfSkeleton(coverWidth = SHELF_COVER_WIDTH)
        CoverShelfSkeleton(coverWidth = SHELF_COVER_WIDTH)
    }
}

/** A placeholder with the size of a [HeroCard]. */
@Composable
fun HeroCardSkeleton(modifier: Modifier = Modifier) {
    SkeletonBlock(
        modifier = modifier.fillMaxWidth().height(HERO_HEIGHT.dp),
        shape = MaterialTheme.shapes.extraLarge,
    )
}

/** A placeholder with the size of a [ShelfHeader] followed by a row of [CoverCard]s. */
@Composable
fun CoverShelfSkeleton(coverWidth: Dp, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkeletonBlock(
            modifier =
                Modifier.padding(horizontal = 16.dp).width(HEADER_WIDTH).height(HEADER_HEIGHT),
            shape = MaterialTheme.shapes.small,
        )
        // A row that cannot be scrolled, so the last cover runs off the edge like it does on a
        // shelf.
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false,
        ) {
            items(COVERS_PER_ROW) { CoverCardSkeleton(width = coverWidth) }
        }
    }
}

/** A placeholder with the size of a [CoverCard]: the cover, the title and the subtitle. */
@Composable
fun CoverCardSkeleton(width: Dp, modifier: Modifier = Modifier) {
    Column(modifier = modifier.width(width), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SkeletonBlock(Modifier.fillMaxWidth().aspectRatio(COVER_ASPECT_RATIO))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth().height(TEXT_HEIGHT), MaterialTheme.shapes.small)
            SkeletonBlock(Modifier.width(width / 2).height(TEXT_HEIGHT), MaterialTheme.shapes.small)
        }
    }
}

private val SHELF_COVER_WIDTH = 112.dp
private val HEADER_WIDTH = 160.dp
private val HEADER_HEIGHT = 24.dp
private val TEXT_HEIGHT = 14.dp
private const val COVERS_PER_ROW = 4

@PreviewLightDark
@Composable
private fun HomeSkeletonPreview() {
    InkyTheme { Surface { HomeSkeleton(Modifier.padding(vertical = 16.dp)) } }
}
