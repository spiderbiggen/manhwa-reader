package com.spiderbiggen.manga.data.source.local.room

import com.spiderbiggen.manga.data.source.local.room.dao.LegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.dao.LocalChapterDao
import com.spiderbiggen.manga.data.source.local.room.dao.LocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterForOverview
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesForOverviewEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesWithFavoriteStatus
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeSeriesFavoriteDao(vararg initial: SeriesFavoriteEntity) : SeriesFavoriteDao {
    val rows = initial.associateBy { it.seriesId }.toMutableMap()

    override suspend fun insert(values: List<SeriesFavoriteEntity>) {
        values.forEach { rows[it.seriesId] = it }
    }

    override suspend fun getAll() = rows.values.toList()

    override suspend fun getUnsynced() = rows.values.filter { it.needsSync }

    override suspend fun find(seriesId: SeriesId) = rows[seriesId]

    override suspend fun isFavorite(seriesId: SeriesId) = rows[seriesId]?.isFavorite

    override fun isFavoriteFlow(seriesId: SeriesId): Flow<Boolean?> =
        flowOf(rows[seriesId]?.isFavorite)
}

class FakeSeriesReadDao(vararg initial: SeriesReadEntity) : SeriesReadDao {
    val rows = initial.associateBy { it.key }.toMutableMap()

    override suspend fun insert(values: List<SeriesReadEntity>) {
        values.forEach { rows[it.key] = it }
    }

    override suspend fun getAll() = rows.values.toList()

    override suspend fun getUnsynced() = rows.values.filter { it.needsSync }

    override suspend fun find(seriesId: SeriesId, index: Int, subIndex: Int) =
        rows[ChapterKey(seriesId, index, subIndex)]

    override fun isReadFlow(id: ChapterId): Flow<Boolean?> = flowOf(null)
}

class FakeSeriesSourceDao(vararg initial: SeriesSourceEntity) : SeriesSourceDao {
    val rows = initial.associateBy { it.seriesId }.toMutableMap()

    override suspend fun insert(values: List<SeriesSourceEntity>) {
        values.forEach { rows[it.seriesId] = it }
    }

    override suspend fun getAll() = rows.values.toList()

    override suspend fun getUnsynced() = rows.values.filter { it.needsSync }

    override suspend fun find(seriesId: SeriesId) = rows[seriesId]
}

class FakeLegacyStateDao(
    favorites: List<LegacyFavoriteEntity> = emptyList(),
    reads: List<LegacyReadEntity> = emptyList(),
    val seriesFavorites: FakeSeriesFavoriteDao = FakeSeriesFavoriteDao(),
    val seriesReads: FakeSeriesReadDao = FakeSeriesReadDao(),
) : LegacyStateDao {
    val legacyFavorites = favorites.toMutableList()
    val legacyReads = reads.toMutableList()

    override suspend fun getFavorites() = legacyFavorites.toList()

    override suspend fun getReads() = legacyReads.toList()

    override suspend fun deleteFavorite(mangaId: LegacyMangaId) {
        val _ = legacyFavorites.removeAll { it.mangaId == mangaId }
    }

    override suspend fun deleteRead(chapterId: ChapterId) {
        val _ = legacyReads.removeAll { it.chapterId == chapterId }
    }

    override suspend fun findSeriesFavorite(seriesId: SeriesId) = seriesFavorites.find(seriesId)

    override suspend fun findSeriesRead(seriesId: SeriesId, index: Int, subIndex: Int) =
        seriesReads.find(seriesId, index, subIndex)

    override suspend fun insertSeriesFavorite(favorite: SeriesFavoriteEntity) =
        seriesFavorites.insert(listOf(favorite))

    override suspend fun insertSeriesRead(read: SeriesReadEntity) = seriesReads.insert(listOf(read))
}

class FakeLocalSeriesDao : LocalSeriesDao {
    val rows = mutableMapOf<SeriesId, LocalSeriesEntity>()
    val synced = mutableMapOf<SeriesId, Instant>()
    var outOfDate = emptyList<SeriesId>()

    override suspend fun insert(series: List<LocalSeriesEntity>) {
        series.forEach { rows[it.id] = it }
    }

    override fun getWithFavorite(id: SeriesId) =
        flowOf(rows[id]?.let { LocalSeriesWithFavoriteStatus(it, false) })

    override fun getAllNotDropped() =
        flowOf(rows.values.map { LocalSeriesForOverviewEntity(it, false, false, null, 0, 0) })

    override suspend fun getForUpdate() = outOfDate

    override suspend fun getLastUpdatedAt() = rows.values.maxOfOrNull { it.updatedAt }

    override suspend fun getLastChapterUpdatedAt(id: SeriesId) = rows[id]?.lastChapterUpdatedAt

    override suspend fun markChaptersSynced(sync: SeriesChapterSyncEntity) {
        synced[sync.seriesId] = sync.lastChapterUpdatedAt
    }
}

/** Orders chapters by their number only, the queries themselves are tested on a device. */
class FakeLocalChapterDao : LocalChapterDao {
    val rows = mutableMapOf<ChapterKey, LocalChapterEntity>()

    override suspend fun insert(chapters: List<LocalChapterEntity>) {
        chapters.forEach { rows[it.key] = it }
    }

    override suspend fun deleteForSeries(seriesId: SeriesId) {
        rows.keys.filter { it.seriesId == seriesId }.forEach(rows::remove)
    }

    override suspend fun get(id: ChapterId) = rows.values.firstOrNull { it.id == id }

    override suspend fun getLastUpdatedAtBySeriesId(seriesId: SeriesId) =
        rows.values.filter { it.key.seriesId == seriesId }.maxOfOrNull { it.updatedAt }

    override fun getFlowForSeriesOverview(seriesId: SeriesId) =
        flowOf(
            rows.values
                .filter { it.key.seriesId == seriesId }
                .map { LocalChapterForOverview(it, false) }
        )

    override fun getFlowForChapterOverview(id: ChapterId) =
        flowOf(rows.values.firstOrNull { it.id == id }?.let { LocalChapterForOverview(it, false) })

    override suspend fun getPreviousChapterKeys(id: ChapterId) = before(id).map { it.key }

    override suspend fun getPrevChapterId(id: ChapterId) =
        before(id).maxByOrNull { it.key.index }?.id

    override suspend fun getNextChapterId(id: ChapterId): ChapterId? {
        val index = get(id)?.key?.index ?: return null
        return rows.values.filter { it.key.index > index }.minByOrNull { it.key.index }?.id
    }

    private suspend fun before(id: ChapterId): List<LocalChapterEntity> {
        val index = get(id)?.key?.index ?: return emptyList()
        return rows.values.filter { it.key.index < index }
    }
}
