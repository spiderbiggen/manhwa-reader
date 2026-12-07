package com.spiderbiggen.manga.domain.usecase.remote

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError

fun interface UpdateStateFromRemote {
    /**
     * Brings the stored series, favorites and read state up to date with the server.
     *
     * @param onCoreSynced called once the series and the favorites and read state are stored, which
     *   is before the chapters of the favorite series are fetched. By then the screens that show
     *   them have what they need to look complete.
     */
    suspend operator fun invoke(
        skipCache: Boolean,
        onCoreSynced: suspend () -> Unit,
    ): Either<AppError, Unit>
}
