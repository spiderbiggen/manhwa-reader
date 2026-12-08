package com.spiderbiggen.manga.data.push

import com.spiderbiggen.manga.data.source.local.repository.SessionStore
import com.spiderbiggen.manga.domain.usecase.push.ShouldShowPush

class ShouldShowPushImpl(private val sessionStore: SessionStore) : ShouldShowPush {
    override suspend fun invoke(): Boolean = sessionStore.getRefreshToken().getOrNull() != null
}
