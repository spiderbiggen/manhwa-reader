package com.spiderbiggen.manga.domain.usecase.push

import arrow.core.Either
import com.spiderbiggen.manga.domain.model.AppError
import kotlinx.coroutines.flow.Flow

/** Whether the user wants to be notified of new chapters, remembered on this device. */
interface PushNotificationSettings {
    val enabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit>

    /** Whether a request for the Android permission ended without it before. */
    val permissionRefused: Flow<Boolean>

    suspend fun setPermissionRefused(): Either<AppError, Unit>
}
