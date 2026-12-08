package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainNavigationBarTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given home is selected when shown then only home is selected`() {
        setContent(MainTab.Home)

        composeTestRule.onNodeWithText("Home").assertIsSelected()
        composeTestRule.onNodeWithText("Library").assertIsNotSelected()
    }

    @Test
    fun `given library is selected when shown then only library is selected`() {
        setContent(MainTab.Library)

        composeTestRule.onNodeWithText("Library").assertIsSelected()
        composeTestRule.onNodeWithText("Home").assertIsNotSelected()
    }

    @Test
    fun `given a tab is clicked when clicked then that tab is selected`() {
        val selected = mutableListOf<MainTab>()
        setContent(MainTab.Home, onSelect = { selected += it })

        composeTestRule.onNodeWithText("Library").performClick()
        composeTestRule.onNodeWithText("Home").performClick()

        assertEquals(listOf(MainTab.Library, MainTab.Home), selected)
    }

    private fun setContent(selected: MainTab, onSelect: (MainTab) -> Unit = {}) {
        composeTestRule.setContent {
            InkyTheme { MainNavigationBar(selected = selected, onSelect = onSelect) }
        }
    }
}
