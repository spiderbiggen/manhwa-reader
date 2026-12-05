package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** What stands between the fields and the button when an attempt didn't go through. */
@Composable
internal fun AuthMessage(state: AuthState, modifier: Modifier = Modifier) {
    when (state) {
        is AuthState.Error -> AuthErrorBanner(state.message, modifier)
        is AuthState.Waiting -> AuthErrorBanner(THROTTLED_MESSAGE, modifier)
        else -> Unit
    }
}

/** The end of a form: why the last attempt didn't go through, and the button to try. */
@Composable
internal fun AuthSubmit(
    state: AuthState,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AuthMessage(state)
        AuthSubmitButton(
            label = label,
            isLoading = state is AuthState.Loading,
            waitSeconds = state.waitSeconds,
            onClick = onClick,
        )
    }
}

/** The seconds left to wait, if attempts are being refused. */
internal val AuthState.waitSeconds: Long?
    get() = (this as? AuthState.Waiting)?.seconds
