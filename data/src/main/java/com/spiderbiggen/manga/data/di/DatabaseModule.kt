package com.spiderbiggen.manga.data.di

import android.content.Context
import androidx.room3.Room
import com.spiderbiggen.manga.data.source.local.room.MangaDatabase
import com.spiderbiggen.manga.data.source.local.room.MangaDatabaseDecorator
import com.spiderbiggen.manga.data.source.local.room.migration.Migration10To11
import com.spiderbiggen.manga.data.source.local.room.migration.Migration9To10
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single { androidContext().getSharedPreferences("manga", Context.MODE_PRIVATE) }

    single {
        MangaDatabaseDecorator(
            Room.databaseBuilder(androidContext(), MangaDatabase::class.java, "manga")
                .addMigrations(Migration9To10, Migration10To11)
                // Only versions from before there were migrations may lose their data.
                .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1, 2, 3, 4, 5)
                .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                .build()
        )
    }

    single { get<MangaDatabaseDecorator>().localSeriesDao() }
    single { get<MangaDatabaseDecorator>().localChapterDao() }
    single { get<MangaDatabaseDecorator>().seriesFavoriteDao() }
    single { get<MangaDatabaseDecorator>().seriesReadDao() }
    single { get<MangaDatabaseDecorator>().seriesSourceDao() }
    single { get<MangaDatabaseDecorator>().legacyStateDao() }
}
