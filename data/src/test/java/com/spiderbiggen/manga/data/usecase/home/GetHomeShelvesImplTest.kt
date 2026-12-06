package com.spiderbiggen.manga.data.usecase.home

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.data.source.local.room.FakeLocalSeriesDao
import com.spiderbiggen.manga.data.source.local.room.model.series.LocalSeriesEntity
import com.spiderbiggen.manga.data.usecase.series.mapper.ToDomainSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToHomeCandidate
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.usecase.home.BuildHomeShelvesImpl
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class GetHomeShelvesImplTest {
    private val dao = FakeLocalSeriesDao()
    private val now = Instant.parse("2026-12-06T12:00:00Z")
    private val clock =
        object : Clock {
            override fun now() = now
        }
    private val subject =
        GetHomeShelvesImpl(
            SeriesRepository(dao, ToDomainSeries(), ToHomeCandidate(ToDomainSeries())),
            BuildHomeShelvesImpl(),
            clock,
        )

    @Test
    fun `given a stored series with home signals when shelves are requested then it is picked with its badge`() =
        runBlocking {
            dao.insert(
                listOf(
                    series(
                        "a",
                        rating = 8.0f,
                        firstReleaseDate = LocalDate(2026, 12, 5),
                        latestChapterIndex = 3,
                        latestChapterSubIndex = 5,
                    )
                )
            )

            val shelves = subject().first()

            assertEquals(SeriesId("a"), shelves.hero?.candidate?.series?.id)
            assertEquals(8.0, shelves.hero?.candidate?.rating)
            assertEquals(3.5, shelves.hero?.candidate?.latestChapter)
            assertEquals(
                com.spiderbiggen.manga.domain.model.home.HomeShelves.Badge.New,
                shelves.hero?.badge,
            )
        }

    @Test
    fun `given no stored series when shelves are requested then there is no hero`() = runBlocking {
        assertEquals(null, subject().first().hero)
    }

    private fun series(
        id: String,
        rating: Float? = null,
        firstReleaseDate: LocalDate? = null,
        latestChapterIndex: Int? = null,
        latestChapterSubIndex: Int? = null,
    ) =
        LocalSeriesEntity(
            id = SeriesId(id),
            title = id,
            cover = "",
            dominantColor = null,
            description = "",
            status = "Ongoing",
            sources = emptyList(),
            updatedAt = now,
            rating = rating,
            firstReleaseDate = firstReleaseDate,
            latestChapterIndex = latestChapterIndex,
            latestChapterSubIndex = latestChapterSubIndex,
        )
}
