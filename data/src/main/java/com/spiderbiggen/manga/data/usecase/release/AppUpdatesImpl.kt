package com.spiderbiggen.manga.data.usecase.release

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.preferences.AppUpdateStore
import com.spiderbiggen.manga.data.source.local.preferences.AvailableUpdate
import com.spiderbiggen.manga.data.source.local.preferences.StoredUpdateState
import com.spiderbiggen.manga.data.source.remote.AppReleaseService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.UpdateNotice
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** How long a check is trusted, so opening the app often doesn't ask the server every time. */
private val CHECK_INTERVAL = 6.hours

class AppUpdatesImpl(
    private val service: AppReleaseService,
    private val store: AppUpdateStore,
    private val installedVersion: String,
    private val clock: Clock = Clock.System,
) : AppUpdates {

    override val notice: Flow<UpdateNotice?> = store.state.map { it.toNotice(installedVersion) }

    override suspend fun check(): Either<AppError, Unit> = either {
        val stored = appError { store.state.first() }
        // The first launch has nothing to compare with, so it is not an update.
        if (stored.lastSeenVersion == null) appError { store.setLastSeen(installedVersion) }

        val now = clock.now()
        val checkedAt = stored.checkedAt
        val isRecent =
            stored.checkedFor == installedVersion &&
                checkedAt != null &&
                now - checkedAt < CHECK_INTERVAL
        if (isRecent) return@either

        val releases = appError { service.getReleases(installedVersion) }
        val latest = releases.latest
        val available =
            if (releases.updateAvailable && latest != null) {
                AvailableUpdate(latest.version, latest.url, latest.apkUrl)
            } else {
                null
            }
        appError { store.saveCheck(installedVersion, now, available) }
    }

    override suspend fun dismiss(): Either<AppError, Unit> = either {
        val available = appError { store.state.first() }.available
        if (available != null) appError { store.dismiss(available.version) }
    }

    override suspend fun acknowledge(): Either<AppError, Unit> = either {
        appError { store.setLastSeen(installedVersion) }
    }
}

/** What to tell the user, given what is remembered and the installed version. */
internal fun StoredUpdateState.toNotice(installed: String): UpdateNotice? {
    // An answer found by an older installation says nothing about this one.
    val update = available?.takeIf { checkedFor == installed }
    val seen = lastSeenVersion
    return when {
        update != null && update.version != installed && update.version != dismissedVersion ->
            UpdateNotice.Available(update.version, update.url, update.apkUrl)
        seen != null && seen != installed -> UpdateNotice.Updated(installed)
        else -> null
    }
}
