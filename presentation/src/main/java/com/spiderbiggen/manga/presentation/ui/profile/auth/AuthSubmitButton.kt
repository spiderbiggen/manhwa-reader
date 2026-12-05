package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.input.ButtonWithLoadingState

private const val SECONDS_PER_MINUTE = 60

/** The button that sends a form. While attempts are refused it shows how long that lasts. */
@Composable
internal fun AuthSubmitButton(
    label: String,
    isLoading: Boolean,
    waitSeconds: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (waitSeconds != null) {
        Button(
            onClick = onClick,
            enabled = false,
            shape = MaterialTheme.shapes.large,
            modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.auth_try_again_in, formatWait(waitSeconds)))
        }
    } else {
        ButtonWithLoadingState(
            isLoading = isLoading,
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
        ) {
            Text(label)
        }
    }
}

/** Minutes and seconds, as on a timer. */
internal fun formatWait(seconds: Long): String =
    "${seconds / SECONDS_PER_MINUTE}:" + (seconds % SECONDS_PER_MINUTE).toString().padStart(2, '0')
