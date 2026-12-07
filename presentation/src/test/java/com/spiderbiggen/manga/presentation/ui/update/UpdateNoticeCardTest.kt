package com.spiderbiggen.manga.presentation.ui.update

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdateNoticeCardTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given a newer version when shown then the download is announced`() {
        composeTestRule.setContent {
            InkyTheme {
                UpdateNoticeCard(
                    notice = UpdateNoticeViewData.Available("1.3.0", "https://example.com/app.apk"),
                    onDismiss = {},
                    onShowChangelog = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Update available").assertIsDisplayed()
        composeTestRule.onNodeWithText("Version 1.3.0 is ready to download.").assertIsDisplayed()
    }
}
