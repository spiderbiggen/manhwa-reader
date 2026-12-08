package com.spiderbiggen.manga.data.push

import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.domain.usecase.push.PushNotificationSettings
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush
import kotlinx.coroutines.flow.first

class ShouldShowPushImpl(
    private val sessionStore: SessionStore,
    private val settings: PushNotificationSettings,
) : ShouldShowPush {
    override suspend fun invoke(): Boolean =
        sessionStore.getRefreshToken().getOrNull() != null && settings.enabled.first()
}
