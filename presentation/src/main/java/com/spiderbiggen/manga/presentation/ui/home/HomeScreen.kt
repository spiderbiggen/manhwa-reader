package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
            when (target) {
                HomeScreenState.Loading -> LoadingShelves(Modifier.padding(contentPadding))
                HomeScreenState.Empty ->
                    Message(stringResource(R.string.home_empty), Modifier.padding(contentPadding))
                is HomeScreenState.Error ->
                    Message(
                        text = stringResource(R.string.home_error),
                        detail = target.message,
                        modifier = Modifier.padding(contentPadding),
                        action = {
                            Button(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
                        },
                    )
                is HomeScreenState.Content ->
                    HomeShelves(
                        state = target.shelves,
                        updateNotice = updateNotice,
                        onDismissUpdate = onDismissUpdate,
                        onChangelogClick = onChangelogClick,
                        onSeriesClick = onSeriesClick,
                        contentPadding = contentPadding,
                    )
            }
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

@Composable
private fun Message(
    text: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxSize().padding(32.dp)) {
        Column(
            modifier = Modifier.align(Alignment.Center),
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
    }
}
