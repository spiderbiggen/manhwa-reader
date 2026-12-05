package com.spiderbiggen.manga.presentation.ui.profile.overview

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class SyncTimeTest {
    private val now = Instant.parse("2026-01-05T18:00:00Z")

    @Test
    fun `given a time earlier today when formatted then only the time is shown`() {
        assertEquals("today at 14:32", format("2026-01-05T14:32:00Z"))
    }

    @Test
    fun `given a time on another day when formatted then the date is shown`() {
        assertEquals("Sun, January 4, 2026 23:59", format("2026-01-04T23:59:00Z"))
    }

    private fun format(time: String) = formatSyncTime(Instant.parse(time), now, TimeZone.UTC)
}
