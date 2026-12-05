package com.spiderbiggen.manga.data.usecase.release

import arrow.core.getOrElse
import com.spiderbiggen.manga.data.source.remote.AppReleaseService
import com.spiderbiggen.manga.data.source.remote.model.AppReleaseEntity
import com.spiderbiggen.manga.data.source.remote.model.AppReleasesEntity
import com.spiderbiggen.manga.data.source.remote.model.ReleaseChangeEntity
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import java.io.IOException
import kotlin.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetChangelogImplTest {
    private val published = Instant.parse("2026-12-04T10:00:00Z")

    @Test
    fun `given releases when requested then every release is asked for and mapped`() = runBlocking {
        val asked = mutableListOf<Pair<String, String?>>()
        val service =
            object : AppReleaseService {
                override suspend fun getReleases(installed: String, from: String?) =
                    AppReleasesEntity(
                            latest = AppReleaseEntity("1.35.0", published, "u"),
                            updateAvailable = true,
                            releases =
                                listOf(
                                    AppReleaseEntity(
                                        version = "1.35.0",
                                        publishedAt = published,
                                        url = "u",
                                        changes =
                                            listOf(
                                                ReleaseChangeEntity("feature", "Added a changelog"),
                                                ReleaseChangeEntity("unknown", "Ignored"),
                                            ),
                                    )
                                ),
                        )
                        .also { asked += installed to from }
            }

        val releases = GetChangelogImpl(service, "1.34.0")().getOrElse { error(it) }

        assertEquals(listOf("1.34.0" to "0.0.0"), asked)
        assertTrue(releases.updateAvailable)
        assertEquals(
            listOf(ChangeKind.Feature),
            releases.releases.single().changes.map { it.kind },
        )
    }

    @Test
    fun `given a failing request when requested then the error is returned`() = runBlocking {
        val service =
            object : AppReleaseService {
                override suspend fun getReleases(installed: String, from: String?): Nothing =
                    throw IOException("offline")
            }

        assertTrue(GetChangelogImpl(service, "1.34.0")().isLeft())
    }
}
