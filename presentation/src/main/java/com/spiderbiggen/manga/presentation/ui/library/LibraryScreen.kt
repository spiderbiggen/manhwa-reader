package com.spiderbiggen.manga.presentation.ui.library

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.ConstraintsSizeResolver
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberConstraintsSizeResolver
import com.spiderbiggen.manga.design.components.InkyLogo
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.components.pulltorefresh.PullToRefreshBox
import com.spiderbiggen.manga.design.components.topappbar.InkyTopAppBar
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.presentation.BuildConfig
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.PreloadImages
import com.spiderbiggen.manga.presentation.components.ProfileIcon
import com.spiderbiggen.manga.presentation.ui.library.components.SeriesCoverCard
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenData
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesScreenState
import com.spiderbiggen.manga.presentation.ui.library.model.SeriesViewData
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeCard
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList

private val SeriesGridPhoneMinCardWidth = 110.dp
private val SeriesGridTabletMinCardWidth = 180.dp
private val SeriesGridTabletBreakpoint = 600.dp
private val SeriesFilterSheetHorizontalPadding = 16.dp

// The drop is narrower than its square icon. This keeps its edge close to the start of the bar.
private val LibraryLogoOffset = (-4).dp

private data class SeriesFilterDefinition(
    val filter: SeriesFilter,
    @StringRes val labelResId: Int,
)

private val seriesFilterDefinitions =
    persistentListOf(
        SeriesFilterDefinition(SeriesFilter.Unread, R.string.manga_filter_unread),
        SeriesFilterDefinition(SeriesFilter.Favorites, R.string.manga_filter_favorites),
    )

private const val UPDATE_NOTICE_KEY = "update-notice"

internal fun seriesGridMinCardWidth(maxWidth: Dp) =
    if (maxWidth >= SeriesGridTabletBreakpoint) {
        SeriesGridTabletMinCardWidth
    } else {
        SeriesGridPhoneMinCardWidth
    }

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    updateNotice: UpdateNoticeViewData? = null,
    onDismissUpdate: () -> Unit = {},
    onChangelogClick: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.snackbarFlow.collect {
            snackbarHostState.showSnackbar(it)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    LibraryScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        isRefreshing = isRefreshing,
        onAction = viewModel::onAction,
        onProfileClick = onProfileClick,
        onSeriesClick = onSeriesClick,
        updateNotice = updateNotice,
        onDismissUpdate = onDismissUpdate,
        onChangelogClick = onChangelogClick,
        bottomBar = bottomBar,
    )
}

@Suppress("ModifierMissing")
@Composable
fun LibraryScreen(
    state: SeriesScreenData,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    isRefreshing: Boolean = false,
    onAction: (LibraryAction) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSeriesClick: (SeriesId) -> Unit = {},
    updateNotice: UpdateNoticeViewData? = null,
    onDismissUpdate: () -> Unit = {},
    onChangelogClick: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val series = (state.state as? SeriesScreenState.Ready)?.series ?: persistentListOf()
    SeriesOverviewContent(
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        series = series,
        activeFilters = state.activeFilters,
        isRefreshing = isRefreshing,
        onAction = onAction,
        onProfileClick = onProfileClick,
        onSeriesClick = onSeriesClick,
        updateNotice = updateNotice,
        onDismissUpdate = onDismissUpdate,
        onChangelogClick = onChangelogClick,
        bottomBar = bottomBar,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeriesOverviewContent(
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    series: ImmutableList<SeriesViewData>,
    activeFilters: ImmutableSet<SeriesFilter>,
    isRefreshing: Boolean,
    onAction: (LibraryAction) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSeriesClick: (SeriesId) -> Unit = {},
    updateNotice: UpdateNoticeViewData? = null,
    onDismissUpdate: () -> Unit = {},
    onChangelogClick: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    val lazyGridState = rememberLazyGridState()
    var isFilterSheetVisible by rememberSaveable { mutableStateOf(false) }
    val activeFilterCount = activeFilters.size
    val topAppBarScrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(
            lazyGridState,
            canScroll = { lazyGridState.canScrollForward || lazyGridState.canScrollBackward },
        )

    Box {
        Scaffold(
            topBar = {
                LibraryTopAppBar(
                    profileState = profileState,
                    activeFilterCount = activeFilterCount,
                    topAppBarScrollBehavior = topAppBarScrollBehavior,
                    onProfileClick = onProfileClick,
                    onFilterClick = { isFilterSheetVisible = true },
                )
            },
            bottomBar = bottomBar,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { contentPadding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { onAction(LibraryAction.Refresh) },
                topOffSet = {
                    (topAppBarScrollBehavior.state.heightOffset -
                            topAppBarScrollBehavior.state.heightOffsetLimit)
                        .toInt()
                },
            ) {
                SeriesGrid(
                    series = series,
                    updateNotice = updateNotice,
                    onDismissUpdate = onDismissUpdate,
                    onChangelogClick = onChangelogClick,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                    contentPadding = contentPadding,
                    lazyGridState = lazyGridState,
                    onSeriesClick = onSeriesClick,
                    onFavoriteClick = { onAction(LibraryAction.FavoriteClicked(it)) },
                )
            }
        }

        if (isFilterSheetVisible) {
            FilterSheet(
                activeFilters = activeFilters,
                activeFilterCount = activeFilterCount,
                onAction = onAction,
                onDismiss = { isFilterSheetVisible = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(
    activeFilters: ImmutableSet<SeriesFilter>,
    activeFilterCount: Int,
    onAction: (LibraryAction) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState =
            rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
    ) {
        FilterBottomSheetContent(
            activeFilters = activeFilters,
            activeFilterCount = activeFilterCount,
            onAction = onAction,
        )
    }
}

@Composable
private fun LibraryTopAppBar(
    topAppBarScrollBehavior: TopAppBarScrollBehavior,
    profileState: ProfileState,
    activeFilterCount: Int,
    onProfileClick: () -> Unit,
    onFilterClick: () -> Unit,
) {
    InkyTopAppBar(
        title = { InkyLogo(Modifier.offset(x = LibraryLogoOffset)) },
        actions = {
            if (BuildConfig.DEBUG) {
                IconButton(onClick = { error("crash report") }) {
                    Icon(
                        painter = painterResource(R.drawable.bug_report),
                        contentDescription = "Create a crash report (by crashing)",
                    )
                }
            }
            BadgedBox(
                badge = {
                    if (activeFilterCount > 0) {
                        Badge { Text(activeFilterCount.toString()) }
                    }
                }
            ) {
                IconButton(
                    onClick = onFilterClick,
                    modifier =
                        Modifier.semantics {
                            contentDescription =
                                if (activeFilterCount > 0) {
                                    "Filters, $activeFilterCount active"
                                } else {
                                    "Filters"
                                }
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.filter_list),
                        contentDescription = null,
                    )
                }
            }
            IconButton(onClick = onProfileClick) {
                ProfileIcon(profileState)
            }
        },
        scrollBehavior = topAppBarScrollBehavior,
    )
}

@Composable
private fun SeriesGrid(
    series: ImmutableList<SeriesViewData>,
    updateNotice: UpdateNoticeViewData?,
    onDismissUpdate: () -> Unit,
    onChangelogClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    lazyGridState: LazyGridState = rememberLazyGridState(),
    onSeriesClick: (SeriesId) -> Unit = {},
    onFavoriteClick: (SeriesId) -> Unit = {},
) {
    val floatAnimationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val intOffsetAnimateSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()

    val allImages =
        remember(series) {
            series.map { it.coverImage }.toImmutableList()
        }
    val coverSizeResolver: ConstraintsSizeResolver = rememberConstraintsSizeResolver()
    PreloadImages(
        lazyGridState = lazyGridState,
        items = allImages,
        sizeResolver = { coverSizeResolver },
        preloadCount = 15,
    )

    BoxWithConstraints(modifier = modifier) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = seriesGridMinCardWidth(maxWidth)),
            modifier = Modifier.fillMaxSize(),
            state = lazyGridState,
            contentPadding = contentPadding + PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (updateNotice != null) {
                item(key = UPDATE_NOTICE_KEY, span = { GridItemSpan(maxLineSpan) }) {
                    UpdateNoticeCard(
                        notice = updateNotice,
                        onDismiss = onDismissUpdate,
                        onShowChangelog = onChangelogClick,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            items(
                items = series,
                key = { it.id.value },
            ) { item ->
                SeriesCoverCard(
                    series = item,
                    onSeriesClick = onSeriesClick,
                    onSeriesFavoriteToggleClick = onFavoriteClick,
                    coverSizeResolver = coverSizeResolver,
                    modifier =
                        Modifier.animateItem(
                            fadeInSpec = floatAnimationSpec,
                            placementSpec = intOffsetAnimateSpec,
                            fadeOutSpec = floatAnimationSpec,
                        ),
                )
            }
        }
    }
}

@Composable
private fun FilterBottomSheetContent(
    activeFilters: ImmutableSet<SeriesFilter>,
    activeFilterCount: Int,
    onAction: (LibraryAction) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(horizontal = SeriesFilterSheetHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.manga_filter_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (activeFilterCount > 0) {
                TextButton(onClick = { onAction(LibraryAction.ClearFilters) }) {
                    Text(stringResource(R.string.manga_filter_clear))
                }
            }
        }
        seriesFilterDefinitions.forEach { definition ->
            val selected = definition.filter in activeFilters
            FilterOption(
                label = stringResource(definition.labelResId),
                selected = selected,
                onToggle = {
                    onAction(
                        LibraryAction.SetFilter(
                            filter = definition.filter,
                            enabled = !selected,
                        )
                    )
                },
            )
        }
    }
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onToggle: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(horizontal = SeriesFilterSheetHorizontalPadding),
        trailingContent = { Checkbox(checked = selected, onCheckedChange = null) },
        modifier =
            Modifier.fillMaxWidth()
                .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() }),
    ) {
        Text(label)
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@PreviewFontScale
@PreviewScreenSizes
@Composable
private fun PreviewSeries(
    @PreviewParameter(SeriesOverviewScreenDataProvider::class) state: SeriesScreenData
) {
    val context = LocalPlatformContext.current
    val previewHandler = AsyncImagePreviewHandler {
        ResourcesCompat.getDrawable(context.resources, R.mipmap.preview_cover_placeholder, null)!!
            .asImage()
    }
    val snackbarHostState = remember { SnackbarHostState() }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
        InkyTheme {
            LibraryScreen(
                state = state,
                snackbarHostState = snackbarHostState,
                profileState = ProfileState.Unauthenticated,
            )
        }
    }
}

class SeriesOverviewScreenDataProvider : PreviewParameterProvider<SeriesScreenData> {
    override val values
        get() =
            sequenceOf(
                SeriesScreenData(),
                SeriesScreenData(
                    state =
                        SeriesScreenState.Ready(series = SeriesProvider.values.toImmutableList())
                ),
                SeriesScreenData(
                    activeFilters = persistentSetOf(SeriesFilter.Unread),
                    state =
                        SeriesScreenState.Ready(
                            series = SeriesProvider.values.filter { !it.isRead }.toImmutableList()
                        ),
                ),
                SeriesScreenData(
                    activeFilters = persistentSetOf(SeriesFilter.Favorites),
                    state =
                        SeriesScreenState.Ready(
                            series =
                                SeriesProvider.values.filter { it.isFavorite }.toImmutableList()
                        ),
                ),
            )
}

object SeriesProvider {
    private val baseViewData =
        SeriesViewData(
            source = "Asura",
            id = SeriesId("7df204a8-2d37-42d1-a2e0-e795ae618388"),
            title = "Heavenly Martial God",
            coverImage = "https://www.asurascans.com/wp-content/uploads/2021/09/martialgod.jpg",
            status = "Ongoing",
            updatedAt = "2023-04-23",
            isFavorite = false,
            isRead = false,
            readChapterCount = 4,
            totalChapterCount = 10,
            dominantColor = 0xFF7A4E9B.toInt(),
        )

    val values
        get() =
            sequenceOf(
                baseViewData,
                baseViewData.copy(
                    id = SeriesId("2"),
                    status = "Dropped",
                    isFavorite = true,
                    isRead = false,
                    readChapterCount = 0,
                    totalChapterCount = 10,
                ),
                baseViewData.copy(
                    id = SeriesId("3"),
                    isFavorite = true,
                    isRead = true,
                    readChapterCount = 10,
                    totalChapterCount = 10,
                ),
                baseViewData.copy(
                    id = SeriesId("4"),
                    isFavorite = false,
                    isRead = false,
                    readChapterCount = 334,
                    totalChapterCount = 335,
                    dominantColor = 0xFF3F6E8C.toInt(),
                ),
            )
}
