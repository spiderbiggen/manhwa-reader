package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.profile.auth.PreviewAuthScreens
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf

@PreviewAuthScreens
@PreviewLightDark
@PreviewDynamicColors
@PreviewFontScale
@Composable
private fun ProfileOverviewPreview(
    @PreviewParameter(ProfileOverviewStatePreviewProvider::class) state: ProfileOverviewViewState
) = InkyTheme {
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
