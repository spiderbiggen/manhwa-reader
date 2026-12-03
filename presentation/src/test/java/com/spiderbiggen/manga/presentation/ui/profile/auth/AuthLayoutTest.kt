package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthLayoutTest {
    @Test
    fun `given a narrow window when the layout is resolved then it is a sheet`() {
        assertEquals(AuthLayout.Sheet, authLayoutFor(412.dp, 915.dp))
        assertEquals(AuthLayout.Sheet, authLayoutFor(599.dp, 400.dp))
    }

    @Test
    fun `given a tablet in portrait when the layout is resolved then it is a tall sheet`() {
        assertEquals(AuthLayout.TallSheet, authLayoutFor(800.dp, 1280.dp))
        assertEquals(AuthLayout.TallSheet, authLayoutFor(600.dp, 480.dp))
    }

    @Test
    fun `given a phone in landscape when the layout is resolved then the panel is centered`() {
        assertEquals(AuthLayout.CenteredPanel, authLayoutFor(915.dp, 412.dp))
    }

    @Test
    fun `given an expanded window when the layout is resolved then the card is in the end half`() {
        assertEquals(AuthLayout.EndCard, authLayoutFor(852.dp, 884.dp))
        assertEquals(AuthLayout.EndCard, authLayoutFor(1280.dp, 800.dp))
    }

    @Test
    fun `given a phone when the band is sized then registration gets less of it`() {
        assertEquals(360.dp, coverBandHeight(AuthLayout.Sheet, 915.dp, isRegistering = false))
        assertEquals(232.dp, coverBandHeight(AuthLayout.Sheet, 915.dp, isRegistering = true))
    }

    @Test
    fun `given a short window when the band is sized then it leaves room for the form`() {
        assertEquals(160.dp, coverBandHeight(AuthLayout.Sheet, 400.dp, isRegistering = false))
    }

    @Test
    fun `given a tablet when the band is sized then it is the same for both forms`() {
        assertEquals(512.dp, coverBandHeight(AuthLayout.TallSheet, 1280.dp, isRegistering = false))
        assertEquals(512.dp, coverBandHeight(AuthLayout.TallSheet, 1280.dp, isRegistering = true))
    }

    @Test
    fun `given little width when the panel is sized then room is left beside it`() {
        assertEquals(456.dp, centeredPanelWidth(600.dp))
        assertEquals(480.dp, centeredPanelWidth(915.dp))
    }

    @Test
    fun `given a foldable when the card is placed then it stays clear of the hinge`() {
        assertEquals(CardPlacement(width = 394.dp, margin = 16.dp), endCardPlacement(852.dp))
    }

    @Test
    fun `given a tablet when the card is placed then it has its full width`() {
        assertEquals(CardPlacement(width = 480.dp, margin = 64.dp), endCardPlacement(1280.dp))
    }

    @Test
    fun `given a phone when the wall is sized then it has three columns`() {
        assertEquals(CoverWallGrid(columns = 3, rows = 3), coverWallGrid(412.dp, 360.dp))
    }

    @Test
    fun `given a very wide window when the wall is sized then the columns are limited`() {
        assertEquals(10, coverWallGrid(2400.dp, 800.dp).columns)
    }
}
