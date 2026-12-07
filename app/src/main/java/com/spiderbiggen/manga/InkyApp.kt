package com.spiderbiggen.manga

import android.app.Application
import androidx.compose.runtime.Composer
import androidx.compose.runtime.tooling.ComposeStackTraceMode
import androidx.work.Configuration
import com.spiderbiggen.manga.data.di.InstalledVersion
import com.spiderbiggen.manga.data.di.dataModule
import com.spiderbiggen.manga.data.sync.SyncWorkerFactory
import com.spiderbiggen.manga.presentation.di.presentationModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module

class InkyApp : Application(), Configuration.Provider {
    // Asked for when WorkManager is first used, which is after Koin has started.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(get<SyncWorkerFactory>()).build()

    override fun onCreate() {
        super.onCreate()
        Composer.setDiagnosticStackTraceMode(ComposeStackTraceMode.Auto)

        startKoin {
            androidLogger()
            androidContext(this@InkyApp)
            modules(dataModule, presentationModule, appModule)
        }
    }
}

/** What only the application knows, since the build configuration lives in this module. */
internal val appModule = module {
    single(named<InstalledVersion>()) { BuildConfig.VERSION_NAME.removeSuffix("-debug") }
}
