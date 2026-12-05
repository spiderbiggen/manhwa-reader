package com.spiderbiggen.manga.presentation.ui.profile.password

import com.spiderbiggen.manga.presentation.ui.profile.auth.formatWait
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatWaitTest {
    @Test
    fun `given waits from seconds to an hour when formatted then they read as a timer`() {
        assertEquals("0:05", formatWait(5))
        assertEquals("4:32", formatWait(272))
        assertEquals("60:00", formatWait(3600))
    }
}
