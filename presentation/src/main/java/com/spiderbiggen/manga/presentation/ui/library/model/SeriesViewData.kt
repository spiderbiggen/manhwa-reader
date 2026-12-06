package com.spiderbiggen.manga.presentation.ui.library.model

import androidx.annotation.FloatRange
import androidx.compose.runtime.Immutable
import androidx.compose.ui.util.fastCoerceIn
import com.spiderbiggen.manga.domain.model.id.SeriesId

@Immutable
data class SeriesViewData(
    val id: SeriesId,
    val source: String,
    val title: String,
    val status: String,
    val coverImage: String,
    val updatedAt: String?,
    val isFavorite: Boolean,
    val isRead: Boolean,
    val readChapterCount: Int = 0,
    val totalChapterCount: Int = 0,
    val dominantColor: Int?,
) {
    val readProgress: Float
        @FloatRange(0.0, 1.0)
        get() =
            if (totalChapterCount == 0) 0f
            else (readChapterCount.toFloat() / totalChapterCount).fastCoerceIn(0f, 1f)

    val unreadChapterCount: Int
        get() = (totalChapterCount - readChapterCount).coerceAtLeast(0)

    /** The unread count shown at the end of the progress bar, or null while the dot is enough. */
    val unreadBadge: String?
        get() =
            when {
                unreadChapterCount < MIN_BADGE_UNREAD -> null
                unreadChapterCount > MAX_BADGE_UNREAD -> "$MAX_BADGE_UNREAD+"
                else -> "+$unreadChapterCount"
            }

    private companion object {
        const val MIN_BADGE_UNREAD = 2
        const val MAX_BADGE_UNREAD = 99
    }
}
