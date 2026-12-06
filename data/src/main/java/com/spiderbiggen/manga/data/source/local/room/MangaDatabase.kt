package com.spiderbiggen.manga.data.source.local.room

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.spiderbiggen.manga.data.source.local.room.converter.ChapterSourceListConverter
import com.spiderbiggen.manga.data.source.local.room.converter.InstantConverter
import com.spiderbiggen.manga.data.source.local.room.converter.LocalDateConverter
import com.spiderbiggen.manga.data.source.local.room.converter.OffsetDateTimeConverter
import com.spiderbiggen.manga.data.source.local.room.converter.StringListConverter
import com.spiderbiggen.manga.data.source.local.room.dao.LegacyStateDao
import com.spiderbiggen.manga.data.source.local.room.dao.LocalChapterDao
import com.spiderbiggen.manga.data.source.local.room.dao.LocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesFavoriteDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesReadDao
import com.spiderbiggen.manga.data.source.local.room.dao.SeriesSourceDao
import com.spiderbiggen.manga.data.source.local.room.model.chapter.LocalChapterEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.source.local.room.model.series.SeriesChapterSyncEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesReadEntity
import com.spiderbiggen.manga.data.source.local.room.model.state.SeriesSourceEntity

@ColumnTypeConverters(
    ChapterSourceListConverter::class,
    InstantConverter::class,
    LocalDateConverter::class,
    OffsetDateTimeConverter::class,
    StringListConverter::class,
)
@Database(
    entities =
        [
            LocalSeriesEntity::class,
            LocalChapterEntity::class,
            SeriesChapterSyncEntity::class,
            SeriesFavoriteEntity::class,
            SeriesReadEntity::class,
            SeriesSourceEntity::class,
            LegacyFavoriteEntity::class,
            LegacyReadEntity::class,
        ],
    version = 10,
    autoMigrations =
        [
            AutoMigration(from = 6, to = 7),
            AutoMigration(from = 7, to = 8),
            AutoMigration(from = 8, to = 9),
        ],
    exportSchema = true,
)
abstract class MangaDatabase : RoomDatabase() {
    abstract fun localSeriesDao(): LocalSeriesDao

    abstract fun localChapterDao(): LocalChapterDao

    abstract fun seriesFavoriteDao(): SeriesFavoriteDao

    abstract fun seriesReadDao(): SeriesReadDao

    abstract fun seriesSourceDao(): SeriesSourceDao

    abstract fun legacyStateDao(): LegacyStateDao
}

class MangaDatabaseDecorator(private val database: MangaDatabase) {
    fun localSeriesDao() = database.localSeriesDao()

    fun localChapterDao() = database.localChapterDao()

    fun seriesFavoriteDao() = database.seriesFavoriteDao()

    fun seriesReadDao() = database.seriesReadDao()

    fun seriesSourceDao() = database.seriesSourceDao()

    fun legacyStateDao() = database.legacyStateDao()
}
