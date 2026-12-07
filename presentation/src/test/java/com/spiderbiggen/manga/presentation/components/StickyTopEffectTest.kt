package com.spiderbiggen.manga.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.collections.immutable.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StickyTopEffectTest {
    @get:Rule val composeTestRule = createComposeRule()

    private val items = mutableStateOf((1..100).map { "Item $it" }.toImmutableList())
    private val listState = LazyListState()

    @Test
    fun `given a list at the top when an item is added at the start then it is shown`() {
        setContent()

        addItemAtTheStart()

        composeTestRule.onNodeWithText(NEW_ITEM).assertIsDisplayed()
        assertEquals(0, listState.firstVisibleItemIndex)
    }

    @Test
    fun `given a scrolled list when an item is added at the start then it keeps its place`() {
        setContent()
        composeTestRule.onNodeWithTag(LIST_TAG).performTouchInput { swipeUp() }
        composeTestRule.waitForIdle()
        val firstVisibleKey = firstVisibleKey()
        assertNotEquals("Item 1", firstVisibleKey)

        addItemAtTheStart()

        assertEquals(firstVisibleKey, firstVisibleKey())
    }

    private fun setContent() {
        composeTestRule.setContent {
            // Read the state here, as the screens do: they hand the list a new value. A list that
            // reads the state itself can be measured again before the effect runs on the JVM.
            val current = items.value
            StickyTopEffect(current, listState)
            LazyColumn(Modifier.height(240.dp).testTag(LIST_TAG), state = listState) {
                items(current, key = { it }) { Text(it, Modifier.height(48.dp)) }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun addItemAtTheStart() {
        composeTestRule.runOnIdle {
            items.value = (listOf(NEW_ITEM) + items.value).toImmutableList()
        }
        composeTestRule.waitForIdle()
    }

    private fun firstVisibleKey(): Any = composeTestRule.runOnIdle {
        listState.layoutInfo.visibleItemsInfo.first().key
    }
}

private const val LIST_TAG = "list"
private const val NEW_ITEM = "New item"
