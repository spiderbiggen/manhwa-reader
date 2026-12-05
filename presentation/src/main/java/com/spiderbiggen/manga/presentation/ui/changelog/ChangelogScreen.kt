package com.spiderbiggen.manga.presentation.ui.changelog

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.plus
import com.spiderbiggen.manga.presentation.components.topappbar.MangaTopAppBar
import com.spiderbiggen.manga.presentation.theme.MangaReaderTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ChangelogScreen(viewModel: ChangelogViewModel, onBackClick: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChangelogScreen(
        state = state,
        installedVersion = installedVersion(LocalAppVersion.current),
        onBackClick = onBackClick,
        onRetryClick = viewModel::load,
    )
}

/** The version name of `1.33.1 (91)`, without the debug marker. */
internal fun installedVersion(appVersion: String): String =
    appVersion.substringBefore(' ').removeSuffix("-debug")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChangelogScreen(
    state: ChangelogViewState,
    installedVersion: String,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = modifier,
        topBar = {
            MangaTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painterResource(R.drawable.arrow_back),
                            stringResource(R.string.action_back),
                        )
                    }
                },
                title = { Text(stringResource(R.string.changelog_title)) },
            )
        },
        bottomBar = {
            val update = (state as? ChangelogViewState.Ready)?.update
            if (update != null) {
                Button(
                    onClick = { uriHandler.openUri(update.downloadUrl) },
                    modifier =
                        Modifier.navigationBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(stringResource(R.string.changelog_download, update.version))
                }
            }
        },
    ) { contentPadding ->
        when (state) {
            ChangelogViewState.Loading ->
                Box(Modifier.fillMaxSize().padding(contentPadding), Alignment.Center) {
                    CircularProgressIndicator()
                }
            is ChangelogViewState.Failed ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(contentPadding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.message,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    TextButton(onClick = onRetryClick) {
                        Text(stringResource(R.string.changelog_retry))
                    }
                }
            is ChangelogViewState.Ready -> ReleaseList(state, installedVersion, contentPadding)
        }
    }
}

@Composable
private fun ReleaseList(
    state: ChangelogViewState.Ready,
    installedVersion: String,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.releases.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.changelog_empty),
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        items(items = state.releases, key = { it.version }) { release ->
            ReleaseCard(release, isInstalled = release.version == installedVersion)
        }
    }
}

@Composable
private fun ReleaseCard(
    release: ReleaseViewData,
    isInstalled: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(release.version, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = release.date,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (isInstalled) InstalledChip()
            }
            release.groups.forEach { group -> ChangeGroup(group) }
        }
    }
}

@Composable
private fun InstalledChip(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = stringResource(R.string.changelog_installed),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun ChangeGroup(group: ChangeGroupViewData, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(group.kind.titleRes),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
        )
        group.summaries.forEach { summary ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("•", style = MaterialTheme.typography.bodyMedium)
                Text(summary, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private val ChangeKind.titleRes: Int
    @StringRes
    get() =
        when (this) {
            ChangeKind.Feature -> R.string.changelog_kind_feature
            ChangeKind.Fix -> R.string.changelog_kind_fix
            ChangeKind.Performance -> R.string.changelog_kind_performance
        }

@PreviewLightDark
@Composable
private fun ChangelogScreenPreview() = MangaReaderTheme {
    ChangelogScreen(
        state =
            ChangelogViewState.Ready(
                releases =
                    persistentListOf(
                        ReleaseViewData(
                            version = "1.34.0",
                            date = "December 4 2026",
                            groups =
                                persistentListOf(
                                    ChangeGroupViewData(
                                        ChangeKind.Feature,
                                        persistentListOf("Check for updates from the library"),
                                    ),
                                    ChangeGroupViewData(
                                        ChangeKind.Fix,
                                        persistentListOf("Cover images no longer flicker"),
                                    ),
                                ),
                        ),
                        ReleaseViewData(
                            version = "1.33.1",
                            date = "November 20 2026",
                            groups =
                                persistentListOf(
                                    ChangeGroupViewData(
                                        ChangeKind.Performance,
                                        persistentListOf("Faster chapter list"),
                                    )
                                ),
                        ),
                    ),
                update = UpdateViewData("1.34.0", "https://example.com/app.apk"),
            ),
        installedVersion = "1.33.1",
        onBackClick = {},
        onRetryClick = {},
    )
}
