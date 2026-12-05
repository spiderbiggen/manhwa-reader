package com.spiderbiggen.manga.data.usecase.release

import com.spiderbiggen.manga.data.source.remote.model.AppReleaseEntity
import com.spiderbiggen.manga.data.source.remote.model.AppReleasesEntity
import com.spiderbiggen.manga.data.source.remote.model.ReleaseChangeEntity
import com.spiderbiggen.manga.domain.model.release.AppRelease
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import com.spiderbiggen.manga.domain.model.release.ReleaseChange

internal fun AppReleasesEntity.toDomain(): AppReleases =
    AppReleases(
        latest = latest?.toDomain(),
        updateAvailable = updateAvailable,
        releases = releases.map { it.toDomain() },
    )

internal fun AppReleaseEntity.toDomain(): AppRelease =
    AppRelease(
        version = version,
        publishedAt = publishedAt,
        url = url,
        apkUrl = apkUrl,
        // A kind from a newer server is left out, instead of failing the whole changelog.
        changes = changes.mapNotNull { it.toDomain() },
    )

private fun ReleaseChangeEntity.toDomain(): ReleaseChange? {
    val kind =
        when (kind) {
            "feature" -> ChangeKind.Feature
            "fix" -> ChangeKind.Fix
            "performance" -> ChangeKind.Performance
            else -> return null
        }
    return ReleaseChange(kind, summary)
}
