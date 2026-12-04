package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import com.spiderbiggen.manga.presentation.extensions.asString

/** What identifies the account: signing in only shows the username, which may hold either. */
@Immutable internal data class Identifier(val username: String, val email: String)

/**
 * Where the typed identifier belongs once the form switches. An email address moves to its own
 * field for registration, and returns when signing in would otherwise show nothing. Neither field
 * is ever overwritten.
 */
internal fun identifierAfterSwitch(identifier: Identifier, isRegistering: Boolean): Identifier {
    val (username, email) = identifier
    return when {
        isRegistering && email.isBlank() && CredentialRules.isValidEmail(username.trim()) ->
            Identifier(username = "", email = username.trim())

        !isRegistering && username.isBlank() && email.isNotBlank() ->
            Identifier(username = email, email = "")

        else -> identifier
    }
}

/** Moves the identifier when the form switches, never while it is being typed. */
@Composable
internal fun MoveIdentifierOnSwitch(input: AuthInput, isRegistering: Boolean) {
    // Saved, so that recreating the screen doesn't count as switching.
    var arrangedFor by rememberSaveable { mutableStateOf(isRegistering) }
    LaunchedEffect(isRegistering) {
        if (arrangedFor == isRegistering) return@LaunchedEffect
        arrangedFor = isRegistering
        val current = Identifier(input.username.asString(), input.email.asString())
        val moved = identifierAfterSwitch(current, isRegistering)
        if (moved != current) {
            input.username.setTextAndPlaceCursorAtEnd(moved.username)
            input.email.setTextAndPlaceCursorAtEnd(moved.email)
        }
    }
}
