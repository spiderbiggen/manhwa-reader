package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.snackbar.SnackbarData
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.AuthRoute
import com.spiderbiggen.manga.presentation.ui.profile.auth.navigation.navigateToAuth
import com.spiderbiggen.manga.presentation.ui.profile.password.ChangePasswordRoute
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
internal fun SessionEndEffect(
    ended: Flow<Unit>,
    backStack: NavBackStack<NavKey>,
    snackbarHostState: SnackbarHostState,
) {
    val message = stringResource(R.string.session_ended)
    val action = stringResource(R.string.session_ended_action)
    LaunchedEffect(ended, backStack, snackbarHostState) {
        ended.collectLatest {
            when (sessionEndResponse(backStack.lastOrNull())) {
                SessionEndResponse.LeaveScreen -> {
                    val _ = backStack.remove(ChangePasswordRoute)
                }
                SessionEndResponse.OfferSignIn ->
                    coroutineScope {
                        val offer = launch {
                            // Whatever is shown now is likely about the same refusal.
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result =
                                snackbarHostState.showSnackbar(
                                    SnackbarData(message, SnackbarDuration.Long, action)
                                )
                            if (result == SnackbarResult.ActionPerformed) backStack.navigateToAuth()
                        }
                        // Signing in has no snackbar host, so the offer would linger until after
                        // it.
                        val watch = launch {
                            val _ = snapshotFlow {
                                backStack.lastOrNull()
                            }
                                .first { it == AuthRoute }
                            offer.cancel()
                        }
                        offer.join()
                        watch.cancel()
                    }
                SessionEndResponse.None -> Unit
            }
        }
    }
}
