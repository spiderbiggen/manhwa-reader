package com.spiderbiggen.manga.domain.usecase.push

/**
 * Registers the push token for this session with the server, in the background. It does nothing
 * while signed out, and a failed attempt is repeated later.
 */
fun interface SchedulePushRegistration {
    operator fun invoke()
}
