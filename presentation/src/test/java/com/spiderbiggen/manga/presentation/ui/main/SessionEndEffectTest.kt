package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.AuthRoute
import com.spiderbiggen.manga.presentation.ui.profile.overview.navigation.ProfileOverviewRoute
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordRoute
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val MESSAGE = "You've been signed out. Sign in again to keep syncing."

@RunWith(AndroidJUnit4::class)
class SessionEndEffectTest {
    @get:Rule val composeTestRule = createComposeRule()

    private val ended = Channel<Unit>(Channel.BUFFERED)

    @Test
    fun `given a screen without an account when the session ends then signing in is offered`() {
        val backStack = NavBackStack<NavKey>(HomeRoute)
        setContent(backStack)

        endSession()
        composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign in").performClick()
        composeTestRule.waitForIdle()

        assertEquals(listOf(HomeRoute, AuthRoute), backStack.toList())
    }

    @Test
    fun `given the offer is shown when signing in is opened then the offer is withdrawn`() {
        val backStack = NavBackStack<NavKey>(HomeRoute)
        setContent(backStack)
        endSession()

        composeTestRule.runOnIdle { backStack.add(AuthRoute) }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
    }

    @Test
    fun `given the password screen when the session ends then it is left`() {
        val backStack = NavBackStack<NavKey>(HomeRoute, ProfileOverviewRoute, ChangePasswordRoute)
        setContent(backStack)

        endSession()

        assertEquals(listOf(HomeRoute, ProfileOverviewRoute), backStack.toList())
        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
    }

    @Test
    fun `given the profile when the session ends then nothing is offered`() {
        val backStack = NavBackStack<NavKey>(HomeRoute, ProfileOverviewRoute)
        setContent(backStack)

        endSession()

        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
        assertEquals(listOf(HomeRoute, ProfileOverviewRoute), backStack.toList())
    }

    private fun endSession() {
        composeTestRule.runOnIdle {
            val _ = ended.trySend(Unit)
        }
        composeTestRule.waitForIdle()
    }

    private fun setContent(backStack: NavBackStack<NavKey>) {
        val flow = ended.receiveAsFlow()
        composeTestRule.setContent {
            InkyTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                SessionEndEffect(flow, backStack, snackbarHostState)
                SnackbarHost(snackbarHostState)
            }
        }
    }
}
