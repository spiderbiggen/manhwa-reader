package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.components.list.MenuListItem
import com.spiderbiggen.manga.presentation.R

/** The way to the changelog with the version of the app, and of the update when one is waiting. */
@Composable
internal fun AboutRows(
    version: String,
    availableVersion: String?,
    onChangelog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        Text(
            text = stringResource(R.string.profile_about),
            modifier = Modifier.padding(start = 16.dp, bottom = 4.dp).fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
        MenuListItem(
            title = stringResource(R.string.changelog_title),
            icon = R.drawable.history,
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            onClick = onChangelog,
            supportingText =
                if (availableVersion == null) {
                    stringResource(R.string.profile_version, version)
                } else {
                    stringResource(R.string.profile_version_update, version, availableVersion)
                },
            isHighlighted = availableVersion != null,
            trailingContent = { ChangelogTrailing(hasUpdate = availableVersion != null) },
        )
    }
}

@Composable
private fun ChangelogTrailing(hasUpdate: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasUpdate) {
            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                Text(stringResource(R.string.profile_update_badge))
            }
        }
        Icon(painterResource(R.drawable.chevron_forward), null)
    }
}
