package com.spiderbiggen.manga.domain.usecase.push

/**
 * Brings the push token the server knows for this session in line with what the user wants, in the
 * background. It does nothing while signed out, and a failed attempt is repeated later.
 */
fun interface SchedulePushRegistration {
    operator fun invoke()
}
