package com.spiderbiggen.manga.design.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** The colour of what lies on a panel, lighter than the panel in both themes. */
val ColorScheme.raisedContainer: Color
    get() = if (surface.luminance() < 0.5f) surfaceContainerHigh else surfaceContainerLowest

/** The sheet or card that holds a form or an account in front of a backdrop. */
object PanelDefaults {
    val containerColor: Color
        @ReadOnlyComposable @Composable get() = MaterialTheme.colorScheme.surfaceContainerLow

    /** A sheet that rises from the bottom of the screen, so only its top corners are round. */
    val sheetShape: CornerBasedShape
        @ReadOnlyComposable
        @Composable
        get() =
            MaterialTheme.shapes.extraLarge.copy(
                bottomStart = CornerSize(0.dp),
                bottomEnd = CornerSize(0.dp),
            )
}
