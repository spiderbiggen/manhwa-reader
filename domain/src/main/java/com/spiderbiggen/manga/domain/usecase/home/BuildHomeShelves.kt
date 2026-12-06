package com.spiderbiggen.manga.domain.usecase.home

import com.spiderbiggen.manga.domain.model.home.HomeCandidate
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.domain.model.home.HomeShelves.Badge
import com.spiderbiggen.manga.domain.model.home.HomeShelves.Reason
import com.spiderbiggen.manga.domain.model.id.SeriesId
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/**
 * Sorts the catalog into the shelves of the home screen. Pure: all dates are compared to [today].
 */
fun interface BuildHomeShelves {
    operator fun invoke(candidates: List<HomeCandidate>, today: LocalDate): HomeShelves
}

class BuildHomeShelvesImpl : BuildHomeShelves {

    override fun invoke(candidates: List<HomeCandidate>, today: LocalDate): HomeShelves {
        val claimed = mutableSetOf<SeriesId>()

        // Claim order decides which shelf wins when a series qualifies for several.
        val continueReading =
            candidates
                .filter { it.isStarted && it.hasUnreadChapters }
                .sortedByDescending { it.lastReadAt }
                .claim(claimed)

        val unread = candidates.filter { !it.isStarted }
        val picks = rankPicks(candidates, unread, today).filter { it.candidate.id !in claimed }
        val hero = picks.firstOrNull()
        val topPicks = picks.drop(1).take(TOP_PICKS)
        claimed += listOfNotNull(hero).map { it.candidate.id }
        claimed += topPicks.map { it.candidate.id }

        val becauseYouRead = becauseYouRead(candidates, claimed)
        becauseYouRead?.series?.forEach { claimed += it.id }

        val backFromHiatus =
            candidates
                .filter { it.returnedAt.isWithin(HIATUS_DAYS, today) }
                .sortedByDescending { it.returnedAt }
                .claim(claimed)
                .take(SHELF_SIZE)

        return HomeShelves(
            hero = hero,
            topPicks = topPicks.toImmutableList(),
            continueReading = continueReading.toImmutableList(),
            becauseYouRead = becauseYouRead,
            topRatedByGenre = topRatedByGenre(candidates),
            backFromHiatus = backFromHiatus.toImmutableList(),
        )
    }

    private val HomeCandidate.id: SeriesId
        get() = series.id

    private fun List<HomeCandidate>.claim(claimed: MutableSet<SeriesId>) = filter {
        it.id !in claimed
    }
        .also { list -> claimed += list.map { it.id } }

    private fun LocalDate?.isWithin(days: Int, today: LocalDate): Boolean =
        this != null && this <= today && this >= today.minus(DatePeriod(days = days))

    private fun badge(candidate: HomeCandidate, today: LocalDate): Badge? =
        when {
            candidate.returnedAt.isWithin(NEW_DAYS, today) -> Badge.Returned
            candidate.firstReleaseDate.isWithin(NEW_DAYS, today) -> Badge.New
            candidate.latestReleaseDate.isWithin(NEW_CHAPTER_DAYS, today) -> Badge.NewChapter
            else -> null
        }

    /**
     * Unread series ordered by how well they match what the reader has read. Each series that was
     * read counts for as many points as chapters read, so heavily read series steer the picks.
     */
    private fun rankPicks(
        all: List<HomeCandidate>,
        unread: List<HomeCandidate>,
        today: LocalDate,
    ): List<HomeShelves.Pick> {
        val history = all.filter { it.isStarted }
        return unread
            .mapNotNull { candidate ->
                val matches = history.filter { source ->
                    source.genres.any { it in candidate.genres }
                }
                val score = matches.sumOf { it.readChapterCount }
                val source = matches.maxByOrNull { it.readChapterCount }
                val reason =
                    when {
                        source != null ->
                            Reason.SimilarTo(
                                source,
                                candidate.genres.filter { it in source.genres }.toImmutableList(),
                            )
                        candidate.rating != null -> Reason.TopRated(candidate.rating)
                        else -> return@mapNotNull null
                    }
                Triple(
                    HomeShelves.Pick(candidate, badge(candidate, today), reason),
                    score,
                    candidate,
                )
            }
            .sortedWith(
                compareByDescending<Triple<HomeShelves.Pick, Int, HomeCandidate>> { it.second }
                    .thenByDescending { it.third.rating ?: 0.0 }
            )
            .map { it.first }
    }

    /** Recommendations of the most recently read series that has any unread ones in the catalog. */
    private fun becauseYouRead(
        candidates: List<HomeCandidate>,
        claimed: Set<SeriesId>,
    ): HomeShelves.BecauseYouRead? {
        val byId = candidates.associateBy { it.id }
        return candidates
            .filter { it.isStarted && it.recommendations.isNotEmpty() }
            .sortedByDescending { it.lastReadAt }
            .firstNotNullOfOrNull { source ->
                val recommended =
                    source.recommendations
                        .mapNotNull { byId[it] }
                        .filter { !it.isStarted && it.id !in claimed }
                if (recommended.isEmpty()) null
                else HomeShelves.BecauseYouRead(source, recommended.toImmutableList())
            }
    }

    /** The genres the reader reads most, each with its best rated series. Not deduplicated. */
    private fun topRatedByGenre(
        candidates: List<HomeCandidate>
    ): kotlinx.collections.immutable.ImmutableList<HomeShelves.GenreShelf> {
        val favoriteGenres =
            candidates
                .filter { it.isStarted }
                .flatMap { read -> read.genres.map { it to read.readChapterCount } }
                .groupBy({ it.first }, { it.second })
                .mapValues { it.value.sum() }
                .entries
                .sortedByDescending { it.value }
                .map { it.key }
        val genres =
            favoriteGenres.ifEmpty { candidates.flatMap { it.genres }.distinct() }.take(GENRES)
        return genres
            .map { genre ->
                val series =
                    candidates
                        .filter { genre in it.genres && it.rating != null && !it.isStarted }
                        .sortedByDescending { it.rating }
                        .take(SHELF_SIZE)
                HomeShelves.GenreShelf(genre, series.toImmutableList())
            }
            .filter { it.series.isNotEmpty() }
            .toImmutableList()
    }

    private companion object {
        const val TOP_PICKS = 6
        const val SHELF_SIZE = 10
        const val GENRES = 5
        const val NEW_DAYS = 14
        const val NEW_CHAPTER_DAYS = 7
        const val HIATUS_DAYS = 30
    }
}
