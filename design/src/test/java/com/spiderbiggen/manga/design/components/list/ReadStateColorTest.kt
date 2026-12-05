package com.spiderbiggen.manga.design.components.list

import androidx.compose.ui.graphics.Color
import com.spiderbiggen.manga.design.theme.readContentAlpha
import org.junit.Assert.assertEquals
import org.junit.Test

class ReadStateColorTest {

    @Test
    fun `given unread content when choosing its colour then it keeps the colour`() {
        assertEquals(
            Color.Black,
            readStateColor(Color.Black, isRead = false, surface = Color.White),
        )
    }

    @Test
    fun `given read content when choosing its colour then it is dimmed for the surface`() {
        val dimmed = readStateColor(Color.Black, isRead = true, surface = Color.White)

        assertEquals(Color.Black.copy(alpha = readContentAlpha(Color.White)), dimmed)
    }
}
