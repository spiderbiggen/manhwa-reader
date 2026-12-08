package com.spiderbiggen.manga.presentation.testing

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import kotlinx.coroutines.flow.MutableStateFlow

class FakePushNotificationSettings(private val error: AppError? = null) : PushNotificationSettings {
    override val enabled = MutableStateFlow(true)

    override suspend fun setEnabled(enabled: Boolean): Either<AppError, Unit> {
        error?.let {
            return it.left()
        }
        this.enabled.value = enabled
        return Unit.right()
    }
}
