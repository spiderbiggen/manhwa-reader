package com.spiderbiggen.manga.presentation.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPermissionAnswerTest {
    @Test
    fun `given the permission was granted then that is the answer`() {
        assertEquals(
            NotificationPermissionAnswer.Granted,
            notificationPermissionAnswer(
                granted = true,
                couldExplain = false,
                canExplain = false,
                refusedBefore = true,
            ),
        )
    }

    @Test
    fun `given the user refused then it is declined`() {
        listOf(false to true, true to false, true to true).forEach { (before, after) ->
            assertEquals(
                NotificationPermissionAnswer.Declined,
                notificationPermissionAnswer(
                    false,
                    couldExplain = before,
                    canExplain = after,
                    refusedBefore = true,
                ),
            )
        }
    }

    @Test
    fun `given Android did not ask after an earlier refusal then it is blocked`() {
        assertEquals(
            NotificationPermissionAnswer.Blocked,
            notificationPermissionAnswer(
                granted = false,
                couldExplain = false,
                canExplain = false,
                refusedBefore = true,
            ),
        )
    }

    @Test
    fun `given the first prompt is closed without a choice then it is declined`() {
        assertEquals(
            NotificationPermissionAnswer.Declined,
            notificationPermissionAnswer(
                granted = false,
                couldExplain = false,
                canExplain = false,
                refusedBefore = false,
            ),
        )
    }
}
