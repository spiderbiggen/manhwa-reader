package com.spiderbiggen.manga.presentation.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPermissionRequestTest {
    @Test
    fun `given it is unknown whether they are wanted then nothing is asked or forgotten`() {
        listOf(false, true).forEach { hasAsked ->
            assertEquals(
                NotificationPermissionRequest(ask = false, hasAsked = hasAsked),
                notificationPermissionRequest(wanted = null, hasAsked = hasAsked),
            )
        }
    }

    @Test
    fun `given they become wanted then it asks once`() {
        val first = notificationPermissionRequest(wanted = true, hasAsked = false)
        val again = notificationPermissionRequest(wanted = true, hasAsked = first.hasAsked)

        assertEquals(listOf(true, false), listOf(first.ask, again.ask))
    }

    @Test
    fun `given they are turned off and on again then it asks again`() {
        val off = notificationPermissionRequest(wanted = false, hasAsked = true)
        val on = notificationPermissionRequest(wanted = true, hasAsked = off.hasAsked)

        assertEquals(listOf(false, true), listOf(off.ask, on.ask))
    }
}
