package com.spiderbiggen.manga.domain.usecase.push

/**
 * Brings what the server knows about this installation in line with what the user wants, in the
 * background. It does nothing while signed out, and a failed attempt is repeated later.
 */
fun interface SchedulePushRegistration {
    operator fun invoke()
}
