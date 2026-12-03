package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.id.MangaId
import com.spiderbiggen.manga.domain.model.manga.Manga
import com.spiderbiggen.manga.domain.model.manga.MangaForOverview
import kotlin.time.Instant

internal fun overview(cover: String, updatedAt: Long): MangaForOverview =
    MangaForOverview(
        manga =
            Manga(
                source = "source",
                id = MangaId(cover),
                title = cover,
                coverImage = cover,
                dominantColor = null,
                description = null,
                status = "status",
                updatedAt = Instant.fromEpochSeconds(updatedAt),
            ),
        isFavorite = false,
        isRead = false,
        lastChapterId = null,
        readChapterCount = 0,
        totalChapterCount = 0,
    )
