package com.spiderbiggen.manga.presentation.ui.profile.auth

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlinx.coroutines.delay

internal const val THROTTLED_MESSAGE =
    "Too many failed attempts. For your account's safety, wait before trying again."

/** How often the remaining wait is looked at, so that the countdown doesn't skip seconds. */
private val countdownStep = 200.milliseconds

/** Reports the seconds left until [end], and returns once that has passed. */
internal suspend fun countDownTo(end: TimeMark, onSecondsLeft: (Long) -> Unit) {
    var remaining = -end.elapsedNow()
    while (remaining.isPositive()) {
        // Rounded up, so that the countdown never claims to be done while it isn't.
        onSecondsLeft((remaining + 999.milliseconds).inWholeSeconds)
        delay(minOf(remaining, countdownStep))
        remaining = -end.elapsedNow()
    }
}
