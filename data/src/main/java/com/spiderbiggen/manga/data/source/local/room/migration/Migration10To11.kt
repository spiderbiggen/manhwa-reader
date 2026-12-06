package com.spiderbiggen.manga.data.source.local.room.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Adds the signals of the home screen to series. Series are fetched by their latest update, so the
 * rows that are stored would never receive them. Setting their update time back to the start makes
 * the next fetch ask for every series again, which replaces the rows without losing the chapters or
 * the state of the reader.
 */
object Migration10To11 : Migration(10, 11) {
    override suspend fun migrate(connection: SQLiteConnection) {
        statements.forEach { connection.execSQL(it) }
    }

    private val statements =
        listOf(
            "ALTER TABLE `series` ADD COLUMN `genres` TEXT NOT NULL DEFAULT '[]'",
            "ALTER TABLE `series` ADD COLUMN `rating` REAL DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `recommendations` TEXT NOT NULL DEFAULT '[]'",
            "ALTER TABLE `series` ADD COLUMN `latest_chapter_index` INTEGER DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `latest_chapter_sub_index` INTEGER DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `first_release_date` TEXT DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `latest_release_date` TEXT DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `hiatus_from` TEXT DEFAULT NULL",
            "ALTER TABLE `series` ADD COLUMN `returned_at` TEXT DEFAULT NULL",
            "UPDATE `series` SET `updated_at` = '1970-01-01T00:00:00Z'",
        )
}
