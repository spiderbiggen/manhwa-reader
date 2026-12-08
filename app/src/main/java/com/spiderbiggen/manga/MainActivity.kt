package com.spiderbiggen.manga

import android.content.Intent
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import com.spiderbiggen.manga.domain.usecase.remote.RemoteSync
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.main.MainContent
import com.spiderbiggen.manga.push.pushDestination
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val remoteSync: RemoteSync by inject()
    private val schedulePushRegistration: SchedulePushRegistration by inject()
    // Buffered, as a tapped notification is read before the screens are there to follow it.
    private val destinations = Channel<PushDestination>(Channel.BUFFERED)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(navigationBarStyle = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT))

        val appVersionName = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
        val tappedNotifications = destinations.receiveAsFlow()
        setContent {
            CompositionLocalProvider(LocalAppVersion provides appVersionName) {
                MainContent(tappedNotifications)
            }
        }
        // A recreated activity has its screens restored, so the intent was already followed.
        if (savedInstanceState == null) follow(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        follow(intent)
    }

    private fun follow(intent: Intent) {
        intent.pushDestination()?.let {
            val _ = destinations.trySend(it)
        }
    }

    override fun onStart() {
        super.onStart()
        // Every time the app comes to the front. A run that is already going is left alone.
        remoteSync.sync()
        schedulePushRegistration()
    }
}
