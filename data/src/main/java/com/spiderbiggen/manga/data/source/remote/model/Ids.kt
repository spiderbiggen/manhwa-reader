package com.spiderbiggen.manga.data.source.remote.model

import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.MangaId

/** Ids are stored without hyphens, but some responses of the server have them. */
fun MangaId.withoutHyphens() = MangaId(value.replace("-", ""))

fun ChapterId.withoutHyphens() = ChapterId(value.replace("-", ""))
