package com.spiderbiggen.manga.design.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.theme.raisedContainer

/** A full width card that groups related content. */
@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    colors: CardColors = ContentCardDefaults.colors(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = colors) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

object ContentCardDefaults {
    /** For a card on a page. */
    @Composable
    fun colors(): CardColors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)

    /** For a card on a panel. */
    @Composable
    fun raisedColors(): CardColors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.raisedContainer)

    /** For a card that asks for attention. */
    @Composable
    fun noticeColors(): CardColors =
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
}
