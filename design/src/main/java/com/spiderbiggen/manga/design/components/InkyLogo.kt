package com.spiderbiggen.manga.design.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.spiderbiggen.manga.design.R

/** The ink drop logo. Its folded corner is dark or light, following the system night mode. */
@Composable
fun InkyLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_inky),
        contentDescription = stringResource(R.string.logo_description),
        modifier = modifier,
    )
}
