package com.spiderbiggen.manga.data.source.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal val Context.appUpdateDataStore by
    preferencesDataStore(
        name = "app-update-preferences",
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    )

/** A newer version than the installed one, as found by the last check. */
data class AvailableUpdate(val version: String, val url: String, val apkUrl: String?)

/** What is remembered between launches about the version of the app. */
data class StoredUpdateState(
    val available: AvailableUpdate? = null,
    /** The version that was installed when [available] was looked up. */
    val checkedFor: String? = null,
    val checkedAt: Instant? = null,
    /** The version the user waved away, which stays hidden until a newer one is released. */
    val dismissedVersion: String? = null,
    /** The installed version when the user last looked at what changed. */
    val lastSeenVersion: String? = null,
)

interface AppUpdateStore {
    val state: Flow<StoredUpdateState>

    suspend fun saveCheck(installed: String, checkedAt: Instant, available: AvailableUpdate?)

    suspend fun dismiss(version: String)

    suspend fun setLastSeen(version: String)
}

private val availableVersion = stringPreferencesKey("available_version")
private val availableUrl = stringPreferencesKey("available_url")
private val availableApkUrl = stringPreferencesKey("available_apk_url")
private val checkedForKey = stringPreferencesKey("checked_for")
private val checkedAtKey = longPreferencesKey("checked_at")
private val dismissedVersion = stringPreferencesKey("dismissed_version")
private val lastSeenVersion = stringPreferencesKey("last_seen_version")

class AppUpdatePreferences(private val dataStore: DataStore<Preferences>) : AppUpdateStore {
    override val state: Flow<StoredUpdateState> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { preferences ->
                val version = preferences[availableVersion]
                val url = preferences[availableUrl]
                StoredUpdateState(
                    available =
                        if (version != null && url != null) {
                            AvailableUpdate(version, url, preferences[availableApkUrl])
                        } else {
                            null
                        },
                    checkedFor = preferences[checkedForKey],
                    checkedAt = preferences[checkedAtKey]?.let(Instant::fromEpochMilliseconds),
                    dismissedVersion = preferences[dismissedVersion],
                    lastSeenVersion = preferences[lastSeenVersion],
                )
            }
            .distinctUntilChanged()

    override suspend fun saveCheck(
        installed: String,
        checkedAt: Instant,
        available: AvailableUpdate?,
    ) {
        val _ = dataStore.edit {
            it[checkedForKey] = installed
            it[checkedAtKey] = checkedAt.toEpochMilliseconds()
            if (available == null) {
                it.remove(availableVersion)
                it.remove(availableUrl)
                it.remove(availableApkUrl)
            } else {
                it[availableVersion] = available.version
                it[availableUrl] = available.url
                if (available.apkUrl == null) {
                    it.remove(availableApkUrl)
                } else {
                    it[availableApkUrl] = available.apkUrl
                }
            }
        }
    }

    override suspend fun dismiss(version: String) {
        val _ = dataStore.edit { it[dismissedVersion] = version }
    }

    override suspend fun setLastSeen(version: String) {
        val _ = dataStore.edit { it[lastSeenVersion] = version }
    }
}
