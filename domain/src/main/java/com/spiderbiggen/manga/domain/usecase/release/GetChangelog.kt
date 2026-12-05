package com.spiderbiggen.manga.domain.usecase.release

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.AppReleases

fun interface GetChangelog {
    /**
     * Every release with something to tell, including the ones newer than the installed version.
     */
    suspend operator fun invoke(): Either<AppError, AppReleases>
}
