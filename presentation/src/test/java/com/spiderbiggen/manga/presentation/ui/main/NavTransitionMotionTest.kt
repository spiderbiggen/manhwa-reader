package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntOffset
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavTransitionMotionTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given a fade when halfway then neither screen has moved`() {
        halfway(NavTransitionKind.Fade)

        assertEquals(0f, left("old"), 0f)
        assertEquals(0f, left("new"), 0f)
    }

    @Test
    fun `given a forward slide when halfway then the new screen comes from the end`() {
        halfway(NavTransitionKind.SlideForward)

        assertTrue(left("new") > 0f)
        assertTrue(left("old") < 0f)
    }

    @Test
    fun `given a backward slide when halfway then the old screen leaves to the end`() {
        halfway(NavTransitionKind.SlideBack)

        assertTrue(left("new") < 0f)
        assertTrue(left("old") > 0f)
    }

    private fun left(text: String): Float =
        composeTestRule.onNodeWithText(text).fetchSemanticsNode().positionInRoot.x

    private fun halfway(kind: NavTransitionKind) {
        var screen by mutableStateOf("old")
        composeTestRule.setContent {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    kind.toContentTransform(
                        slideSpec = tween<IntOffset>(DURATION, easing = LinearEasing),
                        fadeSpec = tween(DURATION, easing = LinearEasing),
                    )
                },
                label = "screens",
            ) {
                Text(it, Modifier.fillMaxSize())
            }
        }
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.runOnIdle {
            screen = "new"
            Snapshot.sendApplyNotifications()
        }
        // One frame to recompose with the new screen, one for the transition to start.
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeBy(DURATION / 2L)
    }

    private companion object {
        const val DURATION = 1_000
    }
}
