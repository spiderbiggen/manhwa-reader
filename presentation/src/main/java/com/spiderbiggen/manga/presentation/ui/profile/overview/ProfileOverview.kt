package com.spiderbiggen.manga.presentation.ui.profile.overview

import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.presentation.theme.MangaReaderTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.profile.auth.PreviewAuthScreens
import com.spiderbiggen.manga.presentation.ui.update.UpdateNoticeViewData
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Where the profile can lead. */
@Immutable
data class ProfileNavigationActions(
    val onBack: () -> Unit,
    val onChangePassword: () -> Unit,
    val onChangelog: () -> Unit,
    val onSignedOut: () -> Unit,
)

@Immutable
internal data class ProfileActions(
    val onBack: () -> Unit = {},
    val onChangeAvatar: (Uri) -> Unit = {},
    val onSync: () -> Unit = {},
    val onChangePassword: () -> Unit = {},
    val onChangelog: () -> Unit = {},
    val onSignOut: () -> Unit = {},
)

@Suppress("ModifierMissing")
@Composable
fun ProfileOverview(
    viewModel: ProfileOverviewViewModel,
    covers: ImmutableList<String>,
    snackbarHostState: SnackbarHostState,
    navigation: ProfileNavigationActions,
    updateNotice: UpdateNoticeViewData? = null,
) {
    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.snackbarFlow.collect {
            snackbarHostState.showSnackbar(it)
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    val onSignedOutState = rememberUpdatedState(navigation.onSignedOut)
    SideEffect(state) {
        if (state is ProfileOverviewViewState.Unauthenticated) {
            onSignedOutState.value()
        }
    }

    ProfileOverviewContent(
        state = state,
        covers = covers,
        snackbarHostState = snackbarHostState,
        availableVersion = (updateNotice as? UpdateNoticeViewData.Available)?.version,
        actions =
            ProfileActions(
                onBack = navigation.onBack,
                onChangeAvatar = viewModel::handleChangeAvatar,
                onSync = viewModel::handleSync,
                onChangePassword = navigation.onChangePassword,
                onChangelog = navigation.onChangelog,
                onSignOut = viewModel::handleLogout,
            ),
    )
}

@Composable
private fun ProfileOverviewContent(
    state: ProfileOverviewViewState,
    covers: ImmutableList<String>,
    snackbarHostState: SnackbarHostState,
    availableVersion: String? = null,
    actions: ProfileActions = ProfileActions(),
) {
    // There is nothing to show until the account is known, and signing out leaves the screen.
    val account = state as? ProfileOverviewViewState.Authenticated
    ProfileScaffold(
        covers = covers,
        snackbarHostState = snackbarHostState,
        onBackClick = actions.onBack,
        avatar = {
            if (account != null) ProfileAvatar(account, actions.onChangeAvatar)
        },
    ) {
        if (account != null) {
            ProfileIdentity(account.name, account.email)
            SyncCard(
                state = SyncState(account.isSynchronizing, account.lastSynchronizationTime),
                onSyncClick = actions.onSync,
            )
            AccountRows(actions.onChangePassword, actions.onSignOut)
            AboutRows(
                version = LocalAppVersion.current,
                availableVersion = availableVersion,
                onChangelog = actions.onChangelog,
            )
        }
    }
}

@PreviewAuthScreens
@PreviewLightDark
@PreviewDynamicColors
@PreviewFontScale
@Composable
private fun ProfileOverviewPreview(
    @PreviewParameter(ProfileOverviewStatePreviewProvider::class) state: ProfileOverviewViewState
) = MangaReaderTheme {
    CompositionLocalProvider(LocalAppVersion provides "1.23.0 (66)") {
        ProfileOverviewContent(
            state = state,
            covers = persistentListOf(),
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

private class ProfileOverviewStatePreviewProvider :
    PreviewParameterProvider<ProfileOverviewViewState> {
    private val authenticated =
        ProfileOverviewViewState.Authenticated(
            id = "",
            name = "inky_reader",
            email = "reader@example.com",
            isUpdatingAvatar = false,
            avatarUrl = "example.com",
            updatedAt = Instant.fromEpochSeconds(0),
            isSynchronizing = false,
            lastSynchronizationTime = "today at 14:32",
        )
    override val values =
        sequenceOf(
            authenticated,
            authenticated.copy(isUpdatingAvatar = true, isSynchronizing = true),
            authenticated.copy(email = null, lastSynchronizationTime = null),
            ProfileOverviewViewState.Unknown,
        )
}
