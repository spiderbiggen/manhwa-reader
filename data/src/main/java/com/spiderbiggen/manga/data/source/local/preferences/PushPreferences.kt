package com.spiderbiggen.manga.data.source.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.push.SchedulePushRegistration
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal val Context.pushDataStore by
    preferencesDataStore(
        name = "push-preferences",
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    )

private val notificationsEnabled = booleanPreferencesKey("notifications_enabled")
private val notificationPermissionRefused = booleanPreferencesKey("permission_refused")

/** Kept apart from the session, so that signing out does not forget the choice. */
class PushPreferences(
    private val dataStore: DataStore<Preferences>,
    private val scheduleRegistration: SchedulePushRegistration,
) : PushNotificationSettings {
    override val enabled: Flow<Boolean> = read(notificationsEnabled, default = true)

    override val permissionRefused: Flow<Boolean> =
        read(notificationPermissionRefused, default = false)

    override suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit> = either {
        val _ = appError { dataStore.edit { it[notificationsEnabled] = enabled } }
        scheduleRegistration()
    }

    override suspend fun setPermissionRefused(): Either<AppError, Unit> = either {
        val _ = appError { dataStore.edit { it[notificationPermissionRefused] = true } }
    }

    private fun read(key: Preferences.Key<Boolean>, default: Boolean): Flow<Boolean> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[key] ?: default }
            .distinctUntilChanged()
}
