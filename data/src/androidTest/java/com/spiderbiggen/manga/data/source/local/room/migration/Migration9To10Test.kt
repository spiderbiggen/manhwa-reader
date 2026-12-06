package com.spiderbiggen.manga.data.source.local.room.migration

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.spiderbiggen.manga.data.source.local.room.MangaDatabase
import com.spiderbiggen.manga.data.source.local.room.model.chapter.ChapterKey
import com.spiderbiggen.manga.data.source.local.room.model.chapter.NO_SUB_INDEX
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyFavoriteEntity
import com.spiderbiggen.manga.data.source.local.room.model.legacy.LegacyReadEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyChapterEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyIdsEntity
import com.spiderbiggen.manga.data.source.remote.model.LegacyMangaId
import com.spiderbiggen.manga.domain.model.id.ChapterId
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val NAME = "migration-test"
private const val OLD = "2026-01-01T00:00:00Z"
private const val NEW = "2026-02-01T00:00:00Z"

@RunWith(AndroidJUnit4::class)
class Migration9To10Test {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val file = instrumentation.targetContext.getDatabasePath(NAME)

    @get:Rule
    val helper =
        MigrationTestHelper(
            instrumentation = instrumentation,
            file = file.also { instrumentation.targetContext.deleteDatabase(NAME) },
            driver = AndroidSQLiteDriver(),
            databaseClass = MangaDatabase::class,
            databaseFactory = {
                Room.inMemoryDatabaseBuilder(
                        ApplicationProvider.getApplicationContext(),
                        MangaDatabase::class.java,
                    )
                    .build()
            },
        )

    @Test
    fun given_a_version_9_database_when_migrating_then_all_state_is_set_aside() = runBlocking {
        helper.createDatabase(9).use { it.insertVersion9() }

        helper.runMigrationsAndValidate(10, listOf(Migration9To10)).close()

        val database = open()
        val legacy = database.legacyStateDao()
        assertEquals(
            listOf(
                LegacyFavoriteEntity(LegacyMangaId("first"), true, Instant.parse(OLD)),
                LegacyFavoriteEntity(LegacyMangaId("second"), false, Instant.parse(NEW)),
            ),
            legacy.getFavorites().sortedBy { it.mangaId.value },
        )
        assertEquals(
            listOf(
                LegacyReadEntity(
                    ChapterId("first-1"),
                    LegacyMangaId("first"),
                    1,
                    null,
                    true,
                    Instant.parse(OLD),
                ),
                LegacyReadEntity(
                    ChapterId("not-stored"),
                    null,
                    null,
                    null,
                    true,
                    Instant.parse(NEW),
                ),
                LegacyReadEntity(
                    ChapterId("second-1"),
                    LegacyMangaId("second"),
                    1,
                    5,
                    false,
                    Instant.parse(NEW),
                ),
            ),
            legacy.getReads().sortedBy { it.chapterId.value },
        )
        database.close()
    }

    @Test
    fun given_migrated_state_when_placing_it_then_series_have_it_and_unknown_rows_stay() =
        runBlocking {
            helper.createDatabase(9).use { it.insertVersion9() }
            helper.runMigrationsAndValidate(10, listOf(Migration9To10)).close()
            val database = open()
            val legacy = database.legacyStateDao()
            val series = SeriesId("series")
            val ids =
                LegacyIdsEntity(
                    mangas =
                        mapOf(LegacyMangaId("first") to series, LegacyMangaId("second") to series),
                    chapters = listOf(LegacyChapterEntity(ChapterId("first-1"), series, 1u, null)),
                )

            legacy.apply(resolveLegacyState(legacy.getFavorites(), legacy.getReads(), ids))

            assertEquals(false, database.seriesFavoriteDao().isFavorite(series))
            assertEquals(
                setOf(ChapterKey(series, 1, NO_SUB_INDEX), ChapterKey(series, 1, 5)),
                database.seriesReadDao().getUnsynced().map { it.key }.toSet(),
            )
            assertTrue(legacy.getFavorites().isEmpty())
            assertEquals(listOf(ChapterId("not-stored")), legacy.getReads().map { it.chapterId })
            database.close()
        }

    private fun open() =
        Room.databaseBuilder(
                ApplicationProvider.getApplicationContext(),
                MangaDatabase::class.java,
                NAME,
            )
            .addMigrations(Migration9To10)
            .build()

    private fun SQLiteConnection.insertVersion9() {
        listOf("first", "second").forEach {
            execSQL(
                "INSERT INTO manga (id, source, title, cover, description, status, updated_at) " +
                    "VALUES ('$it', 'source', 'Title', '', '', 'Ongoing', '$OLD')"
            )
        }
        execSQL(
            "INSERT INTO chapter (id, manga_id, index_num, sub_index, updated_at) " +
                "VALUES ('first-1', 'first', 1, NULL, '$OLD'), " +
                "('second-1', 'second', 1, 5, '$OLD')"
        )
        execSQL(
            "INSERT INTO manga_favorite_status (id, is_favorite, updated_at) " +
                "VALUES ('first', 1, '$OLD'), ('second', 0, '$NEW')"
        )
        execSQL(
            "INSERT INTO chapter_read_status (id, is_read, updated_at) " +
                "VALUES ('first-1', 1, '$OLD'), ('second-1', 0, '$NEW'), ('not-stored', 1, '$NEW')"
        )
    }
}
