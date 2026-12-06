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
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val NAME = "migration-test-10-11"
private const val UPDATED = "2026-12-01T00:00:00Z"

@RunWith(AndroidJUnit4::class)
class Migration10To11Test {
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
    fun given_stored_series_when_migrating_then_they_stay_without_signals_and_are_fetched_again() =
        runBlocking {
            helper.createDatabase(10).use { it.insertSeries() }

            helper.runMigrationsAndValidate(11, listOf(Migration10To11)).close()

            val database =
                Room.databaseBuilder(
                        ApplicationProvider.getApplicationContext(),
                        MangaDatabase::class.java,
                        NAME,
                    )
                    .addMigrations(Migration10To11)
                    .build()
            val dao = database.localSeriesDao()
            val stored = dao.getAllNotDropped().first().single().series
            assertEquals(SeriesId("series"), stored.id)
            assertEquals(emptyList<String>(), stored.genres)
            assertNull(stored.rating)
            assertNull(stored.returnedAt)
            assertEquals(Instant.parse("1970-01-01T00:00:00Z"), dao.getLastUpdatedAt())
            database.close()
        }

    private fun SQLiteConnection.insertSeries() {
        execSQL(
            "INSERT INTO series (id, title, cover, description, status, sources, updated_at) " +
                "VALUES ('series', 'Title', '', '', 'Ongoing', '[]', '$UPDATED')"
        )
    }
}
