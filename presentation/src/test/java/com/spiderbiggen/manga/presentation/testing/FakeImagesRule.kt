package com.spiderbiggen.manga.presentation.testing

import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import coil3.ColorImage
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.annotation.ExperimentalCoilApi
import coil3.test.FakeImageLoaderEngine
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Answers every image request with a plain colour, so tests never touch the network. */
@OptIn(DelicateCoilApi::class, ExperimentalCoilApi::class)
class FakeImagesRule : TestWatcher() {
    override fun starting(description: Description) {
        val engine = FakeImageLoaderEngine.Builder().default(ColorImage(Color.GRAY)).build()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(ApplicationProvider.getApplicationContext())
                .components { add(engine) }
                .build()
        )
    }

    override fun finished(description: Description) {
        SingletonImageLoader.reset()
    }
}
