package com.spiderbiggen.manga.presentation.ui.main

internal enum class NotificationPermissionAnswer {
    Granted,
    Declined,

    /** Android did not ask, as the user refused before. Only its settings can allow it now. */
    Blocked,
}

/**
 * Reads the answer to a permission request. Android offers an explanation after a first refusal, so
 * having none to offer before or after means that nothing was refused just now. That is also what
 * closing the first prompt looks like, so it only counts as blocked after an earlier refusal.
 */
internal fun notificationPermissionAnswer(
    granted: Boolean,
    couldExplain: Boolean,
    canExplain: Boolean,
    refusedBefore: Boolean,
): NotificationPermissionAnswer =
    when {
        granted -> NotificationPermissionAnswer.Granted
        refusedBefore && !couldExplain && !canExplain -> NotificationPermissionAnswer.Blocked
        else -> NotificationPermissionAnswer.Declined
    }
