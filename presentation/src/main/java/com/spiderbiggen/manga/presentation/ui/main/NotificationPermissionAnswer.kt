package com.spiderbiggen.manga.presentation.ui.main

internal enum class NotificationPermissionAnswer {
    Granted,
    Declined,

    /** Android did not ask, as the user refused before. Only its settings can allow it now. */
    Blocked,
}

/**
 * Reads the answer to a permission request. Android offers an explanation after a first refusal, so
 * having none to offer both before and after the request means that nothing was asked.
 */
internal fun notificationPermissionAnswer(
    granted: Boolean,
    couldExplain: Boolean,
    canExplain: Boolean,
): NotificationPermissionAnswer =
    when {
        granted -> NotificationPermissionAnswer.Granted
        !couldExplain && !canExplain -> NotificationPermissionAnswer.Blocked
        else -> NotificationPermissionAnswer.Declined
    }
