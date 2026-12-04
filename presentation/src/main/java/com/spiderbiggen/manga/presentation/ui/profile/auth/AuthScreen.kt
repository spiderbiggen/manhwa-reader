package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.framework.adapter.InterruptBackHandler
import com.spiderbiggen.manga.presentation.theme.MangaReaderTheme
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** What has been typed. Kept while switching between signing in and registering. */
@Immutable
internal data class AuthInput(
    val username: TextFieldState,
    val email: TextFieldState,
    val password: TextFieldState,
)

@Immutable
internal data class AuthActions(
    val onSignIn: (String, String) -> Unit = { _, _ -> },
    val onCreateAccount: (String, String, String) -> Unit = { _, _, _ -> },
    val onRegisteringChange: (Boolean) -> Unit = {},
    val onEdit: () -> Unit = {},
)

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRegistering by viewModel.isRegistering.collectAsStateWithLifecycle()
    val covers by viewModel.covers.collectAsStateWithLifecycle()

    val autofillManager = LocalAutofillManager.current
    val onSuccessState = rememberUpdatedState(onSuccess)
    SideEffect(state) {
        if (state is AuthState.Success) {
            // Lets a password manager offer to save the credentials that just worked.
            autofillManager?.commit()
            onSuccessState.value()
        }
    }

    AuthScreenContent(
        state = state,
        isRegistering = isRegistering,
        covers = covers,
        onBackClick = onBackClick,
        actions =
            AuthActions(
                onSignIn = { username, password -> viewModel.signIn(username, password) },
                onCreateAccount = { username, email, password ->
                    viewModel.createAccount(username, email, password)
                },
                onRegisteringChange = viewModel::setRegistering,
                onEdit = viewModel::clearError,
            ),
    )
}

@Composable
private fun AuthScreenContent(
    state: AuthState,
    isRegistering: Boolean,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit = {},
    actions: AuthActions = AuthActions(),
) {
    val isLoading = state is AuthState.Loading
    InterruptBackHandler(enabled = isLoading)
    // Registration is a step on from signing in, so going back from it returns there.
    BackHandler(enabled = isRegistering && !isLoading) { actions.onRegisteringChange(false) }

    val input =
        AuthInput(
            username = rememberTextFieldState(),
            email = rememberTextFieldState(),
            password = rememberTextFieldState(),
        )
    OnFormEdit(input.username, input.email, input.password, onEdit = actions.onEdit)
    MoveIdentifierOnSwitch(input, isRegistering)

    AuthScaffold(
        frame = AuthFrame(isRegistering = isRegistering, isBackEnabled = !isLoading),
        covers = covers,
        onBackClick = {
            if (isRegistering) actions.onRegisteringChange(false) else onBackClick()
        },
        slots =
            AuthSlots(
                // Each form has its own fields, so that password managers tell them apart.
                fields = { showsRegistration ->
                    if (showsRegistration) {
                        RegistrationFields(input, state, actions.onCreateAccount)
                    } else {
                        SignInFields(input, state, actions.onSignIn)
                    }
                },
                footer = {
                    ModeSwitch(
                        isRegistering = isRegistering,
                        onClick = { actions.onRegisteringChange(!isRegistering) },
                        enabled = !isLoading,
                    )
                },
            ),
    )
}

@Composable
private fun ModeSwitch(
    isRegistering: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    AnimatedContent(
        targetState = isRegistering,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { fadeThrough() },
        contentAlignment = Alignment.Center,
        label = "authSwitch",
    ) { target ->
        AuthSwitchPrompt(
            prompt =
                stringResource(
                    if (target) R.string.registration_login_prompt
                    else R.string.login_register_prompt
                ),
            action =
                stringResource(
                    if (target) R.string.registration_login_action
                    else R.string.login_register_action
                ),
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
        )
    }
}

@PreviewAuthScreens
@PreviewLightDark
@PreviewDynamicColors
@PreviewFontScale
@Composable
private fun AuthScreenPreview(@PreviewParameter(AuthPreviewProvider::class) case: AuthPreviewCase) =
    MangaReaderTheme {
        CompositionLocalProvider(LocalAppVersion provides "1.23.0 (66)") {
            AuthScreenContent(
                state = case.state,
                isRegistering = case.isRegistering,
                covers = persistentListOf(),
            )
        }
    }

private data class AuthPreviewCase(val state: AuthState, val isRegistering: Boolean)

private class AuthPreviewProvider : PreviewParameterProvider<AuthPreviewCase> {
    override val values =
        sequenceOf(
            AuthPreviewCase(AuthState.Idle, isRegistering = false),
            AuthPreviewCase(AuthState.Loading, isRegistering = false),
            AuthPreviewCase(
                AuthState.Error("Incorrect username, email or password."),
                isRegistering = false,
            ),
            AuthPreviewCase(AuthState.Idle, isRegistering = true),
        )
}
