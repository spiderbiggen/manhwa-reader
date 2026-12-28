package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.components.shelf.CoverCard
import com.spiderbiggen.manga.design.components.shelf.GenreChips
import com.spiderbiggen.manga.design.components.shelf.HeroCard
import com.spiderbiggen.manga.design.components.shelf.ShelfHeader
import com.spiderbiggen.manga.design.components.shelf.WideCard
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.CoverImage
import com.spiderbiggen.manga.presentation.ui.home.model.BecauseYouReadViewData
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.ui.home.model.PickViewData
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeCard
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

private val ShelfCoverWidth = 112.dp
private val RankedCoverWidth = 136.dp
private val ShelfPadding = PaddingValues(horizontal = 16.dp)

/** How the items of the shelves move when they come, go or change place. */
private class ItemMotion(
    val fade: FiniteAnimationSpec<Float>,
    val placement: FiniteAnimationSpec<IntOffset>,
)

@Composable
private fun rememberItemMotion(): ItemMotion {
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val placement = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    return remember(fade, placement) { ItemMotion(fade, placement) }
}

private fun LazyItemScope.animated(motion: ItemMotion): Modifier =
    Modifier.animateItem(
        fadeInSpec = motion.fade,
        placementSpec = motion.placement,
        fadeOutSpec = motion.fade,
    )

@Composable
internal fun HomeShelves(
    state: HomeViewData,
    updateNotice: UpdateNoticeViewData?,
    onDismissUpdate: () -> Unit,
    onChangelogClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    contentPadding: PaddingValues,
) {
    val motion = rememberItemMotion()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding + PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        if (updateNotice != null) {
            item(key = "update-notice", contentType = "update-notice") {
                UpdateNoticeCard(
                    notice = updateNotice,
                    onDismiss = onDismissUpdate,
                    onShowChangelog = onChangelogClick,
                    modifier = animated(motion).padding(horizontal = 16.dp),
                )
            }
        }
        state.hero?.let { hero ->
            item(key = "hero", contentType = "hero") { Hero(hero, onSeriesClick, animated(motion)) }
        }
        if (state.topPicks.isNotEmpty()) {
            item(key = "top-picks", contentType = "top-picks") {
                TopPicks(state, onSeriesClick, animated(motion))
            }
        }
        if (state.continueReading.isNotEmpty()) {
            item(key = "continue-reading", contentType = "continue-reading") {
                ContinueReading(state, onSeriesClick, motion, animated(motion))
            }
        }
        state.becauseYouRead?.let { shelf ->
            item(key = "because-you-read", contentType = "because-you-read") {
                BecauseYouRead(shelf, onSeriesClick, motion, animated(motion))
            }
        }
        if (state.topRatedByGenre.isNotEmpty()) {
            item(key = "top-rated", contentType = "top-rated") {
                TopRatedByGenre(state, onSeriesClick, motion, animated(motion))
            }
        }
        if (state.backFromHiatus.isNotEmpty()) {
            item(key = "back-from-hiatus", contentType = "back-from-hiatus") {
                BackFromHiatus(state, onSeriesClick, motion, animated(motion))
            }
        }
    }
}

@Composable
private fun BecauseYouRead(
    shelf: BecauseYouReadViewData,
    onSeriesClick: (SeriesId) -> Unit,
    motion: ItemMotion,
    modifier: Modifier = Modifier,
) {
    Shelf(
        title = stringResource(R.string.home_because_you_read, shelf.sourceTitle),
        modifier = modifier,
    ) {
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(shelf.series, key = { it.id.value }, contentType = { "cover" }) { series ->
                CoverCard(
                    cover = { CoverImage(series.coverImage, null) },
                    title = series.title,
                    subtitle = series.rating?.let { ratingText(it) },
                    onClick = { onSeriesClick(series.id) },
                    modifier = animated(motion),
                    width = ShelfCoverWidth,
                )
            }
        }
    }
}

@Composable
private fun TopPicks(
    state: HomeViewData,
    onSeriesClick: (SeriesId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Shelf(stringResource(R.string.home_top_picks), modifier) {
        // A grid inside the list would need a fixed height, so the rows are laid out by hand.
        Column3(state.topPicks) { pick ->
            CoverCard(
                cover = { CoverImage(pick.coverImage, null) },
                title = pick.title,
                subtitle = pickReason(pick.reason, pick.genres),
                subtitleColor = MaterialTheme.colorScheme.primary,
                badge = pick.badge?.let { badgeText(it) },
                onClick = { onSeriesClick(pick.id) },
            )
        }
    }
}

@Composable
private fun ContinueReading(
    state: HomeViewData,
    onSeriesClick: (SeriesId) -> Unit,
    motion: ItemMotion,
    modifier: Modifier = Modifier,
) {
    Shelf(stringResource(R.string.home_continue_reading), modifier) {
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.continueReading, key = { it.id.value }, contentType = { "cover" }) { series
                ->
                CoverCard(
                    cover = { CoverImage(series.coverImage, null) },
                    title = series.title,
                    subtitle = series.chapter?.let { stringResource(R.string.home_chapter, it) },
                    progress = series.progress,
                    onClick = { onSeriesClick(series.id) },
                    modifier = animated(motion),
                    width = ShelfCoverWidth,
                )
            }
        }
    }
}

@Composable
private fun TopRatedByGenre(
    state: HomeViewData,
    onSeriesClick: (SeriesId) -> Unit,
    motion: ItemMotion,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val genres =
        remember(state.topRatedByGenre) { state.topRatedByGenre.map { it.genre }.toImmutableList() }
    val shelf =
        state.topRatedByGenre.firstOrNull { it.genre == selected } ?: state.topRatedByGenre.first()
    Shelf(stringResource(R.string.home_top_rated_by_genre), modifier) {
        GenreChips(genres = genres, selected = shelf.genre, onSelect = { selected = it })
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                shelf.series,
                key = { _, series -> series.id.value },
                contentType = { _, _ -> "cover" },
            ) { index, series ->
                CoverCard(
                    cover = { CoverImage(series.coverImage, null) },
                    title = series.title,
                    subtitle = series.rating?.let { ratingText(it) },
                    rank = index + 1,
                    onClick = { onSeriesClick(series.id) },
                    modifier = animated(motion),
                    width = RankedCoverWidth,
                )
            }
        }
    }
}

@Composable
private fun BackFromHiatus(
    state: HomeViewData,
    onSeriesClick: (SeriesId) -> Unit,
    motion: ItemMotion,
    modifier: Modifier = Modifier,
) {
    Shelf(stringResource(R.string.home_back_from_hiatus), modifier) {
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.backFromHiatus, key = { it.id.value }, contentType = { "wide-card" }) {
                series ->
                WideCard(
                    cover = { CoverImage(series.coverImage, null) },
                    highlight = stringResource(R.string.home_badge_returned),
                    title = series.title,
                    details =
                        listOfNotNull(
                                (series.genres.take(1) +
                                        listOfNotNull(series.rating?.let { ratingText(it) }))
                                    .joinToString(" · ")
                                    .ifEmpty { null },
                                series.latestChapter?.let {
                                    stringResource(R.string.home_latest_chapter, chapterText(it))
                                },
                            )
                            .toImmutableList(),
                    onClick = { onSeriesClick(series.id) },
                    modifier = animated(motion),
                )
            }
        }
    }
}

@Composable
private fun Shelf(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShelfHeader(title)
        content()
    }
}

/** Lays [items] out in rows of three that share the width. */
@Composable
private fun <T> Column3(items: ImmutableList<T>, cell: @Composable (T) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.chunked(PICK_COLUMNS).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { Box(Modifier.weight(1f)) { cell(it) } }
                repeat(PICK_COLUMNS - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

private const val PICK_COLUMNS = 3
private const val GENRES_SHOWN = 3

@Composable
private fun Hero(
    hero: PickViewData,
    onSeriesClick: (SeriesId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ratingAndReason =
        listOfNotNull(hero.rating?.let { ratingText(it) }, heroReason(hero.reason))
    HeroCard(
        cover = { CoverImage(hero.coverImage, contentDescription = null) },
        label = stringResource(R.string.home_hero_label),
        title = hero.title,
        genres = hero.genres.take(GENRES_SHOWN).joinToString(" · ").ifEmpty { null },
        reason = ratingAndReason.joinToString(" · ").ifEmpty { null },
        onClick = { onSeriesClick(hero.id) },
        modifier = modifier.padding(horizontal = 16.dp),
    )
}
