package com.spiderbiggen.manga.presentation.ui.profile.auth

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.manga.Manga
import com.spiderbiggen.manga.domain.model.manga.MangaForOverview
import kotlin.time.Instant
import kotlinx.collections.immutable.persistentListOf

internal fun overview(cover: String, updatedAt: Long): MangaForOverview =
    MangaForOverview(
        manga =
            Manga(
                sources = persistentListOf("source"),
                id = SeriesId(cover),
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
