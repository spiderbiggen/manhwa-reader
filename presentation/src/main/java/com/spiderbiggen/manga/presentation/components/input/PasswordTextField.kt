package com.spiderbiggen.manga.presentation.components.input

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.spiderbiggen.manga.presentation.R

@Composable
fun PasswordTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    autofillType: ContentType = ContentType.Password,
    imeAction: ImeAction = ImeAction.Go,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    label: String = stringResource(R.string.auth_password),
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    var isVisible by rememberSaveable { mutableStateOf(false) }
    OutlinedSecureTextField(
        state = state,
        label = { Text(label) },
        enabled = enabled,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        modifier = modifier.semantics { contentType = autofillType },
        textObfuscationMode =
            if (isVisible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
        trailingIcon = {
            PasswordVisibilityToggle(
                isVisible = isVisible,
                onClick = { isVisible = !isVisible },
                enabled = enabled,
            )
        },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
            ),
        onKeyboardAction = onKeyboardAction,
    )
}

@Composable
private fun PasswordVisibilityToggle(
    isVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val icon = if (isVisible) R.drawable.visibility_off else R.drawable.visibility
    val description =
        if (isVisible) R.string.action_hide_password else R.string.action_show_password
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(painterResource(icon), stringResource(description))
    }
}
