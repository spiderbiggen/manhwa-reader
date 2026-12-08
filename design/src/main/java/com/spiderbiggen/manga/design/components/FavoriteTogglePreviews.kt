package com.spiderbiggen.manga.design.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.PreviewDynamicColors
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.spiderbiggen.manga.design.theme.InkyTheme

@PreviewDynamicColors
@PreviewLightDark
@Composable
private fun FavoriteTogglePreview() {
    InkyTheme {
        Surface {
            val isFavoriteState = remember { mutableStateOf(true) }
            Column {
                IconButton(onClick = { isFavoriteState.value = !isFavoriteState.value }) {
                    FavoriteToggle(isFavorite = isFavoriteState.value)
                }
                IconButton(onClick = { isFavoriteState.value = !isFavoriteState.value }) {
                    FavoriteToggle(isFavorite = !isFavoriteState.value)
                }
            }
        }
    }
}
