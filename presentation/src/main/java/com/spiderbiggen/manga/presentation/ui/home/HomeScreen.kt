package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.design.components.InkyLogo
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.components.shelf.CoverCard
import com.spiderbiggen.manga.design.components.shelf.GenreChips
import com.spiderbiggen.manga.design.components.shelf.HeroCard
import com.spiderbiggen.manga.design.components.shelf.ShelfHeader
import com.spiderbiggen.manga.design.components.shelf.WideCard
import com.spiderbiggen.manga.design.components.topappbar.InkyTopAppBar
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.CoverImage
import com.spiderbiggen.manga.presentation.components.ProfileIcon
import com.spiderbiggen.manga.presentation.ui.home.model.HomeViewData
import com.spiderbiggen.manga.presentation.ui.main.MainNavigationBar
import com.spiderbiggen.manga.presentation.ui.main.MainTab
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

// The drop is narrower than its square icon. This keeps its edge close to the start of the bar.
private val LogoOffset = (-4).dp
private val ShelfCoverWidth = 112.dp
private val RankedCoverWidth = 136.dp
private val ShelfPadding = PaddingValues(horizontal = 16.dp)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    onLibraryClick: () -> Unit,
) {
    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.snackbarFlow.collect { snackbarHostState.showSnackbar(it) }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        onProfileClick = onProfileClick,
        onSeriesClick = onSeriesClick,
        onLibraryClick = onLibraryClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ModifierMissing")
@Composable
fun HomeScreen(
    state: HomeViewData,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    onLibraryClick: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            InkyTopAppBar(
                title = { InkyLogo(Modifier.offset(x = LogoOffset)) },
                actions = { IconButton(onClick = onProfileClick) { ProfileIcon(profileState) } },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            MainNavigationBar(
                selected = MainTab.Home,
                onHomeClick = {},
                onLibraryClick = onLibraryClick,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { contentPadding ->
        if (state.isEmpty) {
            Box(Modifier.fillMaxSize().padding(contentPadding).padding(32.dp)) {
                Text(
                    text = stringResource(R.string.home_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        } else {
            HomeShelves(state, onSeriesClick, contentPadding)
        }
    }
}

@Composable
private fun HomeShelves(
    state: HomeViewData,
    onSeriesClick: (SeriesId) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding + PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        state.hero?.let { hero ->
            item(key = "hero") {
                val ratingAndReason =
                    listOfNotNull(hero.rating?.let { ratingText(it) }, heroReason(hero.reason))
                HeroCard(
                    cover = { CoverImage(hero.coverImage, contentDescription = null) },
                    label = stringResource(R.string.home_hero_label),
                    title = hero.title,
                    genres = hero.genres.take(GENRES_SHOWN).joinToString(" · ").ifEmpty { null },
                    reason = ratingAndReason.joinToString(" · ").ifEmpty { null },
                    onClick = { onSeriesClick(hero.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        if (state.topPicks.isNotEmpty()) {
            item(key = "top-picks") { TopPicks(state, onSeriesClick) }
        }
        if (state.continueReading.isNotEmpty()) {
            item(key = "continue-reading") { ContinueReading(state, onSeriesClick) }
        }
        state.becauseYouRead?.let { shelf ->
            item(key = "because-you-read") {
                Shelf(stringResource(R.string.home_because_you_read, shelf.sourceTitle)) {
                    LazyRow(
                        contentPadding = ShelfPadding,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(shelf.series, key = { it.id.value }) { series ->
                            CoverCard(
                                cover = { CoverImage(series.coverImage, null) },
                                title = series.title,
                                subtitle = series.rating?.let { ratingText(it) },
                                onClick = { onSeriesClick(series.id) },
                                width = ShelfCoverWidth,
                            )
                        }
                    }
                }
            }
        }
        if (state.topRatedByGenre.isNotEmpty()) {
            item(key = "top-rated") { TopRatedByGenre(state, onSeriesClick) }
        }
        if (state.backFromHiatus.isNotEmpty()) {
            item(key = "back-from-hiatus") { BackFromHiatus(state, onSeriesClick) }
        }
    }
}

@Composable
private fun TopPicks(state: HomeViewData, onSeriesClick: (SeriesId) -> Unit) {
    Shelf(stringResource(R.string.home_top_picks)) {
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
private fun ContinueReading(state: HomeViewData, onSeriesClick: (SeriesId) -> Unit) {
    Shelf(stringResource(R.string.home_continue_reading)) {
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.continueReading, key = { it.id.value }) { series ->
                CoverCard(
                    cover = { CoverImage(series.coverImage, null) },
                    title = series.title,
                    subtitle = series.chapter?.let { stringResource(R.string.home_chapter, it) },
                    progress = series.progress,
                    onClick = { onSeriesClick(series.id) },
                    width = ShelfCoverWidth,
                )
            }
        }
    }
}

@Composable
private fun TopRatedByGenre(state: HomeViewData, onSeriesClick: (SeriesId) -> Unit) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val genres =
        remember(state.topRatedByGenre) { state.topRatedByGenre.map { it.genre }.toImmutableList() }
    val shelf =
        state.topRatedByGenre.firstOrNull { it.genre == selected } ?: state.topRatedByGenre.first()
    Shelf(stringResource(R.string.home_top_rated_by_genre)) {
        GenreChips(genres = genres, selected = shelf.genre, onSelect = { selected = it })
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(shelf.series, key = { _, series -> series.id.value }) { index, series ->
                CoverCard(
                    cover = { CoverImage(series.coverImage, null) },
                    title = series.title,
                    subtitle = series.rating?.let { ratingText(it) },
                    rank = index + 1,
                    onClick = { onSeriesClick(series.id) },
                    width = RankedCoverWidth,
                )
            }
        }
    }
}

@Composable
private fun BackFromHiatus(state: HomeViewData, onSeriesClick: (SeriesId) -> Unit) {
    Shelf(stringResource(R.string.home_back_from_hiatus)) {
        LazyRow(
            contentPadding = ShelfPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.backFromHiatus, key = { it.id.value }) { series ->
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
                )
            }
        }
    }
}

@Composable
private fun Shelf(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
