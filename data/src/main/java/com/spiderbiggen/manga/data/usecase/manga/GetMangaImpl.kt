package com.spiderbiggen.manga.data.usecase.manga

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.id.MangaId
import com.spiderbiggen.manga.domain.model.manga.MangaWithFavorite
import com.spiderbiggen.manga.domain.usecase.manga.GetManga
import kotlinx.coroutines.flow.Flow

class GetMangaImpl(private val seriesRepository: SeriesRepository) : GetManga {
    override fun invoke(id: MangaId): Flow<MangaWithFavorite?> =
        seriesRepository.getSeriesWithFavoriteStatus(id)
}
