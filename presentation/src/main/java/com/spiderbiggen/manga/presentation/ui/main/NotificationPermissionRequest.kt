package com.spiderbiggen.manga.presentation.ui.main

/** What to do about the permission, and what to remember for the next change. */
internal data class NotificationPermissionRequest(val ask: Boolean, val hasAsked: Boolean)

/**
 * Asks once for as long as notifications stay [wanted], which `null` leaves undecided. Turning them
 * off, or signing out, makes the next time ask again.
 */
internal fun notificationPermissionRequest(
    wanted: Boolean?,
    hasAsked: Boolean,
): NotificationPermissionRequest =
    when (wanted) {
        null -> NotificationPermissionRequest(ask = false, hasAsked = hasAsked)
        false -> NotificationPermissionRequest(ask = false, hasAsked = false)
        true -> NotificationPermissionRequest(ask = !hasAsked, hasAsked = true)
    }
