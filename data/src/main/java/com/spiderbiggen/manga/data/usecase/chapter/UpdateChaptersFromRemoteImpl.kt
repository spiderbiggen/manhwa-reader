package com.spiderbiggen.manga.data.usecase.chapter

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.ChapterRepository
import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeriesChapters
import com.spiderbiggen.manga.data.usecase.chapter.mapper.ToLocalChapter
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote

class UpdateChaptersFromRemoteImpl(
    private val getRemoteChapters: GetRemoteSeriesChapters,
    private val seriesRepository: SeriesRepository,
    private val chapterRepository: ChapterRepository,
    private val toLocal: ToLocalChapter,
) : UpdateChaptersFromRemote {
    override suspend operator fun invoke(
        seriesId: SeriesId,
        skipCache: Boolean,
    ): Either<AppError, Unit> = either {
        // Read before asking, so that a change made in the meantime is fetched again.
        val lastChange = seriesRepository.getLastChapterUpdatedAt(seriesId).getOrElse { null }
        // Skipping the cache asks for everything, which also drops chapters that are gone.
        val since =
            if (skipCache) null
            else chapterRepository.getLastUpdatedAtBySeriesId(seriesId).getOrElse { null }
        val chapters = toLocal(seriesId, getRemoteChapters(seriesId, since, skipCache).bind())
        if (since == null) {
            chapterRepository.replace(seriesId, chapters).bind()
        } else {
            chapterRepository.insert(chapters).bind()
        }
        if (skipCache && lastChange != null) {
            seriesRepository.markChaptersSynced(seriesId, lastChange).bind()
        }
    }
}
