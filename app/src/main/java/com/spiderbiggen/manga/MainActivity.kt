package com.spiderbiggen.manga

import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.main.MainContent
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val remoteSync: RemoteSync by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(navigationBarStyle = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT))

        val appVersionName = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
        setContent {
            CompositionLocalProvider(LocalAppVersion provides appVersionName) {
                MainContent()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Every time the app comes to the front. A run that is already going is left alone.
        remoteSync.sync()
    }
}
