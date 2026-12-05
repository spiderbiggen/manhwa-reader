package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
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
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.input.ButtonWithLoadingState
import com.spiderbiggen.manga.presentation.components.input.PasswordTextField
import com.spiderbiggen.manga.presentation.extensions.asString

@Composable
internal fun RegistrationFields(
    input: AuthInput,
    state: AuthState,
    onCreateAccount: (String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state is AuthState.Loading
    // Mistakes are only pointed out after a first attempt to register.
    var isSubmitted by rememberSaveable { mutableStateOf(false) }
    val validation = input.validateRegistration()

    val focus = remember { RegistrationFocus() }
    val focusManager = LocalFocusManager.current
    val submit = {
        isSubmitted = true
        // Validated again, the keyboard can submit before the last edit has been recomposed.
        val current = input.validateRegistration()
        if (current.isValid) {
            focusManager.clearFocus()
            onCreateAccount(
                input.username.asString(),
                input.email.asString().trim(),
                input.password.asString(),
            )
        } else {
            focus.requestFirstInvalid(current)
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NewUsernameTextField(
            state = input.username,
            enabled = !isLoading,
            isError = isSubmitted && !validation.isUsernameValid,
            modifier = Modifier.fillMaxWidth().focusRequester(focus.username),
        )
        EmailTextField(
            state = input.email,
            enabled = !isLoading,
            isError = isSubmitted && !validation.isEmailValid,
            modifier = Modifier.fillMaxWidth().focusRequester(focus.email),
        )
        KeepInViewWhileTyping {
            PasswordTextField(
                state = input.password,
                autofillType = ContentType.NewPassword,
                enabled = !isLoading,
                isError = isSubmitted && !validation.isPasswordValid,
                modifier = Modifier.fillMaxWidth().focusRequester(focus.password),
                onKeyboardAction = { submit() },
            )
            PasswordRequirements(
                unmet = validation.unmetPasswordRules,
                isError = isSubmitted,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            if (state is AuthState.Error) {
                AuthErrorBanner(state.message)
            }
            ButtonWithLoadingState(
                isLoading = isLoading,
                onClick = submit,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.registration_action))
            }
        }
    }
}

private fun AuthInput.validateRegistration(): RegistrationValidation =
    validateRegistration(username.asString(), email.asString(), password.asString())

private class RegistrationFocus {
    val username = FocusRequester()
    val email = FocusRequester()
    val password = FocusRequester()

    fun requestFirstInvalid(validation: RegistrationValidation) {
        val field =
            when {
                !validation.isUsernameValid -> username
                !validation.isEmailValid -> email
                else -> password
            }
        val _ = field.requestFocus()
    }
}
