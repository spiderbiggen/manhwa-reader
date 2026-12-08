package com.spiderbiggen.manga.presentation.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPermissionAnswerTest {
    @Test
    fun `given the permission was granted then that is the answer`() {
        assertEquals(
            NotificationPermissionAnswer.Granted,
            notificationPermissionAnswer(granted = true, couldExplain = false, canExplain = false),
        )
    }

    @Test
    fun `given the user refused then it is declined`() {
        listOf(false to true, true to false, true to true).forEach { (before, after) ->
            assertEquals(
                NotificationPermissionAnswer.Declined,
                notificationPermissionAnswer(false, couldExplain = before, canExplain = after),
            )
        }
    }

    @Test
    fun `given Android did not ask then it is blocked`() {
        assertEquals(
            NotificationPermissionAnswer.Blocked,
            notificationPermissionAnswer(granted = false, couldExplain = false, canExplain = false),
        )
    }
}
