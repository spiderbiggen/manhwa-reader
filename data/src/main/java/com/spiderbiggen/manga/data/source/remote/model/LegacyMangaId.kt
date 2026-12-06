package com.spiderbiggen.manga.data.source.remote.model

import kotlinx.serialization.Serializable

/** The id a manga had before series replaced them, which only legacy state is still keyed by. */
@JvmInline @Serializable value class LegacyMangaId(val value: String)
