package com.spiderbiggen.manga.design.components.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.theme.InkyTheme
import kotlinx.collections.immutable.persistentListOf

@PreviewLightDark
@Composable
private fun ShelfPreview() {
    val cover: @Composable BoxScope.() -> Unit = {
        Column(Modifier.fillMaxSize().background(Color(0xFF3D2C5E))) {}
    }
    InkyTheme {
        Surface {
            Column(
                Modifier.padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HeroCard(
                    cover = cover,
                    label = "Pick for you",
                    title = "Ninth Lantern",
                    genres = "Fantasy · Action",
                    reason = "★ 8.6 · Because you like Tower of Ash",
                    onClick = {},
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                ShelfHeader("Continue reading")
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CoverCard(
                        cover,
                        "Tower of Ash",
                        "Chapter 41",
                        {},
                        width = 112.dp,
                        progress = 0.6f,
                    )
                    CoverCard(
                        cover,
                        "A very long title that needs more than two lines to fit",
                        "Wuxia · Weekly",
                        {},
                        width = 112.dp,
                        badge = "New",
                    )
                    CoverCard(cover, "Lantern", null, {}, width = 112.dp, rank = 1)
                }
                GenreChips(persistentListOf("Fantasy", "Action"), "Fantasy", {})
                WideCard(
                    cover = cover,
                    highlight = "Back after 5 months",
                    title = "Night Ledger",
                    details = persistentListOf("Fantasy · ★ 8.1", "Chapter 63 out 3 Dec"),
                    onClick = {},
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeSkeletonPreview() {
    InkyTheme { Surface { HomeSkeleton(Modifier.padding(vertical = 16.dp)) } }
}
