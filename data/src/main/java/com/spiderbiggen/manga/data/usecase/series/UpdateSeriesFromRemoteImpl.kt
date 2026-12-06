package com.spiderbiggen.manga.data.usecase.series

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.data.source.remote.usecase.GetRemoteSeries
import com.spiderbiggen.manga.data.usecase.series.mapper.ToLocalSeries
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.remote.UpdateSeriesFromRemote

class UpdateSeriesFromRemoteImpl(
    private val getRemoteSeries: GetRemoteSeries,
    private val seriesRepository: SeriesRepository,
    private val toLocal: ToLocalSeries,
) : UpdateSeriesFromRemote {
    override suspend operator fun invoke(skipCache: Boolean): Either<AppError, Unit> = either {
        val updatedAt = seriesRepository.getLastUpdatedAt().getOrElse { null }
        val series = getRemoteSeries(updatedAt, skipCache).bind()
        seriesRepository.insert(series.map(toLocal::invoke)).bind()
    }
}
