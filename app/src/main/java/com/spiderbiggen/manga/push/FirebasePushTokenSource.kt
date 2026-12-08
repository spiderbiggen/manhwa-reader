package com.spiderbiggen.manga.push

import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import com.spiderbiggen.manga.data.push.PushTokenSource
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class FirebasePushTokenSource(
    private val request: () -> Task<String> = { FirebaseMessaging.getInstance().token }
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
