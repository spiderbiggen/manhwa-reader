package com.spiderbiggen.manga

import android.app.Application
import androidx.compose.runtime.Composer
import androidx.compose.runtime.tooling.ComposeStackTraceMode
import com.google.firebase.messaging.FirebaseMessaging
import com.spiderbiggen.manga.data.di.InstalledVersion
import com.spiderbiggen.manga.data.di.dataModule
import com.spiderbiggen.manga.data.push.PushTokenSource
import com.spiderbiggen.manga.presentation.di.presentationModule
import com.spiderbiggen.manga.push.FirebasePushTokenSource
import com.spiderbiggen.manga.push.logPushToken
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

        if (BuildConfig.DEBUG) {
            val _ = FirebaseMessaging.getInstance().token.addOnSuccessListener(::logPushToken)
        }
    }
}

/** What only the application knows, since the build configuration lives in this module. */
internal val appModule = module {
    single(named<InstalledVersion>()) { BuildConfig.VERSION_NAME.removeSuffix("-debug") }
    single<PushTokenSource> { FirebasePushTokenSource() }
}
