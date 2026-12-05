package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.input.PasswordTextField
import com.spiderbiggen.manga.presentation.extensions.asString
import kotlinx.collections.immutable.toImmutableSet

/** Only asks for the new password, the account and old password are those just used to sign in. */
@Composable
internal fun ReplacePasswordFields(
    input: AuthInput,
    state: AuthState,
    onReplacePassword: (String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state is AuthState.Loading
    // Mistakes are only pointed out after a first attempt.
    var isSubmitted by rememberSaveable { mutableStateOf(false) }
    val unmet = CredentialRules.unmetPasswordRules(input.newPassword.asString())
    val rejection = (state as? AuthState.Rejected)?.password

    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val submit = {
        isSubmitted = true
        when {
            state is AuthState.Waiting -> Unit
            CredentialRules.unmetPasswordRules(input.newPassword.asString()).isNotEmpty() -> {
                val _ = focus.requestFocus()
            }
            else -> {
                focusManager.clearFocus()
                onReplacePassword(
                    input.username.asString(),
                    input.password.asString(),
                    input.newPassword.asString(),
                )
            }
        }
    }

    KeepInViewWhileTyping(modifier) {
        PasswordTextField(
            state = input.newPassword,
            label = stringResource(R.string.change_password_new),
            autofillType = ContentType.NewPassword,
            enabled = !isLoading,
            isError = rejection != null || isSubmitted && unmet.isNotEmpty(),
            supportingText = rejection,
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            onKeyboardAction = { submit() },
        )
        PasswordRequirements(
            unmet = unmet.toImmutableSet(),
            isError = isSubmitted,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        AuthSubmit(state, stringResource(R.string.replace_password_action), onClick = submit)
    }
}
