package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.input.ButtonWithLoadingState
import com.spiderbiggen.manga.presentation.components.input.PasswordTextField
import com.spiderbiggen.manga.presentation.extensions.asString

@Composable
internal fun SignInFields(
    input: AuthInput,
    state: AuthState,
    onSignIn: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state is AuthState.Loading
    // Missing fields are only pointed out after a first attempt to sign in.
    var isSubmitted by rememberSaveable { mutableStateOf(false) }
    val isPasswordMissing = isSubmitted && input.password.text.isEmpty()

    val usernameFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val submit = {
        isSubmitted = true
        when {
            input.username.text.isBlank() -> {
                val _ = usernameFocus.requestFocus()
            }
            input.password.text.isEmpty() -> {
                val _ = passwordFocus.requestFocus()
            }
            else -> {
                focusManager.clearFocus()
                onSignIn(input.username.asString(), input.password.asString())
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        UsernameOrEmailTextField(
            state = input.username,
            enabled = !isLoading,
            isError = isSubmitted && input.username.text.isBlank(),
            modifier = Modifier.fillMaxWidth().focusRequester(usernameFocus),
        )
        KeepInViewWhileTyping {
            PasswordTextField(
                state = input.password,
                enabled = !isLoading,
                isError = isPasswordMissing,
                supportingText =
                    if (isPasswordMissing) stringResource(R.string.auth_password_required)
                    else null,
                modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus),
                onKeyboardAction = { submit() },
            )
            if (state is AuthState.Error) {
                AuthErrorBanner(state.message)
            }
            ButtonWithLoadingState(
                isLoading = isLoading,
                onClick = submit,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.login_action))
            }
        }
    }
}
