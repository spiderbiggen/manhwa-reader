package com.spiderbiggen.manga.presentation.ui.profile.password

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spiderbiggen.manga.presentation.framework.adapter.InterruptBackHandler
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthForm
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthFrame
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthScaffold
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthSlots
import com.spiderbiggen.manga.presentation.ui.profile.auth.OnFormEdit
import kotlinx.collections.immutable.ImmutableList

@Composable
fun ChangePasswordScreen(
    viewModel: ChangePasswordViewModel,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    onDone: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val autofillManager = LocalAutofillManager.current
    val onDoneState = rememberUpdatedState(onDone)
    SideEffect(state) {
        // Lets a password manager offer to update the password it has.
        if (state is ChangePasswordState.Success) autofillManager?.commit()
        // An expired session ends up here too: the profile then asks to sign in again.
        if (state is ChangePasswordState.Success || state is ChangePasswordState.SessionExpired) {
            onDoneState.value()
        }
    }

    ChangePasswordContent(
        state = state,
        covers = covers,
        onBackClick = onBackClick,
        onSubmit = viewModel::submit,
        onEdit = viewModel::clearError,
    )
}

@Composable
internal fun ChangePasswordContent(
    state: ChangePasswordState,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit = {},
    onSubmit: (String, String) -> Unit = { _, _ -> },
    onEdit: () -> Unit = {},
) {
    val isLoading = state is ChangePasswordState.Loading
    InterruptBackHandler(enabled = isLoading)

    val current = rememberTextFieldState()
    val replacement = rememberTextFieldState()
    OnFormEdit(current, replacement, onEdit = onEdit)

    AuthScaffold(
        frame = AuthFrame(form = AuthForm.ChangePassword, isBackEnabled = !isLoading),
        covers = covers,
        onBackClick = onBackClick,
        slots = AuthSlots(fields = { ChangePasswordFields(current, replacement, state, onSubmit) }),
    )
}
