package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthBackButton
import com.spiderbiggen.manga.presentation.ui.profile.auth.AuthLayout
import com.spiderbiggen.manga.presentation.ui.profile.auth.CoverWall
import com.spiderbiggen.manga.presentation.ui.profile.auth.authFormMaxWidth
import com.spiderbiggen.manga.presentation.ui.profile.auth.authLayoutFor
import com.spiderbiggen.manga.presentation.ui.profile.auth.centeredPanelWidth
import com.spiderbiggen.manga.presentation.ui.profile.auth.endCardPlacement
import kotlinx.collections.immutable.ImmutableList

private val sheetCorner = 28.dp

/** How far down the avatar starts, which leaves covers showing above the sheet. */
private val coverHeight = 168.dp

/**
 * The covers of the sign in screen with the account on a sheet, or on a card beside them on a wide
 * window. On the sheet the avatar sits on its top edge.
 */
@Composable
internal fun ProfileScaffold(
    covers: ImmutableList<String>,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    avatar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints {
            val width = maxWidth
            val layout = authLayoutFor(width, maxHeight)
            CoverWall(covers, Modifier.fillMaxSize())
            when (layout) {
                AuthLayout.Sheet,
                AuthLayout.TallSheet -> ProfileSheet(avatar, content = content)

                AuthLayout.CenteredPanel ->
                    ProfileCard(
                        modifier =
                            Modifier.align(Alignment.TopCenter).width(centeredPanelWidth(width)),
                        shape = RectangleShape,
                        avatar = avatar,
                        content = content,
                    )

                AuthLayout.EndCard -> {
                    val placement = endCardPlacement(width)
                    ProfileCard(
                        modifier =
                            Modifier.align(Alignment.CenterEnd)
                                .safeDrawingPadding()
                                .padding(vertical = placement.margin)
                                .padding(end = placement.margin)
                                .width(placement.width),
                        shape = MaterialTheme.shapes.extraLarge,
                        avatar = avatar,
                        content = content,
                    )
                }
            }
            AuthBackButton(isEnabled = true, onClick = onBackClick)
            SnackbarHost(
                snackbarHostState,
                Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
            )
        }
    }
}

@Composable
private fun ProfileSheet(
    avatar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = maxHeight
        Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Surface(
                modifier = Modifier.matchParentSize().padding(top = coverHeight + avatarSize / 2),
                shape = RoundedCornerShape(topStart = sheetCorner, topEnd = sheetCorner),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {}
            ProfileColumn(
                modifier =
                    Modifier.align(Alignment.TopCenter)
                        .heightIn(min = height)
                        .padding(top = coverHeight)
                        .navigationBarsPadding(),
                avatar = avatar,
                content = content,
            )
        }
    }
}

@Composable
private fun ProfileCard(
    shape: Shape,
    avatar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        BoxWithConstraints(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            ProfileColumn(
                modifier =
                    Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(top = 24.dp),
                isCentered = true,
                avatar = avatar,
                content = content,
            )
        }
    }
}

/** The account from the avatar down, with the app version at the bottom. */
@Composable
private fun ProfileColumn(
    avatar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    isCentered: Boolean = false,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .widthIn(max = authFormMaxWidth + 48.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isCentered) Spacer(Modifier.weight(1f))
        avatar()
        content()
        Spacer(Modifier.weight(1f))
        Text(LocalAppVersion.current, style = MaterialTheme.typography.labelSmall)
    }
}
