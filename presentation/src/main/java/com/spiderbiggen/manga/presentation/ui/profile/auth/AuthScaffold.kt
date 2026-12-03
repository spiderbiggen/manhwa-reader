package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.InkyLogo
import com.spiderbiggen.manga.presentation.ui.main.LocalAppVersion
import kotlinx.collections.immutable.ImmutableList

private const val BAND_ANIMATION_MILLIS = 300
private val formMaxWidth = 400.dp
private val sheetCorner = 28.dp
private val sheetOverlap = 32.dp

/** What the frame of the screen shows around the form. */
@Immutable
internal data class AuthFrame(
    val title: String,
    val subtitle: String,
    val isRegistering: Boolean,
    val isBackEnabled: Boolean,
)

/** The covers, introduction and back button around the form, laid out to suit the window size. */
@Composable
internal fun AuthScaffold(
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    form: @Composable () -> Unit,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Measured without the keyboard, so that opening it never switches the layout.
        BoxWithConstraints {
            val width = maxWidth
            val height = maxHeight
            when (val layout = authLayoutFor(width, height)) {
                AuthLayout.Sheet,
                AuthLayout.TallSheet ->
                    SheetLayout(layout, height, frame, covers, onBackClick, form = form)

                AuthLayout.CenteredPanel ->
                    CenteredPanelLayout(width, frame, covers, onBackClick, form = form)

                AuthLayout.EndCard -> EndCardLayout(width, frame, covers, onBackClick, form = form)
            }
        }
    }
}

/** Scrolls as a whole, so that the covers make way once the keyboard needs the room. */
@Composable
private fun SheetLayout(
    layout: AuthLayout,
    height: Dp,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    form: @Composable () -> Unit,
) {
    val band by
        animateDpAsState(
            targetValue = coverBandHeight(layout, height, frame.isRegistering),
            animationSpec = tween(BAND_ANIMATION_MILLIS),
            label = "coverBand",
        )
    Box(modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
        CoverWall(covers, Modifier.fillMaxWidth().height(band))
        Surface(
            modifier =
                Modifier.padding(top = band - sheetOverlap)
                    .fillMaxWidth()
                    .heightIn(min = height - band + sheetOverlap),
            shape = RoundedCornerShape(topStart = sheetCorner, topEnd = sheetCorner),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier.navigationBarsPadding().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (layout == AuthLayout.TallSheet) {
                    StackedHeader(frame)
                } else {
                    SideBySideHeader(frame, logoSize = 48.dp)
                }
                FormArea(form)
            }
        }
        BackButton(frame.isBackEnabled, onBackClick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CenteredPanelLayout(
    width: Dp,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    form: @Composable () -> Unit,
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
        ) {
            if (!isKeyboardOpen) SideBySideHeader(frame, logoSize = 40.dp)
            FormArea(form)
        }
        BackButton(frame.isBackEnabled, onBackClick)
    }
}

@Composable
private fun EndCardLayout(
    width: Dp,
    frame: AuthFrame,
    covers: ImmutableList<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    form: @Composable () -> Unit,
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
            ) {
                StackedHeader(frame)
                FormArea(form)
            }
        }
        BackButton(frame.isBackEnabled, onBackClick)
    }
}

/** A surface that centers its content in the height, and scrolls it once it no longer fits. */
@Composable
private fun Panel(
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier, shape = shape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
private fun BoxScope.BackButton(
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
private fun SideBySideHeader(frame: AuthFrame, logoSize: Dp, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.widthIn(max = formMaxWidth).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        InkyLogo(Modifier.size(logoSize))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Title(frame.title, style = MaterialTheme.typography.headlineSmallEmphasized)
            Subtitle(frame.subtitle)
        }
    }
}

@Composable
private fun StackedHeader(frame: AuthFrame, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.widthIn(max = formMaxWidth),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        InkyLogo(Modifier.size(64.dp))
        Title(
            frame.title,
            style = MaterialTheme.typography.headlineMediumEmphasized,
            textAlign = TextAlign.Center,
        )
        Subtitle(frame.subtitle, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Title(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        textAlign = textAlign,
        style = style,
    )
}

@Composable
private fun Subtitle(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun FormArea(form: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.widthIn(max = formMaxWidth).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        form()
        Text(
            text = LocalAppVersion.current,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
