package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.input.PasswordTextField
import com.spiderbiggen.manga.presentation.extensions.asString
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthErrorBanner
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthSubmitButton
import com.spiderbiggen.manga.presentation.ui.profile.auth.KeepInViewWhileTyping
import com.spiderbiggen.manga.presentation.ui.profile.auth.PasswordRequirements
import kotlinx.collections.immutable.toImmutableSet

@Composable
internal fun ChangePasswordFields(
    current: TextFieldState,
    replacement: TextFieldState,
    state: ChangePasswordState,
    onSubmit: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state is ChangePasswordState.Loading
    // Mistakes are only pointed out after a first attempt.
    var isSubmitted by rememberSaveable { mutableStateOf(false) }
    val isCurrentMissing = isSubmitted && current.text.isEmpty()
    val unmet = CredentialRules.unmetPasswordRules(replacement.asString())

    val currentFocus = remember { FocusRequester() }
    val replacementFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val submit = {
        isSubmitted = true
        when {
            state is ChangePasswordState.Waiting -> Unit
            current.text.isEmpty() -> {
                val _ = currentFocus.requestFocus()
            }
            CredentialRules.unmetPasswordRules(replacement.asString()).isNotEmpty() -> {
                val _ = replacementFocus.requestFocus()
            }
            else -> {
                focusManager.clearFocus()
                onSubmit(current.asString(), replacement.asString())
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PasswordTextField(
            state = current,
            label = stringResource(R.string.change_password_current),
            imeAction = ImeAction.Next,
            enabled = !isLoading,
            isError = isCurrentMissing || state is ChangePasswordState.WrongPassword,
            supportingText = currentPasswordError(state, isCurrentMissing),
            modifier = Modifier.fillMaxWidth().focusRequester(currentFocus),
        )
        KeepInViewWhileTyping {
            PasswordTextField(
                state = replacement,
                label = stringResource(R.string.change_password_new),
                autofillType = ContentType.NewPassword,
                enabled = !isLoading,
                isError =
                    state is ChangePasswordState.Rejected || isSubmitted && unmet.isNotEmpty(),
                supportingText = (state as? ChangePasswordState.Rejected)?.message,
                modifier = Modifier.fillMaxWidth().focusRequester(replacementFocus),
                onKeyboardAction = { submit() },
            )
            PasswordRequirements(
                unmet = unmet.toImmutableSet(),
                isError = isSubmitted,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            ChangePasswordSubmit(state, onClick = submit)
        }
    }
}

@Composable
private fun currentPasswordError(state: ChangePasswordState, isMissing: Boolean): String? =
    when {
        state is ChangePasswordState.WrongPassword ->
            stringResource(R.string.change_password_wrong_current)
        isMissing -> stringResource(R.string.change_password_current_required)
        else -> null
    }

@Composable
private fun ChangePasswordSubmit(
    state: ChangePasswordState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message =
        when (state) {
            is ChangePasswordState.Failed -> state.message
            is ChangePasswordState.Waiting -> state.message
            else -> null
        }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (message != null) AuthErrorBanner(message)
        AuthSubmitButton(
            label = stringResource(R.string.change_password_action),
            isLoading = state is ChangePasswordState.Loading,
            waitSeconds = (state as? ChangePasswordState.Waiting)?.seconds,
            onClick = onClick,
        )
    }
}
