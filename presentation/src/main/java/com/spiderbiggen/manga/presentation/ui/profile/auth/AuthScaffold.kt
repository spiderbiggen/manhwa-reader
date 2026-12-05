package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import kotlinx.collections.immutable.ImmutableList

internal val authFormMaxWidth = 400.dp
private val sheetCorner = 28.dp

/** How much of the covers stays above the sheet at least, which leaves room for the back button. */
private val minCoverHeight = 96.dp

/** The forms that this frame is shown around. */
enum class AuthForm {
    SignIn,
    Register,

    /** Choosing a new password, which an account can require before it signs in. */
    ReplacePassword,
    ChangePassword,
}

/** What the frame of the screen shows around the form. [account] names whose password it is. */
@Immutable
internal data class AuthFrame(
    val form: AuthForm,
    val isBackEnabled: Boolean,
    val account: String = "",
)

/** The parts of the form: the fields differ per form, the footer is shared. */
@Immutable
internal data class AuthSlots(
    val fields: @Composable (form: AuthForm) -> Unit,
    val footer: @Composable () -> Unit = {},
)

/** The covers, introduction and back button around the form, laid out to suit the window size. */
@Composable
internal fun AuthScaffold(
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    slots: AuthSlots,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Measured without the keyboard, so that opening it never switches the layout.
        BoxWithConstraints {
            val width = maxWidth
            when (val layout = authLayoutFor(width, maxHeight)) {
                AuthLayout.Sheet,
                AuthLayout.TallSheet -> SheetLayout(layout, frame, covers, onBackClick, slots)

                AuthLayout.CenteredPanel ->
                    CenteredPanelLayout(width, frame, covers, onBackClick, slots)

                AuthLayout.EndCard -> EndCardLayout(width, frame, covers, onBackClick, slots)
            }
        }
    }
}

/**
 * A sheet as tall as its content, resting on the bottom edge, so that the buttons stay put when the
 * other form is taller. The covers fill what is left above it, and make way once it needs the room.
 */
@Composable
private fun SheetLayout(
    layout: AuthLayout,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    slots: AuthSlots,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        CoverWall(covers, Modifier.fillMaxSize())
        BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
            Box(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
            ) {
                Surface(
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .padding(top = minCoverHeight)
                            .fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = sheetCorner, topEnd = sheetCorner),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.navigationBarsPadding().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SwitchingForm(frame.form) { form ->
                            if (layout == AuthLayout.TallSheet) {
                                StackedHeader(form, frame.account)
                            } else {
                                SideBySideHeader(form, frame.account, logoSize = 48.dp)
                            }
                            FormArea { slots.fields(form) }
                        }
                        Footer(content = slots.footer)
                    }
                }
                AuthBackButton(frame.isBackEnabled, onBackClick)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CenteredPanelLayout(
    width: Dp,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    slots: AuthSlots,
    modifier: Modifier = Modifier,
) {
    // The keyboard leaves so little height here that the introduction makes way for the form.
    val isKeyboardOpen = WindowInsets.isImeVisible
    Box(modifier.fillMaxSize()) {
        CoverWall(covers, Modifier.fillMaxSize())
        Panel(
            modifier =
                Modifier.align(Alignment.TopCenter)
                    .width(centeredPanelWidth(width))
                    .fillMaxHeight(),
            shape = RectangleShape,
            verticalPadding = 8.dp,
            footer = slots.footer,
        ) {
            SwitchingForm(frame.form) { form ->
                if (!isKeyboardOpen) SideBySideHeader(form, frame.account, logoSize = 40.dp)
                FormArea { slots.fields(form) }
            }
        }
        AuthBackButton(frame.isBackEnabled, onBackClick)
    }
}

@Composable
private fun EndCardLayout(
    width: Dp,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    slots: AuthSlots,
    modifier: Modifier = Modifier,
) {
    val placement = endCardPlacement(width)
    Box(modifier.fillMaxSize()) {
        CoverWall(covers, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            Panel(
                modifier =
                    Modifier.align(Alignment.CenterEnd)
                        .padding(end = placement.margin, top = placement.margin)
                        .padding(bottom = placement.margin)
                        .width(placement.width)
                        .fillMaxHeight(),
                shape = MaterialTheme.shapes.extraLarge,
                verticalPadding = 24.dp,
                footer = slots.footer,
            ) {
                SwitchingForm(frame.form) { form ->
                    StackedHeader(form, frame.account)
                    FormArea { slots.fields(form) }
                }
            }
        }
        AuthBackButton(frame.isBackEnabled, onBackClick)
    }
}

/**
 * A surface with its content resting on the bottom edge, so that the buttons stay put when the
 * other form is taller. Scrolls once the content no longer fits.
 */
@Composable
private fun Panel(
    shape: Shape,
    verticalPadding: Dp,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(modifier, shape = shape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(horizontal = 32.dp, vertical = verticalPadding),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                content()
                Footer(content = footer)
            }
        }
    }
}

/** Fades from one form to the other while resizing, with the bottom edge held in place. */
@Composable
private fun SwitchingForm(
    form: AuthForm,
    modifier: Modifier = Modifier,
    content: @Composable (form: AuthForm) -> Unit,
) {
    AnimatedContent(
        targetState = form,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            fadeThrough()
                .using(SizeTransform(clip = false) { _, _ -> tween(SWITCH_ANIMATION_MILLIS) })
        },
        contentAlignment = Alignment.BottomCenter,
        label = "authForm",
    ) { target ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content(target)
        }
    }
}

@Composable
internal fun BoxScope.AuthBackButton(
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.align(Alignment.TopStart).safeDrawingPadding().padding(8.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.background,
    ) {
        IconButton(onClick = onClick, enabled = isEnabled) {
            Icon(painterResource(R.drawable.arrow_back), stringResource(R.string.action_back))
        }
    }
}

@Composable
private fun FormArea(modifier: Modifier = Modifier, form: @Composable () -> Unit) {
    Column(
        modifier = modifier.widthIn(max = authFormMaxWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        form()
    }
}

@Composable
private fun Footer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.widthIn(max = authFormMaxWidth).fillMaxWidth().padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
        Text(
            text = LocalAppVersion.current,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
