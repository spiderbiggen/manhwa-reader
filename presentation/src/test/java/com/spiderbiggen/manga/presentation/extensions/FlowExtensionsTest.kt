package com.spiderbiggen.manga.presentation.extensions

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FlowExtensionsTest {

    @Test
    fun `given a burst of values when throttled then the first and the latest are passed on`() =
        runBlocking {
            val values = flow {
                emit(1)
                emit(2)
                emit(3)
                delay(50)
            }
                .throttleLatest(periodMillis = 200)
                .toList()

            assertEquals(listOf(1, 3), values)
        }

    @Test
    fun `given a single value when throttled then it is passed on`() = runBlocking {
        assertEquals(listOf(1), flow { emit(1) }.throttleLatest(periodMillis = 10).toList())
    }
}
