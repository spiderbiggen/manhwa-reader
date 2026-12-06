package com.spiderbiggen.manga.presentation.ui.profile.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class RecentCoversTest {
    @Test
    fun `given series when covers are picked then the most recently updated come first`() {
        val covers =
            recentCovers(listOf(overview("old", 1), overview("new", 3), overview("mid", 2)))

        assertEquals(listOf("new", "mid", "old"), covers)
    }

    @Test
    fun `given series without a cover when covers are picked then they are skipped`() {
        assertEquals(listOf("cover"), recentCovers(listOf(overview("", 2), overview("cover", 1))))
    }

    @Test
    fun `given many series when covers are picked then only the newest thirty remain`() {
        val covers = recentCovers((1L..40L).map { overview("cover$it", it) })

        assertEquals(30, covers.size)
        assertEquals("cover40", covers.first())
        assertEquals("cover11", covers.last())
    }
}
