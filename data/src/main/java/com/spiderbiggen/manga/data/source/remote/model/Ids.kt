package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId

/** Ids are stored without hyphens, but some responses of the server have them. */
fun SeriesId.withoutHyphens() = SeriesId(value.replace("-", ""))

fun LegacyMangaId.withoutHyphens() = LegacyMangaId(value.replace("-", ""))

fun ChapterId.withoutHyphens() = ChapterId(value.replace("-", ""))
