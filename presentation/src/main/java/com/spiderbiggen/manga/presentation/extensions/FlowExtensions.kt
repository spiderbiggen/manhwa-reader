package com.spiderbiggen.manga.presentation.extensions

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.transform

/**
 * Passes on the first value at once, then at most one value each [periodMillis], always the latest.
 *
 * A burst of values, such as the writes of a synchronization, shows as one change instead of many.
 */
fun <T> Flow<T>.throttleLatest(periodMillis: Long): Flow<T> =
    conflate().transform {
        emit(it)
        delay(periodMillis)
    }
