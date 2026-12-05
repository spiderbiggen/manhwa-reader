package com.spiderbiggen.manga.presentation.ui.changelog

import androidx.compose.runtime.Immutable
import com.spiderbiggen.manga.domain.model.release.AppRelease
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

/** What the changelog screen shows. */
@Immutable
sealed interface ChangelogViewState {
    data object Loading : ChangelogViewState

    data class Failed(val message: String) : ChangelogViewState

    data class Ready(val releases: ImmutableList<ReleaseViewData>, val update: UpdateViewData?) :
        ChangelogViewState
}

/** The newer version the user can download. */
@Immutable data class UpdateViewData(val version: String, val downloadUrl: String)

/** One release with its changes grouped by kind. */
@Immutable
data class ReleaseViewData(
    val version: String,
    val date: String,
    val groups: ImmutableList<ChangeGroupViewData>,
)

/** The changes of one [kind] in a release. */
@Immutable
data class ChangeGroupViewData(val kind: ChangeKind, val summaries: ImmutableList<String>)

private val dateFormat: DateTimeFormat<LocalDate> = LocalDate.Format {
    monthName(MonthNames.ENGLISH_FULL)
    char(' ')
    day(Padding.NONE)
    char(' ')
    year(Padding.NONE)
}

internal fun AppReleases.toViewState(zone: TimeZone = TimeZone.currentSystemDefault()) =
    ChangelogViewState.Ready(
        releases = releases.map { it.toViewData(zone) }.toImmutableList(),
        update =
            latest
                ?.takeIf { updateAvailable }
                ?.let { UpdateViewData(it.version, it.apkUrl ?: it.url) },
    )

internal fun AppRelease.toViewData(zone: TimeZone): ReleaseViewData =
    ReleaseViewData(
        version = version,
        date = publishedAt.formatDate(zone),
        groups =
            ChangeKind.entries
                .mapNotNull { kind ->
                    val summaries = changes.filter { it.kind == kind }.map { it.summary }
                    if (summaries.isEmpty()) null
                    else ChangeGroupViewData(kind, summaries.toImmutableList())
                }
                .toImmutableList(),
    )

private fun Instant.formatDate(zone: TimeZone): String =
    toLocalDateTime(zone).date.format(dateFormat)
