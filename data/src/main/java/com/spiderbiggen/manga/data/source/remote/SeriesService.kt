package com.spiderbiggen.manga.data.source.remote

import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.SeriesEntity
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

interface SeriesService {
    suspend fun getAllSeries(since: Instant?, skipCache: Boolean = false): List<SeriesEntity>

    suspend fun getSeriesChapters(
        id: SeriesId,
        since: Instant?,
        skipCache: Boolean = false,
    ): List<SeriesChapterEntity>

    /** Maps the ids of API v1 to series, for the state that was stored under them. */
    suspend fun getLegacyIds(): LegacyIdsEntity
}
