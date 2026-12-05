package com.spiderbiggen.manga.domain.model.release

import kotlin.time.Instant

/** What a change did, as far as a reader of the changelog is concerned. */
enum class ChangeKind {
    Feature,
    Fix,
    Performance,
}

/** One line of a changelog. */
data class ReleaseChange(val kind: ChangeKind, val summary: String)

/** A published release of the app. */
data class AppRelease(
    val version: String,
    val publishedAt: Instant,
    /** The page of the release. */
    val url: String,
    /** The installable package, when the release has one. */
    val apkUrl: String?,
    val changes: List<ReleaseChange>,
)

/** The releases of the app, as seen from the installed version. */
data class AppReleases(
    /** The newest release this installation may update to, if there is any. */
    val latest: AppRelease?,
    /** Whether [latest] is newer than the installed version. */
    val updateAvailable: Boolean,
    /** The releases with something to tell, newest first. */
    val releases: List<AppRelease>,
)
