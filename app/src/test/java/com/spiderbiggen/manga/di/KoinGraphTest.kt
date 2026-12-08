package com.spiderbiggen.manga.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.work.WorkerParameters
import com.spiderbiggen.manga.appModule
import com.spiderbiggen.manga.data.di.dataModule
import com.spiderbiggen.manga.presentation.di.presentationModule
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.SeriesChapterListViewModel
import com.spiderbiggen.manga.presentation.ui.series.chapter.list.navigation.SeriesChapterListRoute
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.SeriesChapterReaderViewModel
import com.spiderbiggen.manga.presentation.ui.series.chapter.reader.navigation.SeriesChapterReaderRoute
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify

@OptIn(KoinExperimentalAPI::class)
class KoinGraphTest {
    @Test
    fun `given all modules when verified then every constructor dependency is provided`() {
        module { includes(appModule, dataModule, presentationModule) }
            .verify(
                // Provided by the framework at runtime rather than by a module definition.
                extraTypes =
                    listOf(Context::class, SavedStateHandle::class, WorkerParameters::class),
                injections =
                    injectedParameters(
                        // The navigation key is passed as a parameter when the screen is created.
                        definition<SeriesChapterListViewModel>(SeriesChapterListRoute::class),
                        definition<SeriesChapterReaderViewModel>(SeriesChapterReaderRoute::class),
                        // Created by HttpClientFactory, not by its constructor.
                        definition<HttpClient>(
                            HttpClientEngine::class,
                            HttpClientConfig::class,
                            Boolean::class,
                        ),
                    ),
            )
    }
}
