package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.PushTokenService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import kotlinx.coroutines.flow.first

/**
 * Registers the push token of the session, or removes it when notifications are turned off or
 * Android does not allow them. There is nothing to do while signed out, as logging out already
 * drops the token on the server.
 */
class UpdatePushRegistration(
    private val service: PushTokenService,
    private val sessionStore: SessionStore,
    private val settings: PushNotificationSettings,
    private val tokenSource: PushTokenSource,
    private val permission: NotificationPermission,
) {
    suspend operator fun invoke(): Either<AppError, Unit> = either {
        val refreshToken = sessionStore.getRefreshToken().bind()?.token ?: return@either
        appError {
            val token = tokenSource.current()
            if (settings.enabled.first() && permission.isGranted()) {
                service.register(token, refreshToken)
            } else {
                service.remove(token)
            }
        }
    }
}
