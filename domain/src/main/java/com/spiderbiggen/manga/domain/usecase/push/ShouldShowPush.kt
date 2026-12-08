package com.spiderbiggen.manga.domain.usecase.push

/** Whether a push message that arrives now should be shown. */
fun interface ShouldShowPush {
    suspend operator fun invoke(): Boolean
}
