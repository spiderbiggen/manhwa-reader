package com.spiderbiggen.manga.data.source.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.series.SeriesFilter
import com.spiderbiggen.manga.domain.usecase.series.SeriesFilterSettings
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal val Context.seriesListDataStore by
    preferencesDataStore(
        name = "manga-list-preferences",
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    )

private val activeFilters = stringSetPreferencesKey("active_filters")

/** Stored under names of their own, so that renaming a filter doesn't forget it. */
private val SeriesFilter.key: String
    get() =
        when (this) {
            SeriesFilter.Unread -> "unread"
            SeriesFilter.Favorites -> "favorites"
        }

class SeriesFilterPreferences(private val dataStore: DataStore<Preferences>) :
    SeriesFilterSettings {
    override val active: Flow<Set<SeriesFilter>> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { preferences ->
                val keys = preferences[activeFilters].orEmpty()
                SeriesFilter.entries.filterTo(mutableSetOf()) { it.key in keys }
            }
            .distinctUntilChanged()

    override suspend fun set(filter: SeriesFilter, enabled: Boolean): Either<AppError, Unit> =
        update { keys ->
            if (enabled) keys + filter.key else keys - filter.key
        }

    override suspend fun clear(): Either<AppError, Unit> = update { emptySet() }

    private suspend fun update(change: (Set<String>) -> Set<String>): Either<AppError, Unit> =
        either {
            val _ = appError {
                dataStore.edit { it[activeFilters] = change(it[activeFilters].orEmpty()) }
            }
        }
}
