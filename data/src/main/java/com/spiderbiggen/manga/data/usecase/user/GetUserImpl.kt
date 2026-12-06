package com.spiderbiggen.manga.data.usecase.user

import com.spiderbiggen.manga.data.source.local.repository.SessionRepository
import com.spiderbiggen.manga.domain.model.auth.User
import com.spiderbiggen.manga.domain.usecase.user.GetUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetUserImpl(
    private val sessionRepository: SessionRepository,
    private val mapUserEntity: MapUserEntity,
) : GetUser {
    override fun invoke(): Flow<User?> =
        sessionRepository.getUserFlow().map {
            it?.let { mapUserEntity(it) }
        }
}
