package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.spiderbiggen.manga.design.components.list.MenuListItem
import com.spiderbiggen.manga.presentation.R

@Composable
internal fun AccountRows(
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        MenuListItem(
            title = stringResource(R.string.change_password_title),
            icon = R.drawable.key,
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
            onClick = onChangePassword,
            trailingContent = { Icon(painterResource(R.drawable.chevron_forward), null) },
        )
        MenuListItem(
            title = stringResource(R.string.profile_sign_out),
            icon = R.drawable.logout,
            shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
            onClick = onSignOut,
        )
    }
}
