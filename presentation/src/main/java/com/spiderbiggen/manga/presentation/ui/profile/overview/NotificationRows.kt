package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.spiderbiggen.manga.design.components.list.MenuListItem
import com.spiderbiggen.manga.presentation.R

/** Turns the notifications of new chapters on and off. */
@Composable
internal fun NotificationRows(
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuListItem(
        title = stringResource(R.string.profile_notifications),
        icon = R.drawable.notifications,
        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
        onClick = { onChange(!enabled) },
        // The whole row is the switch, so it is what tells whether notifications are on.
        modifier =
            modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(enabled)
            },
        supportingText = stringResource(R.string.profile_notifications_description),
        trailingContent = { Switch(checked = enabled, onCheckedChange = null) },
    )
}
