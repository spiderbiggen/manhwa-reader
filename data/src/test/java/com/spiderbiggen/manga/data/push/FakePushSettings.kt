package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakePushSettings : PushNotificationSettings {
    override val enabled = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit> {
        this.enabled.value = enabled
        return Unit.right()
    }

    override val permissionRefused = MutableStateFlow(false)

    override suspend fun setPermissionRefused(): Either<AppError, Unit> {
        permissionRefused.value = true
        return Unit.right()
    }
}
