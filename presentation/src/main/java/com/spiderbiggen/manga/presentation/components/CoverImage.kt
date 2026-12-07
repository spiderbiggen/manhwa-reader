package com.spiderbiggen.manga.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

/**
 * The cover of a series, cropped to fill the space it is given.
 *
 * A tinted placeholder fills the space until the image is loaded, which then fades in.
 */
@Composable
fun CoverImage(url: String, contentDescription: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val request =
        remember(context, url) { ImageRequest.Builder(context).data(url).crossfade(true).build() }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHighest),
        modifier = modifier.fillMaxSize(),
    )
}
