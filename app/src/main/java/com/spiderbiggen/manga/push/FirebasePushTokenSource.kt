package com.spiderbiggen.manga.push

import com.google.android.gms.tasks.Task
import com.google.firebase.installations.FirebaseInstallations
import com.spiderbiggen.manga.data.push.PushTokenSource
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * The Firebase installation ID, which FCM addresses messages to. The SDK registers it by itself and
 * reports changes to [PushMessagingService.onRegistered].
 */
class FirebasePushTokenSource(
    private val request: () -> Task<String> = { FirebaseInstallations.getInstance().id }
) : PushTokenSource {
    override suspend fun current(): String = suspendCancellableCoroutine { continuation ->
        val _ =
            request().addOnCompleteListener { task ->
                val error = task.exception
                if (error == null) continuation.resume(task.result)
                else continuation.resumeWithException(error)
            }
    }
}
