package com.spiderbiggen.manga.data.usecase.user

import com.spiderbiggen.manga.data.source.local.repository.SessionRepository
import com.spiderbiggen.manga.domain.usecase.user.GetLastSynchronizationTime

class GetLastSynchronizationTimeImpl(private val sessionRepository: SessionRepository) :
    GetLastSynchronizationTime {
    override fun invoke() = sessionRepository.getLastSynchronizationTimeFlow()
}
