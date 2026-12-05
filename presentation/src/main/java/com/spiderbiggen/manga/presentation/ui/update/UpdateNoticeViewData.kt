package com.spiderbiggen.manga.presentation.ui.update

import androidx.compose.runtime.Immutable
import com.spiderbiggen.manga.domain.model.release.UpdateNotice

/** What the app tells the user about its own version. */
@Immutable
sealed interface UpdateNoticeViewData {
    val version: String

    /** A newer [version] can be downloaded from [downloadUrl]. */
    data class Available(override val version: String, val downloadUrl: String) :
        UpdateNoticeViewData

    /** The app was updated to [version] since the user last looked at the changelog. */
    data class Updated(override val version: String) : UpdateNoticeViewData
}

internal fun UpdateNotice.toViewData(): UpdateNoticeViewData =
    when (this) {
        is UpdateNotice.Available ->
            UpdateNoticeViewData.Available(version = version, downloadUrl = apkUrl ?: url)
        is UpdateNotice.Updated -> UpdateNoticeViewData.Updated(version = version)
    }
