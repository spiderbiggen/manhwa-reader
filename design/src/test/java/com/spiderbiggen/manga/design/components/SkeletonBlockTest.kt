package com.spiderbiggen.manga.design.components

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.components.skeleton.SkeletonBlock
import com.spiderbiggen.manga.design.theme.InkyTheme
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

private const val TAG = "skeleton"

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class SkeletonBlockTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given a skeleton when time passes then the highlight moves over it`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            InkyTheme { SkeletonBlock(Modifier.size(100.dp).testTag(TAG)) }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        val atStart = centerColor()

        // Half of a sweep, which puts the highlight over the middle.
        composeTestRule.mainClock.advanceTimeBy(700)

        assertNotEquals(atStart, centerColor())
    }

    private fun centerColor(): Color {
        val pixels = composeTestRule.onNodeWithTag(TAG).captureToImage().toPixelMap()
        return pixels[pixels.width / 2, pixels.height / 2]
    }
}
