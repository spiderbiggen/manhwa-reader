package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import com.spiderbiggen.manga.presentation.R

@Composable
internal fun UsernameOrEmailTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
) {
    val error = stringResource(R.string.auth_username_or_email_required)
    OutlinedTextField(
        state = state,
        label = { Text(stringResource(R.string.auth_username_or_email)) },
        enabled = enabled,
        isError = isError,
        supportingText = if (isError) ({ Text(error) }) else null,
        modifier =
            modifier.semantics { contentType = ContentType.Username + ContentType.EmailAddress },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
    )
}

@Composable
internal fun NewUsernameTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    rejection: String? = null,
) {
    val hint =
        stringResource(
            R.string.auth_username_length,
            CredentialRules.usernameLength.min,
            requireNotNull(CredentialRules.usernameLength.max),
        )
    OutlinedTextField(
        state = state,
        label = { Text(stringResource(R.string.auth_username)) },
        enabled = enabled,
        isError = isError || rejection != null,
        supportingText = { Text(rejection ?: hint) },
        modifier = modifier.semantics { contentType = ContentType.NewUsername },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
    )
}

@Composable
internal fun EmailTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    rejection: String? = null,
) {
    val invalid = stringResource(R.string.auth_email_invalid)
    val error = rejection ?: invalid.takeIf { isError }
    OutlinedTextField(
        state = state,
        label = { Text(stringResource(R.string.auth_email_optional)) },
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        modifier = modifier.semantics { contentType = ContentType.EmailAddress },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
    )
}
