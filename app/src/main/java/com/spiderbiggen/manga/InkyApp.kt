package com.spiderbiggen.manga

import android.app.Application
import androidx.compose.runtime.Composer
import androidx.compose.runtime.tooling.ComposeStackTraceMode
import com.google.firebase.installations.FirebaseInstallations
import com.spiderbiggen.manga.data.di.InstalledVersion
import com.spiderbiggen.manga.data.di.dataModule
import com.spiderbiggen.manga.data.push.InstallationIdSource
import com.spiderbiggen.manga.data.push.NotificationPermission
import com.spiderbiggen.manga.presentation.di.presentationModule
import com.spiderbiggen.manga.push.AndroidNotificationPermission
import com.spiderbiggen.manga.push.FirebaseInstallationIdSource
import com.spiderbiggen.manga.push.logInstallationId
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module

class InkyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Composer.setDiagnosticStackTraceMode(ComposeStackTraceMode.Auto)

        startKoin {
            androidLogger()
            androidContext(this@InkyApp)
            workManagerFactory()
            modules(dataModule, presentationModule, appModule)
        }

        // FCM only reports the ID when it registers, which is not on every start.
        if (BuildConfig.DEBUG) {
            val _ = FirebaseInstallations.getInstance().id.addOnSuccessListener(::logInstallationId)
        }
    }
}

/** What only the application knows, since the build configuration lives in this module. */
internal val appModule = module {
    single(named<InstalledVersion>()) { BuildConfig.VERSION_NAME.removeSuffix("-debug") }
    single<InstallationIdSource> { FirebaseInstallationIdSource() }
    single<NotificationPermission> { AndroidNotificationPermission(androidContext()) }
}
