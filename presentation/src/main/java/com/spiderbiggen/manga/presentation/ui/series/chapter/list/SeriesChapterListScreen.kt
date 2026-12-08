package com.spiderbiggen.manga.presentation.ui.series.chapter.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessStarted
import com.spiderbiggen.manga.design.components.FavoriteToggle
import com.spiderbiggen.manga.design.components.list.ReadStateListItem
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.components.pulltorefresh.PullToRefreshBox
import com.spiderbiggen.manga.design.components.topappbar.InkyTopAppBar
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.chapter.Chapter
import com.spiderbiggen.manga.domain.model.chapter.ChapterForOverview
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.StickyTopEffect
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.ChapterRowData
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.model.NextChapter
import kotlin.time.Clock.System.now
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

@Composable
fun ChapterListScreen(
    viewModel: SeriesChapterListViewModel,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onChapterClick: (ChapterId) -> Unit,
) {
    LaunchedEffect(viewModel) {
        viewModel.snackbarFlow.collect {
            snackbarHostState.showSnackbar(it)
        }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    ChapterListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        isRefreshing = isRefreshing,
        onBackClick = onBackClick,
        onRefresh = viewModel::onRefresh,
        onToggleFavorite = viewModel::onToggleFavorite,
        onChapterClick = onChapterClick,
    )
}

@Suppress("ModifierMissing")
@Composable
fun ChapterListScreen(
    state: SeriesChapterScreenState,
    snackbarHostState: SnackbarHostState,
    isRefreshing: Boolean = false,
    onBackClick: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onChapterClick: (ChapterId) -> Unit = {},
) {
    val lazyListState = rememberLazyListState()
    val topAppBarScrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(
            lazyListState,
            canScroll = { lazyListState.canScrollForward || lazyListState.canScrollBackward },
        )
    val readyState = state as? SeriesChapterScreenState.Ready
    Scaffold(
        topBar = {
            ChapterListTopAppBar(
                onBackClick = onBackClick,
                title = readyState?.title,
                isFavorite = readyState?.isFavorite == true,
                onToggleFavorite = onToggleFavorite,
                topAppBarScrollBehavior = topAppBarScrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            readyState?.nextChapter?.let { next ->
                ReadNextFab(
                    next = next,
                    expanded = !lazyListState.canScrollBackward,
                    onClick = onChapterClick,
                )
            }
        },
    ) { scaffoldPadding ->
        when (state) {
            is SeriesChapterScreenState.Loading -> LoadingState(scaffoldPadding)
            is SeriesChapterScreenState.Error -> ErrorState(scaffoldPadding, state)
            is SeriesChapterScreenState.Ready ->
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    topOffSet = {
                        (topAppBarScrollBehavior.state.heightOffset -
                                topAppBarScrollBehavior.state.heightOffsetLimit)
                            .toInt()
                    },
                ) {
                    ChaptersList(
                        lazyListState = lazyListState,
                        chapters = state.chapters,
                        modifier =
                            Modifier.fillMaxSize()
                                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                        contentPadding =
                            scaffoldPadding +
                                PaddingValues(
                                    bottom = if (state.nextChapter != null) FabListPadding else 0.dp
                                ),
                        onChapterClick = onChapterClick,
                    )
                }
        }
    }
}

@Composable
private fun ChapterListTopAppBar(
    onBackClick: () -> Unit,
    title: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    topAppBarScrollBehavior: TopAppBarScrollBehavior? = null,
) {
    InkyTopAppBar(
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painterResource(R.drawable.arrow_back),
                    stringResource(R.string.action_back),
                )
            }
        },
        title = { title?.let { Text(it) } },
        actions = {
            IconButton(onClick = onToggleFavorite) {
                FavoriteToggle(
                    isFavorite = isFavorite,
                    favoriteContentColor = LocalContentColor.current,
                )
            }
        },
        scrollBehavior = topAppBarScrollBehavior,
    )
}

private val FabListPadding = 80.dp

@Composable
private fun ReadNextFab(
    next: NextChapter,
    expanded: Boolean,
    onClick: (ChapterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chapter = next.chapter
    val number = chapter.subIndex?.let { "${chapter.index}.$it" } ?: chapter.index.toString()
    val label =
        stringResource(
            if (next.hasStarted) R.string.action_read_next_chapter
            else R.string.action_start_reading,
            number,
        )
    ExtendedFloatingActionButton(
        onClick = dropUnlessStarted { onClick(chapter.id) },
        expanded = expanded,
        // The button clears the semantics of its text, so the icon carries the label.
        icon = { Icon(painterResource(R.drawable.arrow_forward), contentDescription = label) },
        text = { Text(label) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator()
    }
}

@Composable
private fun ErrorState(padding: PaddingValues, state: SeriesChapterScreenState.Error) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(state.message, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ChaptersList(
    chapters: ImmutableList<ChapterRowData>,
    onChapterClick: (ChapterId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    lazyListState: LazyListState = rememberLazyListState(),
) {
    val floatAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val intOffsetAnimateSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    StickyTopEffect(chapters, lazyListState)
    LazyColumn(
        modifier = modifier,
        state = lazyListState,
        contentPadding = contentPadding + PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        itemsIndexed(items = chapters, key = { _, item -> item.id.value }) { index, item ->
            ChapterRow(
                item = item,
                shapes = ListItemDefaults.segmentedShapes(index = index, count = chapters.size),
                navigateToChapter = onChapterClick,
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

@Composable
private fun ChapterRow(
    item: ChapterRowData,
    shapes: ListItemShapes,
    navigateToChapter: (ChapterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    ReadStateListItem(
        isRead = item.isRead,
        shapes = shapes,
        onClick = dropUnlessStarted { navigateToChapter(item.id) },
        modifier = modifier,
        leadingContent = { NumberDisplay(item) },
        supportingContent =
            item.title?.let { title ->
                {
                    Text(
                        text = title,
                        style =
                            when {
                                item.isRead -> MaterialTheme.typography.bodyMedium
                                else -> MaterialTheme.typography.bodyMediumEmphasized
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
    ) {
        Text(
            text = item.date,
            style =
                when {
                    item.isRead -> MaterialTheme.typography.titleMedium
                    else -> MaterialTheme.typography.titleMediumEmphasized
                },
        )
    }
}

@Composable
private fun NumberDisplay(item: ChapterRowData, modifier: Modifier = Modifier) {
    val maxTextWidth = rememberMaxTextWidth(MaterialTheme.typography.titleLargeEmphasized)
    val padding = with(LocalDensity.current) { 3.sp.toDp() }
    // Read numbers follow the dimmed content colour of their row.
    val color = if (item.isRead) Color.Unspecified else MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier.widthIn(min = maxTextWidth),
        horizontalArrangement = Arrangement.spacedBy(padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.index.toString(),
            color = color,
            style =
                when {
                    item.isRead -> MaterialTheme.typography.titleLarge
                    else -> MaterialTheme.typography.titleLargeEmphasized
                },
            textAlign = TextAlign.Center,
            modifier = Modifier.alignBy { 0 },
        )
        item.subIndex?.let {
            Text(
                text = it.toString(),
                color = color,
                style =
                    when {
                        item.isRead -> MaterialTheme.typography.titleMedium
                        else -> MaterialTheme.typography.titleMediumEmphasized
                    },
                modifier = Modifier.alignBy { 0 },
            )
        }
    }
}

@Composable
private fun rememberMaxTextWidth(style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, density) {
        with(density) {
            measurer.measure("999", style).size.width.toDp()
        }
    }
}

@PreviewLightDark
@PreviewFontScale
@PreviewScreenSizes
@Composable
private fun PreviewChapters(
    @PreviewParameter(ChapterOverviewScreenStateProvider::class) state: SeriesChapterScreenState
) {
    val isRefreshing = remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    InkyTheme {
        ChapterListScreen(
            state = state,
            snackbarHostState = snackbarHostState,
            isRefreshing = isRefreshing.value,
            onRefresh = {
                coroutineScope.launch {
                    isRefreshing.value = true
                    delay(2000.milliseconds)
                    isRefreshing.value = false
                }
            },
            onChapterClick = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Clicked on chapter $it")
                }
            },
        )
    }
}

class ChapterOverviewScreenStateProvider :
    PreviewParameterProvider<SeriesChapterScreenState.Ready> {
    override val values: Sequence<SeriesChapterScreenState.Ready>
        get() {
            val title = "Heavenly Martial God"
            return sequenceOf(
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = false,
                    chapters = ChapterProvider.values.take(1).toImmutableList(),
                ),
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = false,
                    chapters = ChapterProvider.values.toImmutableList(),
                ),
                SeriesChapterScreenState.Ready(
                    title = title,
                    isFavorite = true,
                    chapters = ChapterProvider.values.toImmutableList(),
                ),
            )
        }
}

private object ChapterProvider {

    private const val CHAPTER_DATE = "2023-04-12"
    private val mapChapterRowData = MapChapterRowData()

    val values: Sequence<ChapterRowData>
        get() =
            sequenceOf(
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000000"),
                                index = 30u,
                                title = null,
                                date = LocalDate.parse("2023-04-16"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000001"),
                                index = 29u,
                                subIndex = 5u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000002"),
                                index = 29u,
                                subIndex = 4u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000003"),
                                index = 29u,
                                subIndex = 3u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000004"),
                                index = 29u,
                                subIndex = 2u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000005"),
                                index = 29u,
                                subIndex = 1u,
                                title = null,
                                date = LocalDate.parse(CHAPTER_DATE),
                                updatedAt = now(),
                            ),
                        isRead = true,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000006"),
                                index = 29u,
                                title = null,
                                date = LocalDate.parse("2023-03-15"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
                mapChapterRowData(
                    ChapterForOverview(
                        chapter =
                            Chapter(
                                id = ChapterId("000007"),
                                index = 28u,
                                title =
                                    "Long title to make the title take two lines at least and just a bit more",
                                date = LocalDate.parse("2023-02-28"),
                                updatedAt = now(),
                            ),
                        isRead = false,
                    )
                ),
            )
}
