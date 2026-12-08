package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import kotlinx.collections.immutable.persistentListOf

@PreviewAuthScreens
@PreviewLightDark
@PreviewDynamicColors
@PreviewFontScale
@Composable
private fun AuthScreenPreview(@PreviewParameter(AuthPreviewProvider::class) case: AuthPreviewData) =
    InkyTheme {
        CompositionLocalProvider(LocalAppVersion provides "1.23.0 (66)") {
            AuthScreenContent(
                state = case.state,
                form = case.form,
                covers = persistentListOf(),
            )
        }
    }

private data class AuthPreviewData(val state: AuthState, val form: AuthForm)

private class AuthPreviewProvider : PreviewParameterProvider<AuthPreviewData> {
    override val values =
        sequenceOf(
            AuthPreviewData(AuthState.Idle, AuthForm.SignIn),
            AuthPreviewData(AuthState.Loading, AuthForm.SignIn),
            AuthPreviewData(
                AuthState.Error("Incorrect username, email or password."),
                AuthForm.SignIn,
            ),
            AuthPreviewData(AuthState.Waiting(272), AuthForm.SignIn),
            AuthPreviewData(AuthState.Idle, AuthForm.Register),
            AuthPreviewData(
                AuthState.Rejected(password = "This password has appeared in a data breach."),
                AuthForm.Register,
            ),
            AuthPreviewData(AuthState.Idle, AuthForm.ReplacePassword),
        )
}
