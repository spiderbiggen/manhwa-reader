package com.spiderbiggen.manga.push

import com.google.android.gms.tasks.Task
import com.google.firebase.installations.FirebaseInstallations
import com.spiderbiggen.manga.data.push.InstallationIdSource
import kotlinx.coroutines.tasks.await

/**
 * The Firebase installation ID, which FCM addresses messages to. The SDK registers it by itself and
 * reports changes to [PushMessagingService.onRegistered].
 */
class FirebaseInstallationIdSource(
    private val request: () -> Task<String> = { FirebaseInstallations.getInstance().id }
) : InstallationIdSource {
    override suspend fun current(): String = request().await()
}
