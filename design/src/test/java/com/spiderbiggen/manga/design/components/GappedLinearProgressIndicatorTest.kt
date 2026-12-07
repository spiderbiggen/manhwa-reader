package com.spiderbiggen.manga.design.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

private const val TAG = "progress"

// Where the pixels are sampled, as a fraction of the width.
private const val NEAR_START = 0.1f
// Between the end of the longest unfinished bar and the stop indicator.
private const val IN_THE_GAP = 0.965f

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(AndroidJUnit4::class)
class GappedLinearProgressIndicatorTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given progress close to the end when drawn then the bar does not look complete`() {
        setContent(progress = 0.995f)

        assertEquals(Color.Red, colorAt(NEAR_START))
        assertNotEquals(Color.Red, colorAt(IN_THE_GAP))
    }

    @Test
    fun `given complete progress when drawn then the whole bar is filled`() {
        setContent(progress = 1f)

        assertEquals(Color.Red, colorAt(NEAR_START))
        assertEquals(Color.Red, colorAt(IN_THE_GAP))
    }

    @Test
    fun `given a right to left layout when drawn then the bar fills from the right`() {
        setContent(progress = 0.5f, direction = LayoutDirection.Rtl, strokeCap = StrokeCap.Butt)

        assertEquals(Color.Red, colorAt(1f - NEAR_START))
        assertEquals(Color.Blue, colorAt(NEAR_START))
    }

    @Test
    fun `given progress outside of its range when described then it is kept within`() {
        setContent(progress = 3f)

        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1f, 0f..1f)))
            .assertExists()
    }

    @Test
    fun `given progress that is not a number when described then it is reported as none`() {
        setContent(progress = Float.NaN)

        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f)))
            .assertExists()
    }

    private fun colorAt(fraction: Float): Color {
        val pixels = composeTestRule.onNodeWithTag(TAG).captureToImage().toPixelMap()
        return pixels[(pixels.width * fraction).toInt(), pixels.height / 2]
    }

    private fun setContent(
        progress: Float,
        direction: LayoutDirection = LayoutDirection.Ltr,
        strokeCap: StrokeCap = StrokeCap.Round,
    ) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                GappedLinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.width(200.dp).testTag(TAG),
                    color = Color.Red,
                    trackColor = Color.Blue,
                    strokeCap = strokeCap,
                )
            }
        }
    }
}
