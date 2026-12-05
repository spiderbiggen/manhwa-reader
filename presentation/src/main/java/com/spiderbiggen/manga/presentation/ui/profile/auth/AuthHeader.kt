package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.InkyLogo

@Composable
internal fun SideBySideHeader(
    form: AuthForm,
    account: String,
    logoSize: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.widthIn(max = authFormMaxWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        InkyLogo(Modifier.size(logoSize))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Title(title(form), style = MaterialTheme.typography.headlineSmallEmphasized)
            Subtitle(subtitle(form, account))
        }
    }
}

@Composable
internal fun StackedHeader(
    form: AuthForm,
    account: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.widthIn(max = authFormMaxWidth),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        InkyLogo(Modifier.size(64.dp))
        Title(
            title(form),
            style = MaterialTheme.typography.headlineMediumEmphasized,
            textAlign = TextAlign.Center,
        )
        Subtitle(subtitle(form, account), textAlign = TextAlign.Center)
    }
}

@Composable
private fun title(form: AuthForm): String =
    stringResource(
        when (form) {
            AuthForm.SignIn -> R.string.login_title
            AuthForm.Register -> R.string.registration_title
            AuthForm.ReplacePassword -> R.string.replace_password_title
            AuthForm.ChangePassword -> R.string.change_password_title
        }
    )

@Composable
private fun subtitle(form: AuthForm, account: String): String =
    when (form) {
        AuthForm.SignIn -> stringResource(R.string.login_subtitle)
        AuthForm.Register -> stringResource(R.string.registration_subtitle)
        AuthForm.ReplacePassword -> stringResource(R.string.replace_password_subtitle, account)
        AuthForm.ChangePassword -> stringResource(R.string.change_password_subtitle)
    }

@Composable
private fun Title(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        textAlign = textAlign,
        style = style,
    )
}

@Composable
private fun Subtitle(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
        style = MaterialTheme.typography.bodyMedium,
    )
}
