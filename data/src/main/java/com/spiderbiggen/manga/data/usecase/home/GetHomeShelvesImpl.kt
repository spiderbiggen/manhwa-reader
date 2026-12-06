package com.spiderbiggen.manga.data.usecase.home

import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.home.HomeShelves
import com.spiderbiggen.manga.domain.usecase.home.BuildHomeShelves
import com.spiderbiggen.manga.domain.usecase.home.GetHomeShelves
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class GetHomeShelvesImpl(
    private val seriesRepository: SeriesRepository,
    private val buildHomeShelves: BuildHomeShelves,
    private val clock: Clock = Clock.System,
) : GetHomeShelves {
    override fun invoke(): Flow<HomeShelves> =
        seriesRepository.getHomeCandidates().map { candidates ->
            buildHomeShelves(candidates, clock.todayIn(TimeZone.currentSystemDefault()))
        }
}
