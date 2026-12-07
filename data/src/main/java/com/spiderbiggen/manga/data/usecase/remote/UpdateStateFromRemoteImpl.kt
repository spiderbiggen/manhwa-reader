package com.spiderbiggen.manga.data.usecase.remote

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.either
import arrow.fx.coroutines.parMapOrAccumulate
import arrow.fx.coroutines.parZip
import com.spiderbiggen.manga.data.source.local.repository.FavoritesRepository
import com.spiderbiggen.manga.data.source.local.repository.SeriesRepository
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.remote.UpdateChaptersFromRemote
import com.spiderbiggen.manga.domain.usecase.remote.UpdateSeriesFromRemote
import com.spiderbiggen.manga.domain.usecase.remote.UpdateStateFromRemote
import com.spiderbiggen.manga.domain.usecase.user.SynchronizeWithRemote

class UpdateStateFromRemoteImpl(
    // Repositories
    private val favoritesRepository: FavoritesRepository,
    private val seriesRepository: SeriesRepository,
    // Use-cases
    private val migrateLegacyState: MigrateLegacyState,
    private val updateSeriesFromRemote: UpdateSeriesFromRemote,
    private val updateChaptersFromRemote: UpdateChaptersFromRemote,
    private val synchronizeWithRemote: SynchronizeWithRemote,
) : UpdateStateFromRemote {

    override suspend fun invoke(
        skipCache: Boolean,
        onCoreSynced: suspend () -> Unit,
    ): Either<AppError, Unit> = either {
        // First, so that moved favorites get their chapters below. A failure is reported once
        // everything else has had its turn.
        val migration = migrateLegacyState()

        parZip(
            { synchronizeWithRemote(ignoreInterval = false).bind() },
            { updateSeriesFromRemote(skipCache).bind() },
        ) { _, _ ->
        }
        onCoreSynced()

        val outOfDateSeries = seriesRepository.getSeriesForUpdate().bind()

        val favoriteSeries = outOfDateSeries.filter {
            favoritesRepository.get(it).getOrElse { false }
        }

        favoriteSeries
            .parMapOrAccumulate { seriesId ->
                // The series is known to have changed, so an older cached answer is of no use.
                updateChaptersFromRemote(seriesId, skipCache = true).bind()
            }
            .onLeft { errors ->
                raise(if (errors.size == 1) errors.first() else AppError.Multi(errors))
            }

        migration.bind()
    }
}
