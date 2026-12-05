package com.spiderbiggen.manga.data.source.local.room.model.chapter

import com.spiderbiggen.manga.domain.model.id.ChapterId
import kotlinx.serialization.Serializable

/** Stored as JSON, so renaming a property needs a migration. */
@Serializable
data class LocalChapterSource(
    val id: ChapterId,
    val source: String,
    val baseUrl: String,
    val images: Int,
)

/** The preferred source of this chapter number, or the default one when it doesn't have it. */
fun LocalChapterEntity.sourceFor(preferred: String?): LocalChapterSource {
    val default = LocalChapterSource(id, source, baseUrl, images)
    if (preferred == null) return default
    return (listOf(default) + alternatives).firstOrNull {
        it.source.equals(preferred, ignoreCase = true)
    } ?: default
}
