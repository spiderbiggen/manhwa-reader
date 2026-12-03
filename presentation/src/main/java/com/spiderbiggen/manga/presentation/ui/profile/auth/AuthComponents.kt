package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.extensions.asString
import kotlinx.coroutines.flow.drop

/** Why the last attempt failed. Announced to screen readers when it appears. */
@Composable
internal fun AuthErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** The way over to the other of the sign in and registration screens. */
@Composable
internal fun AuthSwitchPrompt(
    prompt: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = prompt, style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onClick, enabled = enabled) { Text(action) }
    }
}

/** Calls [onEdit] whenever the text of one of the [fields] changes. */
@Composable
internal fun OnFormEdit(vararg fields: TextFieldState, onEdit: () -> Unit) {
    val currentOnEdit by rememberUpdatedState(onEdit)
    LaunchedEffect(*fields) {
        snapshotFlow { fields.map { it.asString() } }
            // The first value is the text the form starts out with, not an edit.
            .drop(1)
            .collect { currentOnEdit() }
    }
}

/**
 * Keeps all of [content] above the keyboard while one of its fields has focus, rather than only the
 * field itself, so that what goes with the field can be read and the button reached.
 */
@Composable
internal fun KeepInViewWhileTyping(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    val keyboardHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(hasFocus, keyboardHeight) {
        if (hasFocus && keyboardHeight > 0) requester.bringIntoView()
    }
    Column(
        modifier =
            modifier.bringIntoViewRequester(requester).onFocusChanged { hasFocus = it.hasFocus },
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}
