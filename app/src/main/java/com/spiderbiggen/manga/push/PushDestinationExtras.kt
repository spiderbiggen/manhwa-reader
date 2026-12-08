package com.spiderbiggen.manga.push

import android.content.Intent
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.PushDestination

private const val EXTRA_SERIES_ID = "com.spiderbiggen.manga.push.SERIES_ID"
private const val EXTRA_FAVORITES = "com.spiderbiggen.manga.push.FAVORITES"

internal fun Intent.putPushDestination(destination: PushDestination): Intent =
    when (destination) {
        is PushDestination.Series -> putExtra(EXTRA_SERIES_ID, destination.id.value)
        PushDestination.Favorites -> putExtra(EXTRA_FAVORITES, true)
    }

/** Where the notification that opened the app leads, or `null` when it was opened otherwise. */
internal fun Intent.pushDestination(): PushDestination? {
    // Returning to the app from the recent apps delivers the old intent again.
    if (flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return null
    // Any app can start the activity, and the id ends up in the path of a request.
    val seriesId = getStringExtra(EXTRA_SERIES_ID)?.takeIf { id -> id.all { it.isLetterOrDigit() } }
    return when {
        !seriesId.isNullOrEmpty() -> PushDestination.Series(SeriesId(seriesId))
        getBooleanExtra(EXTRA_FAVORITES, false) -> PushDestination.Favorites
        else -> null
    }
}
