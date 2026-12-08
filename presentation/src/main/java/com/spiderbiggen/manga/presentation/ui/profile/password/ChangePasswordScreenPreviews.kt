package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.profile.auth.PreviewAuthScreens
import kotlinx.collections.immutable.persistentListOf

@PreviewAuthScreens
@PreviewLightDark
@PreviewFontScale
@Composable
private fun ChangePasswordPreview(
    @PreviewParameter(ChangePasswordPreviewProvider::class) state: ChangePasswordState
) = InkyTheme {
    CompositionLocalProvider(LocalAppVersion provides "1.23.0 (66)") {
        ChangePasswordContent(state = state, covers = persistentListOf())
    }
}

private class ChangePasswordPreviewProvider : PreviewParameterProvider<ChangePasswordState> {
    override val values =
        sequenceOf(
            ChangePasswordState.Idle,
            ChangePasswordState.WrongPassword,
            ChangePasswordState.Rejected("This password has appeared in a data breach."),
            ChangePasswordState.Waiting(30, "Too many failed attempts."),
        )
}
