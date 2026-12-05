package com.spiderbiggen.manga.data.usecase.release

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.remote.AppReleaseService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.AppReleases
import com.spiderbiggen.manga.domain.usecase.release.GetChangelog

/** The version that is older than any release, so that the server lists all of them. */
private const val BEGINNING = "0.0.0"

class GetChangelogImpl(
    private val service: AppReleaseService,
    private val installedVersion: String,
) : GetChangelog {
    override suspend fun invoke(): Either<AppError, AppReleases> = either {
        appError { service.getReleases(installedVersion, from = BEGINNING) }.toDomain()
    }
}
