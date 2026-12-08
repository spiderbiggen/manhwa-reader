package com.spiderbiggen.manga.domain.usecase.push

/**
 * Whether a push message that arrives now should be shown. The server may still have the
 * registration when removing it has not gone through yet.
 */
fun interface ShouldShowPush {
    suspend operator fun invoke(): Boolean
}
