package com.spiderbiggen.manga.data.source.local.room.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Moves the database from manga to series. Which series a manga is, only the server knows, so
 * favorites and reads are set aside as legacy state to be placed once it can be asked. Manga and
 * chapters are a copy of what the server has and are fetched again.
 */
object Migration9To10 : Migration(9, 10) {
    override suspend fun migrate(connection: SQLiteConnection) {
        statements.forEach { connection.execSQL(it) }
    }

    private val statements =
        listOf(
            // Set the state aside, while the chapters still tell their numbers.
            """
            CREATE TABLE IF NOT EXISTS `legacy_favorite` (`manga_id` TEXT NOT NULL,
            `is_favorite` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, PRIMARY
            KEY(`manga_id`))
            """,
            """
            CREATE TABLE IF NOT EXISTS `legacy_read` (`chapter_id` TEXT NOT NULL, `manga_id`
            TEXT, `index_num` INTEGER, `sub_index` INTEGER, `is_read` INTEGER NOT NULL,
            `updated_at` TEXT NOT NULL, PRIMARY KEY(`chapter_id`))
            """,
            """
            INSERT INTO legacy_favorite (manga_id, is_favorite, updated_at)
            SELECT id, is_favorite, updated_at FROM manga_favorite_status
            """,
            """
            INSERT INTO legacy_read (chapter_id, manga_id, index_num, sub_index, is_read, updated_at)
            SELECT r.id, c.manga_id, c.index_num, c.sub_index, r.is_read, r.updated_at
            FROM chapter_read_status r LEFT JOIN chapter c ON c.id = r.id
            """,
            "DROP TABLE chapter",
            "DROP TABLE manga",
            "DROP TABLE manga_favorite_status",
            "DROP TABLE chapter_read_status",
            // The tables of series, as in the exported schema.
            """
            CREATE TABLE IF NOT EXISTS `series` (`id` TEXT NOT NULL, `title` TEXT NOT NULL,
            `cover` TEXT NOT NULL, `dominant_color` INTEGER DEFAULT NULL, `description` TEXT
            NOT NULL, `status` TEXT NOT NULL, `sources` TEXT NOT NULL, `updated_at` TEXT NOT
            NULL, `last_chapter_updated_at` TEXT DEFAULT NULL, PRIMARY KEY(`id`))
            """,
            "CREATE INDEX IF NOT EXISTS `index_series_updated_at` ON `series` (`updated_at`)",
            """
            CREATE TABLE IF NOT EXISTS `chapter` (`id` TEXT NOT NULL, `source` TEXT NOT
            NULL, `base_url` TEXT NOT NULL, `images` INTEGER NOT NULL, `title` TEXT, `date`
            TEXT, `updated_at` TEXT NOT NULL, `alternatives` TEXT NOT NULL, `series_id` TEXT
            NOT NULL, `index_num` INTEGER NOT NULL, `sub_index` INTEGER NOT NULL, PRIMARY
            KEY(`series_id`, `index_num`, `sub_index`))
            """,
            "CREATE INDEX IF NOT EXISTS `index_chapter_id` ON `chapter` (`id`)",
            """
            CREATE TABLE IF NOT EXISTS `series_chapter_sync` (`series_id` TEXT NOT NULL,
            `last_chapter_updated_at` TEXT NOT NULL, PRIMARY KEY(`series_id`))
            """,
            """
            CREATE TABLE IF NOT EXISTS `series_favorite` (`series_id` TEXT NOT NULL,
            `is_favorite` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `needs_sync` INTEGER
            NOT NULL, PRIMARY KEY(`series_id`))
            """,
            """
            CREATE TABLE IF NOT EXISTS `series_read` (`is_read` INTEGER NOT NULL,
            `updated_at` TEXT NOT NULL, `needs_sync` INTEGER NOT NULL, `series_id` TEXT NOT
            NULL, `index_num` INTEGER NOT NULL, `sub_index` INTEGER NOT NULL, PRIMARY
            KEY(`series_id`, `index_num`, `sub_index`))
            """,
            """
            CREATE TABLE IF NOT EXISTS `series_source` (`series_id` TEXT NOT NULL, `source`
            TEXT, `updated_at` TEXT NOT NULL, `needs_sync` INTEGER NOT NULL, PRIMARY
            KEY(`series_id`))
            """,
        )
}
