package com.spiderbiggen.manga.data.push

import arrow.core.Either
import arrow.core.raise.either
import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.data.source.remote.PushRegistrationService
import com.spiderbiggen.manga.data.usecase.appError
import com.spiderbiggen.manga.domain.model.AppError
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush
import kotlinx.coroutines.flow.first

/**
 * Registers this installation for the session, or removes it when notifications are turned off or
 * Android does not allow them. There is nothing to do while signed out: logging out asks the server
 * to drop the registration, and [ShouldShowPush] hides what arrives when that failed.
 */
class UpdatePushRegistration(
    private val service: PushRegistrationService,
    private val sessionStore: SessionStore,
    private val settings: PushNotificationSettings,
    private val installationIdSource: InstallationIdSource,
    private val permission: NotificationPermission,
) {
    suspend operator fun invoke(): Either<AppError, Unit> = either {
        val refreshToken = sessionStore.getRefreshToken().bind()?.token ?: return@either
        appError {
            val installationId = installationIdSource.current()
            if (settings.enabled.first() && permission.isGranted()) {
                service.register(installationId, refreshToken)
            } else {
                service.remove(installationId)
            }
        }
    }
}
