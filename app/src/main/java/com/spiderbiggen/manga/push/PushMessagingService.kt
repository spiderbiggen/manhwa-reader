package com.spiderbiggen.manga.push

import android.annotation.SuppressLint
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.spiderbiggen.manga.BuildConfig
import com.spiderbiggen.manga.data.push.parseNewChaptersPush
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject

private const val LOG_TAG = "PushToken"

/** Logs the ID that a test message can be sent to. Never in a release build. */
internal fun logInstallationId(installationId: String) {
    if (BuildConfig.DEBUG) {
        val _ = Log.d(LOG_TAG, installationId)
    }
}

// Lint still asks for onNewToken, which onRegistered replaces when registering by installation ID.
@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class PushMessagingService : FirebaseMessagingService() {

    private val schedulePushRegistration: SchedulePushRegistration by inject()
    private val shouldShowPush: ShouldShowPush by inject()

    override fun onRegistered(installationId: String) {
        logInstallationId(installationId)
        schedulePushRegistration()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val push = parseNewChaptersPush(message.data) ?: return
        // Messages are handled on a background thread of the service, which waits for this.
        if (!runBlocking { shouldShowPush() }) return
        val messageId = message.messageId ?: UUID.randomUUID().toString()
        NewChaptersNotifier(this).show(messageId, push)
    }
}
