package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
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
import com.spiderbiggen.manga.presentation.extensions.asString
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
    val newPassword: TextFieldState,
)

@Immutable
internal data class AuthActions(
    val onSignIn: (String, String) -> Unit = { _, _ -> },
    val onCreateAccount: (String, String, String) -> Unit = { _, _, _ -> },
    val onReplacePassword: (String, String, String) -> Unit = { _, _, _ -> },
    val onFormChange: (AuthForm) -> Unit = {},
    val onEdit: () -> Unit = {},
)

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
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
        form = form,
        covers = covers,
        onBackClick = onBackClick,
        actions =
            AuthActions(
                onSignIn = { username, password -> viewModel.signIn(username, password) },
                onCreateAccount = { username, email, password ->
                    viewModel.createAccount(username, email, password)
                },
                onReplacePassword = { username, password, newPassword ->
                    viewModel.replacePassword(username, password, newPassword)
                },
                onFormChange = viewModel::show,
                onEdit = viewModel::clearError,
            ),
    )
}

@Composable
private fun AuthScreenContent(
    state: AuthState,
    form: AuthForm,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit = {},
    actions: AuthActions = AuthActions(),
) {
    val isLoading = state is AuthState.Loading
    val isSigningIn = form == AuthForm.SignIn
    InterruptBackHandler(enabled = isLoading)
    // The other forms are a step on from signing in, so going back from them returns there.
    BackHandler(enabled = !isSigningIn && !isLoading) { actions.onFormChange(AuthForm.SignIn) }

    val input =
        AuthInput(
            username = rememberTextFieldState(),
            email = rememberTextFieldState(),
            password = rememberTextFieldState(),
            newPassword = rememberTextFieldState(),
        )
    OnFormEdit(
        input.username,
        input.email,
        input.password,
        input.newPassword,
        onEdit = actions.onEdit,
    )
    MoveIdentifierOnSwitch(input, form == AuthForm.Register)
    // A new password that was given up on doesn't linger.
    LaunchedEffect(isSigningIn) { if (isSigningIn) input.newPassword.clearText() }

    AuthScaffold(
        frame =
            AuthFrame(
                form = form,
                isBackEnabled = !isLoading,
                account = input.username.asString(),
            ),
        covers = covers,
        onBackClick = {
            if (isSigningIn) onBackClick() else actions.onFormChange(AuthForm.SignIn)
        },
        slots =
            AuthSlots(
                // Each form has its own fields, so that password managers tell them apart.
                fields = { shown -> AuthFields(shown, input, state, actions) },
                footer = { ModeSwitch(form, actions.onFormChange, enabled = !isLoading) },
            ),
    )
}

@Composable
private fun AuthFields(
    form: AuthForm,
    input: AuthInput,
    state: AuthState,
    actions: AuthActions,
    modifier: Modifier = Modifier,
) {
    when (form) {
        AuthForm.Register -> RegistrationFields(input, state, actions.onCreateAccount, modifier)
        AuthForm.ReplacePassword ->
            ReplacePasswordFields(input, state, actions.onReplacePassword, modifier)
        else -> SignInFields(input, state, actions.onSignIn, modifier)
    }
}

/** The way from the shown form to the one it offers. */
@Composable
private fun ModeSwitch(
    form: AuthForm,
    onFormChange: (AuthForm) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    AnimatedContent(
        targetState = form,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { fadeThrough() },
        contentAlignment = Alignment.Center,
        label = "authSwitch",
    ) { shown ->
        val (prompt, action) =
            when (shown) {
                AuthForm.Register ->
                    R.string.registration_login_prompt to R.string.registration_login_action
                AuthForm.ReplacePassword ->
                    R.string.replace_password_prompt to R.string.replace_password_back
                else -> R.string.login_register_prompt to R.string.login_register_action
            }
        AuthSwitchPrompt(
            prompt = stringResource(prompt),
            action = stringResource(action),
            onClick = {
                onFormChange(if (shown == AuthForm.SignIn) AuthForm.Register else AuthForm.SignIn)
            },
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
                form = case.form,
                covers = persistentListOf(),
            )
        }
    }

private data class AuthPreviewCase(val state: AuthState, val form: AuthForm)

private class AuthPreviewProvider : PreviewParameterProvider<AuthPreviewCase> {
    override val values =
        sequenceOf(
            AuthPreviewCase(AuthState.Idle, AuthForm.SignIn),
            AuthPreviewCase(AuthState.Loading, AuthForm.SignIn),
            AuthPreviewCase(
                AuthState.Error("Incorrect username, email or password."),
                AuthForm.SignIn,
            ),
            AuthPreviewCase(AuthState.Waiting(272), AuthForm.SignIn),
            AuthPreviewCase(AuthState.Idle, AuthForm.Register),
            AuthPreviewCase(
                AuthState.Rejected(password = "This password has appeared in a data breach."),
                AuthForm.Register,
            ),
            AuthPreviewCase(AuthState.Idle, AuthForm.ReplacePassword),
        )
}
