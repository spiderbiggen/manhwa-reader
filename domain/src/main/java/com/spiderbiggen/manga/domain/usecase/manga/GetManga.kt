package com.spiderbiggen.manga.domain.usecase.manga

import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.manga.MangaWithFavorite
import kotlinx.coroutines.flow.Flow

fun interface GetManga {
    operator fun invoke(id: SeriesId): Flow<MangaWithFavorite?>
}
