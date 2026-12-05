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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R

/** The version of the app and the way to its changelog, with a hint when an update is waiting. */
@Composable
internal fun AboutRows(
    version: String,
    availableVersion: String?,
    onChangelog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(R.string.profile_about),
            modifier = Modifier.padding(start = 16.dp, bottom = 4.dp).fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        AboutRow(
            icon = R.drawable.settings,
            title = stringResource(R.string.profile_version, version),
            subtitle =
                availableVersion?.let { stringResource(R.string.profile_update_available, it) },
            isHighlighted = availableVersion != null,
            shape = RoundedCornerShape(outerCorner, outerCorner, innerCorner, innerCorner),
            onClick = onChangelog,
        )
        AboutRow(
            icon = R.drawable.history,
            title = stringResource(R.string.changelog_title),
            subtitle = null,
            isHighlighted = false,
            shape = RoundedCornerShape(innerCorner, innerCorner, outerCorner, outerCorner),
            onClick = onChangelog,
        )
    }
}

@Composable
private fun AboutRow(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String?,
    isHighlighted: Boolean,
    shape: Shape,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = profileCardColor(),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (isHighlighted) NewBadge()
            Icon(
                painterResource(R.drawable.chevron_forward),
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NewBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Text(
            text = stringResource(R.string.profile_update_badge),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
