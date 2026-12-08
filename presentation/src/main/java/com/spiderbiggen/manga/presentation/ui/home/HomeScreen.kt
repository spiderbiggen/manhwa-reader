package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.design.components.InkyLogo
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.components.shelf.HomeSkeleton
import com.spiderbiggen.manga.design.components.topappbar.InkyTopAppBar
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.ProfileIcon
import com.spiderbiggen.manga.presentation.ui.home.model.HomeScreenState
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeCard
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData

// The drop is narrower than its square icon. This keeps its edge close to the start of the bar.
private val LogoOffset = (-4).dp

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    updateNotice: UpdateNoticeViewData? = null,
    onDismissUpdate: () -> Unit = {},
    onChangelogClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        profileState = profileState,
        onProfileClick = onProfileClick,
        onSeriesClick = onSeriesClick,
        onRetry = viewModel::onRetry,
        updateNotice = updateNotice,
        onDismissUpdate = onDismissUpdate,
        onChangelogClick = onChangelogClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ModifierMissing")
@Composable
fun HomeScreen(
    state: HomeScreenState,
    snackbarHostState: SnackbarHostState,
    profileState: ProfileState,
    onProfileClick: () -> Unit,
    onSeriesClick: (SeriesId) -> Unit,
    onRetry: () -> Unit,
    updateNotice: UpdateNoticeViewData? = null,
    onDismissUpdate: () -> Unit = {},
    onChangelogClick: () -> Unit = {},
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { contentPadding ->
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        // Only a change of kind fades. New shelves in the content are animated by the list.
        AnimatedContent(
            targetState = state,
            contentKey = { it::class },
            transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
            label = "home state",
        ) { target ->
            if (target is HomeScreenState.Content) {
                HomeShelves(
                    state = target.shelves,
                    updateNotice = updateNotice,
                    onDismissUpdate = onDismissUpdate,
                    onChangelogClick = onChangelogClick,
                    onSeriesClick = onSeriesClick,
                    contentPadding = contentPadding,
                )
            } else {
                Placeholder(
                    updateNotice = updateNotice,
                    onDismissUpdate = onDismissUpdate,
                    onChangelogClick = onChangelogClick,
                    modifier = Modifier.padding(contentPadding),
                ) {
                    when (target) {
                        HomeScreenState.Loading -> LoadingShelves()
                        HomeScreenState.Empty -> Message(stringResource(R.string.home_empty))
                        is HomeScreenState.Error ->
                            Message(
                                text = stringResource(R.string.home_error),
                                detail = target.message,
                                action = {
                                    Button(onClick = onRetry) {
                                        Text(stringResource(R.string.home_retry))
                                    }
                                },
                            )
                        is HomeScreenState.Content -> Unit
                    }
                }
            }
        }
    }
}

/** A state without shelves. It scrolls, so the notice never pushes [content] off the screen. */
@Composable
private fun Placeholder(
    updateNotice: UpdateNoticeViewData?,
    onDismissUpdate: () -> Unit,
    onChangelogClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
        ) {
            if (updateNotice != null) {
                UpdateNoticeCard(
                    notice = updateNotice,
                    onDismiss = onDismissUpdate,
                    onShowChangelog = onChangelogClick,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                )
            }
            content()
        }
    }
}

@Composable
private fun LoadingShelves(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_loading)
    HomeSkeleton(
        modifier =
            modifier.fillMaxSize().semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            }
    )
}

/** A message in the middle of the space that is left. */
@Composable
private fun ColumnScope.Message(
    text: String,
    detail: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Spacer(Modifier.weight(1f))
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        action?.invoke()
    }
    Spacer(Modifier.weight(1f))
}
