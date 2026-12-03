package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlin.math.ceil

internal enum class AuthLayout {
    /** A band of covers above a sheet with the form, for narrow windows. */
    Sheet,

    /** The same, with room to center the introduction above the form. */
    TallSheet,

    /** A panel down the middle of the covers, for short and wide windows. */
    CenteredPanel,

    /** A card in the end half of the covers, clear of the hinge on a foldable. */
    EndCard,
}

private val mediumWidth = 600.dp
private val expandedWidth = 840.dp
private val mediumHeight = 480.dp

internal fun authLayoutFor(width: Dp, height: Dp): AuthLayout =
    when {
        width < mediumWidth -> AuthLayout.Sheet
        height < mediumHeight -> AuthLayout.CenteredPanel
        width >= expandedWidth -> AuthLayout.EndCard
        else -> AuthLayout.TallSheet
    }

private val signInBandHeight = 360.dp
private val registrationBandHeight = 232.dp
private val tallBandHeight = 520.dp
private const val MAX_BAND_FRACTION = 0.4f

/** How much of a sheet layout shows covers. Registration needs more of the height for its form. */
internal fun coverBandHeight(layout: AuthLayout, height: Dp, isRegistering: Boolean): Dp {
    val preferred =
        when {
            layout == AuthLayout.TallSheet -> tallBandHeight
            isRegistering -> registrationBandHeight
            else -> signInBandHeight
        }
    return min(preferred, height * MAX_BAND_FRACTION)
}

private val panelMaxWidth = 480.dp
private val panelSideRoom = 144.dp

/** The panel leaves room beside it for the back button. */
internal fun centeredPanelWidth(width: Dp): Dp = min(panelMaxWidth, width - panelSideRoom)

@Immutable internal data class CardPlacement(val width: Dp, val margin: Dp)

private val cardMinMargin = 16.dp
private val cardMaxMargin = 64.dp

/** Places the card within the end half of the window. */
internal fun endCardPlacement(width: Dp): CardPlacement {
    val half = width / 2
    val cardWidth = min(panelMaxWidth, half - cardMinMargin * 2)
    return CardPlacement(
        width = cardWidth,
        margin = ((half - cardWidth) / 2).coerceIn(cardMinMargin, cardMaxMargin),
    )
}

@Immutable internal data class CoverWallGrid(val columns: Int, val rows: Int)

private val targetTileWidth = 160.dp
private const val MIN_COLUMNS = 3
private const val MAX_COLUMNS = 10

/** Width over height of a cover. */
internal const val COVER_ASPECT_RATIO = 2f / 3f

/** Enough columns and rows of covers to fill an area, including the staggered columns. */
internal fun coverWallGrid(width: Dp, height: Dp): CoverWallGrid {
    val columns = (width / targetTileWidth).toInt().coerceIn(MIN_COLUMNS, MAX_COLUMNS)
    val tileHeight = width / columns / COVER_ASPECT_RATIO
    // One row extra, for the columns that are shifted up.
    val rows = ceil(height / tileHeight).toInt() + 1
    return CoverWallGrid(columns, rows)
}
