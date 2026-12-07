package com.spiderbiggen.manga.presentation.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.presentation.ui.home.model.HomeBadge
import com.spiderbiggen.manga.presentation.ui.home.model.PickReason
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeTextTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `given each badge when described then it has its own label`() {
        composeTestRule.setContent {
            Column { HomeBadge.entries.forEach { Text(badgeText(it)) } }
        }

        listOf("New chapter", "Returned", "New").forEach {
            composeTestRule.onNodeWithText(it).assertExists()
        }
    }

    @Test
    fun `given a similar pick with shared genres when described then two genres are named`() {
        val genres = persistentListOf("Action", "Fantasy", "Drama")
        composeTestRule.setContent {
            Text(pickReason(PickReason.SimilarTo("Solo Leveling", genres), genres))
        }

        composeTestRule.onNodeWithText("Action · Fantasy").assertExists()
    }

    @Test
    fun `given a similar pick without shared genres when described then its source is named`() {
        composeTestRule.setContent {
            Text(
                pickReason(
                    PickReason.SimilarTo("Solo Leveling", persistentListOf()),
                    persistentListOf(),
                )
            )
        }

        composeTestRule.onNodeWithText("More like Solo Leveling").assertExists()
    }

    @Test
    fun `given a top rated pick when described then its genre and rating are named`() {
        composeTestRule.setContent {
            Column {
                Text(pickReason(PickReason.TopRated(8.5), persistentListOf("Action", "Drama")))
                Text(heroReason(PickReason.TopRated(8.5)) ?: "no hero reason")
            }
        }

        composeTestRule.onNodeWithText("Action · ★ 8.5").assertExists()
        composeTestRule.onNodeWithText("no hero reason").assertExists()
    }
}
