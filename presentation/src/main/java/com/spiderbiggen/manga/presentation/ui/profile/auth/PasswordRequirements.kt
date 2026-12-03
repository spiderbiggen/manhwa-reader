package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.domain.model.AppError.Auth.ValidationError
import com.spiderbiggen.manga.domain.model.auth.CredentialRules
import com.spiderbiggen.manga.presentation.R
import kotlinx.collections.immutable.ImmutableSet

/** A checklist of what a new password needs, ticked off while it is typed. */
@Composable
internal fun PasswordRequirements(
    unmet: ImmutableSet<ValidationError>,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CredentialRules.passwordRules.forEach { rule ->
            Requirement(label = ruleLabel(rule), isMet = rule !in unmet, isError = isError)
        }
    }
}

@Composable
private fun Requirement(
    label: String,
    isMet: Boolean,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val color =
        when {
            isMet -> MaterialTheme.colorScheme.primary
            isError -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    val icon = if (isMet) R.drawable.check_circle else R.drawable.radio_unchecked
    val state = stringResource(if (isMet) R.string.auth_rule_met else R.string.auth_rule_unmet)
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { stateDescription = state },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = color,
        )
        Text(text = label, color = color, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ruleLabel(rule: ValidationError): String =
    when (rule) {
        is ValidationError.Length -> stringResource(R.string.auth_rule_length, rule.min)
        ValidationError.Uppercase -> stringResource(R.string.auth_rule_uppercase)
        ValidationError.Lowercase -> stringResource(R.string.auth_rule_lowercase)
        ValidationError.Numeric -> stringResource(R.string.auth_rule_numeric)
        ValidationError.Special -> stringResource(R.string.auth_rule_special)
    }
