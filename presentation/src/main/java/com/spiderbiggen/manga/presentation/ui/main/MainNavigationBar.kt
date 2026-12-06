package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.spiderbiggen.manga.presentation.R

@Composable
fun MainNavigationBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = selected == MainTab.Home,
            onClick = { onSelect(MainTab.Home) },
            icon = { Icon(painterResource(R.drawable.home), contentDescription = null) },
            label = { Text(stringResource(R.string.home_nav_home)) },
        )
        NavigationBarItem(
            selected = selected == MainTab.Library,
            onClick = { onSelect(MainTab.Library) },
            icon = { Icon(painterResource(R.drawable.library), contentDescription = null) },
            label = { Text(stringResource(R.string.home_nav_library)) },
        )
    }
}
