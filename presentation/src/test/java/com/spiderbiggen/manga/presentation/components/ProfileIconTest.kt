package com.spiderbiggen.manga.presentation.components

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.testing.FakeImagesRule
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileIconTest {
    @get:Rule val images = FakeImagesRule()
    @get:Rule val composeTestRule = createComposeRule()

    private val progress = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

    @Test
    fun `given a signed in user when shown then their picture is described as the profile`() {
        setContent(ProfileState.Authenticated("reader", "https://example.com/a.jpg", false))

        composeTestRule.onNodeWithContentDescription("Profile").assertIsDisplayed()
        composeTestRule.onNode(progress).assertDoesNotExist()
    }

    @Test
    fun `given the account is refreshing when shown then progress is displayed`() {
        setContent(ProfileState.Authenticated("reader", "https://example.com/a.jpg", true))

        composeTestRule.onNode(progress).assertExists()
    }

    private fun setContent(state: ProfileState) {
        composeTestRule.setContent { InkyTheme { ProfileIcon(state) } }
    }
}
