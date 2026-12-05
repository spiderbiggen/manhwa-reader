package com.spiderbiggen.manga.domain.usecase.release

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.model.release.UpdateNotice
import kotlinx.coroutines.flow.Flow

/** Keeps track of whether there is a newer version of the app, and what the user has seen of it. */
interface AppUpdates {
    /** What to tell the user, or `null` when there is nothing. */
    val notice: Flow<UpdateNotice?>

    /** Looks for a newer version, unless that was done recently. */
    suspend fun check(): Either<AppError, Unit>

    /** Hides the available update until a version newer than it is released. */
    suspend fun dismiss(): Either<AppError, Unit>

    /** Records that the user has seen what changed in the installed version. */
    suspend fun acknowledge(): Either<AppError, Unit>
}
