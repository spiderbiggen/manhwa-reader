package com.spiderbiggen.manga.design.components.input

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

private const val TONAL_ALPHA = 0.14f

/**
 * Colours for filled buttons. They keep the deep accent with white content in both themes. Material
 * would use the primary colour, which is lightened in the dark theme to stay readable as text.
 */
object AccentButtonDefaults {
    @Composable
    fun buttonColors(): ButtonColors =
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )

    /** A wash of the accent, for an action that should stand out less than a filled button. */
    @Composable
    fun tonalButtonColors(): ButtonColors =
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = TONAL_ALPHA),
            contentColor = MaterialTheme.colorScheme.onSurface,
        )

    @Composable
    fun filledIconButtonColors(): IconButtonColors =
        IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
}
