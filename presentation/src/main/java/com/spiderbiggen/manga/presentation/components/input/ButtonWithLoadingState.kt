package com.spiderbiggen.manga.presentation.components.input

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A button that stays in place while its action runs, so that the layout around it doesn't jump.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ButtonWithLoadingState(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = AccentButtonDefaults.buttonColors()
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.large,
        enabled = !isLoading,
        // While loading the button is disabled, but it shouldn't fade out around the indicator.
        colors =
            if (isLoading) {
                colors.copy(
                    disabledContainerColor = colors.containerColor,
                    disabledContentColor = colors.contentColor,
                )
            } else {
                colors
            },
    ) {
        if (isLoading) {
            LoadingIndicator(modifier = Modifier.size(32.dp), color = colors.contentColor)
        } else {
            content()
        }
    }
}
