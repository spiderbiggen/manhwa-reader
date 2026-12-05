package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R

internal val outerCorner = 20.dp
internal val innerCorner = 4.dp

/** The colour of what lies on the profile sheet, lighter than the sheet in both themes. */
@Composable
internal fun profileCardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.surface.luminance() < 0.5f) scheme.surfaceContainerHigh
    else scheme.surfaceContainerLowest
}

@Composable
internal fun AccountRows(
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AccountRow(
            content =
                AccountRowContent(
                    icon = R.drawable.key,
                    title = stringResource(R.string.change_password_title),
                    trailingIcon = R.drawable.chevron_forward,
                ),
            shape = RoundedCornerShape(outerCorner, outerCorner, innerCorner, innerCorner),
            onClick = onChangePassword,
        )
        AccountRow(
            content =
                AccountRowContent(
                    icon = R.drawable.logout,
                    title = stringResource(R.string.profile_sign_out),
                ),
            shape = RoundedCornerShape(innerCorner, innerCorner, outerCorner, outerCorner),
            onClick = onSignOut,
        )
    }
}

@Immutable
private data class AccountRowContent(
    @DrawableRes val icon: Int,
    val title: String,
    @DrawableRes val trailingIcon: Int? = null,
)

@Composable
private fun AccountRow(
    content: AccountRowContent,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = profileCardColor(),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(content.icon), null, tint = MaterialTheme.colorScheme.primary)
            Text(content.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            content.trailingIcon?.let {
                Icon(painterResource(it), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
