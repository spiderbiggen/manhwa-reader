package com.spiderbiggen.manga.data.source.local.room.migration

import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.data.source.remote.model.withoutHyphens
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant

/** The legacy state that could be placed on a series, and the legacy rows it came from. */
data class LegacyResolution(
    val favorites: List<SeriesFavoriteEntity>,
    val reads: List<SeriesReadEntity>,
    val resolvedMangas: List<LegacyMangaId>,
    val resolvedChapters: List<ChapterId>,
)

fun SeriesFavoriteEntity.supersedes(other: SeriesFavoriteEntity) =
    supersedes(updatedAt, isFavorite, other.updatedAt, other.isFavorite)

fun SeriesReadEntity.supersedes(other: SeriesReadEntity) =
    supersedes(updatedAt, isRead, other.updatedAt, other.isRead)

/** The latest change wins, and between changes of the same moment the one that is set. */
private fun supersedes(
    updatedAt: Instant,
    isSet: Boolean,
    otherUpdatedAt: Instant,
    otherIsSet: Boolean,
) = updatedAt > otherUpdatedAt || (updatedAt == otherUpdatedAt && isSet && !otherIsSet)

/**
 * Places state stored per manga and chapter on series. Several entries that are one series end up
 * as one value. A read is placed by its chapter id, or else, for a chapter the server no longer
 * has, by the manga and number it had on this device.
 */
fun resolveLegacyState(
    favorites: List<LegacyFavoriteEntity>,
    reads: List<LegacyReadEntity>,
    ids: LegacyIdsEntity,
): LegacyResolution {
    val seriesOfManga =
        ids.mangas.entries.associate { (manga, series) ->
            manga.withoutHyphens() to series.withoutHyphens()
        }
    val keyOfChapter =
        ids.chapters.associate {
            it.id.withoutHyphens() to
                ChapterKey(
                    seriesId = it.seriesId.withoutHyphens(),
                    index = it.index.toInt(),
                    subIndex = it.subIndex?.toInt() ?: NO_SUB_INDEX,
                )
        }

    val placedFavorites = favorites.mapNotNull { legacy ->
        seriesOfManga[legacy.mangaId.withoutHyphens()]?.let { series -> legacy to series }
    }
    val placedReads = reads.mapNotNull { legacy ->
        val key = keyOfChapter[legacy.chapterId.withoutHyphens()] ?: legacy.localKey(seriesOfManga)
        key?.let { legacy to it }
    }

    return LegacyResolution(
        favorites =
            placedFavorites
                .map { (legacy, series) ->
                    SeriesFavoriteEntity(series, legacy.isFavorite, legacy.updatedAt)
                }
                .winners({ it.seriesId }) { new, old -> new.supersedes(old) },
        reads =
            placedReads
                .map { (legacy, key) -> SeriesReadEntity(key, legacy.isRead, legacy.updatedAt) }
                .winners({ it.key }) { new, old -> new.supersedes(old) },
        resolvedMangas = placedFavorites.map { (legacy, _) -> legacy.mangaId },
        resolvedChapters = placedReads.map { (legacy, _) -> legacy.chapterId },
    )
}

private fun LegacyReadEntity.localKey(seriesOfManga: Map<LegacyMangaId, SeriesId>): ChapterKey? {
    val series = mangaId?.let { seriesOfManga[it.withoutHyphens()] } ?: return null
    return index?.let { ChapterKey(series, it, subIndex ?: NO_SUB_INDEX) }
}

private fun <T, K> List<T>.winners(key: (T) -> K, supersedes: (T, T) -> Boolean): List<T> =
    groupBy(key).values.map { values ->
        values.reduce { winner, next -> if (supersedes(next, winner)) next else winner }
    }
