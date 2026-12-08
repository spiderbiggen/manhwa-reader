package com.spiderbiggen.manga.design.components

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.spiderbiggen.manga.design.theme.InkyTheme

@PreviewLightDark
@Composable
private fun InkyLogoPreview() {
    InkyTheme {
        Surface {
            InkyLogo()
        }
    }
}
