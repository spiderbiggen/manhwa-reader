package com.spiderbiggen.manga.domain.usecase.push

/**
 * Registers this installation for the push messages of the session, in the background. It does
 * nothing while signed out, and a failed attempt is repeated later.
 */
fun interface SchedulePushRegistration {
    operator fun invoke()
}
