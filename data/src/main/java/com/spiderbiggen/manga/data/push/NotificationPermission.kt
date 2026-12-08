package com.spiderbiggen.manga.data.push

/** Whether Android lets the app show notifications. */
fun interface NotificationPermission {
    fun isGranted(): Boolean
}
