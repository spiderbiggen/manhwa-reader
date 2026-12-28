package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.push.PushDestination
import com.spiderbiggen.manga.presentation.framework.adapter.NotificationPermissionEffect
import com.spiderbiggen.manga.presentation.framework.adapter.StatusBarProtection
import com.spiderbiggen.manga.presentation.ui.home.navigation.HomeRoute
import com.spiderbiggen.manga.presentation.ui.profile.navigation.profile
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileState
import com.spiderbiggen.manga.presentation.ui.profile.state.ProfileViewModel
import com.spiderbiggen.manga.presentation.ui.series.navigation.series
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.androidx.compose.koinViewModel

val LocalAppVersion = staticCompositionLocalOf { "" }

@Composable
fun MainContent(tappedNotifications: Flow<PushDestination> = emptyFlow()) {
    val snackbarHostState = remember { SnackbarHostState() }

    val profileViewModel: ProfileViewModel = koinViewModel()
    val profileState = profileViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(profileViewModel, snackbarHostState) {
        profileViewModel.snackbarFlow.collect {
            snackbarHostState.showSnackbar(it)
        }
    }

    val syncFailureViewModel: SyncFailureViewModel = koinViewModel()
    LaunchedEffect(syncFailureViewModel, snackbarHostState) {
        syncFailureViewModel.failures.collect { snackbarHostState.showSnackbar(it) }
    }

    InkyTheme {
        AppNavHost(
            snackbarHostState = snackbarHostState,
            profileState = profileState,
            tappedNotifications = tappedNotifications,
        )
        StatusBarProtection()
    }
}

@Composable
private fun AppNavHost(
    snackbarHostState: SnackbarHostState,
    profileState: State<ProfileState>,
    tappedNotifications: Flow<PushDestination>,
) {
    val backStack = rememberNavBackStack(HomeRoute)
    val sessionEndViewModel: SessionEndViewModel = koinViewModel()
    SessionEndEffect(sessionEndViewModel.ended, backStack, snackbarHostState)
    NotificationEffects(tappedNotifications, backStack)
    val slideSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val floatAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val currentTab = backStack.lastOrNull()?.mainTab()
    // The bar slides away on the other screens, so remember which tab it showed last.
    var shownTab by remember { mutableStateOf(MainTab.Home) }
    if (currentTab != null) shownTab = currentTab
    val barInsets = remember { MainBarInsets() }
    // The bar lies over the screens instead of taking space from them. Hiding it then does not
    // resize the screen that is left, which would move a list that is scrolled to its end.
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // The bar belongs to the top-level destinations only and stays put while switching tabs.
        // It comes first, so its height is known when the screens are measured.
        AnimatedVisibility(
            visible = currentTab != null,
            modifier = Modifier.align(Alignment.BottomCenter).zIndex(1f),
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            MainNavigationBar(
                selected = shownTab,
                onSelect = backStack::selectTab,
                modifier = Modifier.onSizeChanged { barInsets.height = it.height },
            )
        }
        CompositionLocalProvider(LocalMainBarInsets provides barInsets) {
            NavDisplay(
                modifier = Modifier.fillMaxSize(),
                entryDecorators =
                    listOf(
                        // Add the default decorators for managing scenes and saving state
                        rememberSaveableStateHolderNavEntryDecorator(),
                        // Then add the view model store decorator
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                backStack = backStack,
                transitionSpec = { navTransition(slideSpec, fadeSpec, forward = true) },
                popTransitionSpec = { navTransition(slideSpec, fadeSpec, forward = false) },
                predictivePopTransitionSpec = { _ ->
                    navTransition(slideSpec, fadeSpec, forward = false)
                },
                entryProvider =
                    entryProvider {
                        series(
                            backStack = backStack,
                            profileState = profileState,
                            snackbarHostState = snackbarHostState,
                            floatAnimationSpec = floatAnimationSpec,
                        )

                        profile(backStack = backStack, snackbarHostState = snackbarHostState)
                    },
            )
        }
    }
}

/** Switching between tabs does not move the screens, so the top bars do not slide either. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.isTabSwitch(): Boolean =
    initialState.isTab() && targetState.isTab()

private fun AnimatedContentTransitionScope<Scene<NavKey>>.navTransition(
    slideSpec: FiniteAnimationSpec<IntOffset>,
    fadeSpec: FiniteAnimationSpec<Float>,
    forward: Boolean,
): ContentTransform =
    navTransitionKind(isTabSwitch(), forward).toContentTransform(slideSpec, fadeSpec)

/** Asks to allow notifications, and follows the ones that are tapped. */
@Composable
private fun NotificationEffects(
    tappedNotifications: Flow<PushDestination>,
    backStack: NavBackStack<NavKey>,
    viewModel: NotificationViewModel = koinViewModel(),
) {
    val isPermissionWanted by viewModel.isPermissionWanted.collectAsStateWithLifecycle()
    val wasPermissionRefused by viewModel.wasPermissionRefused.collectAsStateWithLifecycle()
    NotificationPermissionEffect(
        wanted = isPermissionWanted,
        refusedBefore = wasPermissionRefused,
        onGrant = viewModel::onPermissionGranted,
        onRefuse = viewModel::onPermissionRefused,
        onDecline = viewModel::onPermissionDeclined,
    )
    PushNavigationEffect(tappedNotifications, backStack, viewModel::showFavorites)
}
