package com.spiderbiggen.manga.presentation.ui.changelog

import com.spiderbiggen.manga.domain.model.release.AppRelease
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import com.spiderbiggen.manga.domain.model.release.ReleaseChange
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChangelogViewDataTest {
    private val release =
        AppRelease(
            version = "1.34.0",
            publishedAt = Instant.parse("2026-12-04T10:00:00Z"),
            url = "https://example.com/release",
            apkUrl = "https://example.com/app.apk",
            changes =
                listOf(
                    ReleaseChange(ChangeKind.Fix, "Fixed a crash"),
                    ReleaseChange(ChangeKind.Feature, "Added a changelog"),
                    ReleaseChange(ChangeKind.Fix, "Fixed a flicker"),
                ),
        )

    @Test
    fun `given mixed changes when mapped then groups follow the kind order`() {
        val data = release.toViewData(TimeZone.UTC)

        assertEquals(listOf(ChangeKind.Feature, ChangeKind.Fix), data.groups.map { it.kind })
        assertEquals(listOf("Fixed a crash", "Fixed a flicker"), data.groups[1].summaries)
    }

    @Test
    fun `given a release when mapped then the date is spelled out`() {
        assertEquals("December 4 2026", release.toViewData(TimeZone.UTC).date)
    }

    @Test
    fun `given an update is available when mapped then the download prefers the apk`() {
        val state =
            AppReleases(latest = release, updateAvailable = true, releases = listOf(release))
                .toViewState(TimeZone.UTC)

        assertEquals("https://example.com/app.apk", state.update?.downloadUrl)
    }

    @Test
    fun `given no update is available when mapped then there is nothing to download`() {
        val state =
            AppReleases(latest = release, updateAvailable = false, releases = listOf(release))
                .toViewState(TimeZone.UTC)

        assertNull(state.update)
    }

    @Test
    fun `given a debug build when reading the installed version then the suffix is dropped`() {
        assertEquals("1.33.1", installedVersion("1.33.1-debug (91)"))
        assertEquals("1.33.1", installedVersion("1.33.1 (91)"))
    }
}
