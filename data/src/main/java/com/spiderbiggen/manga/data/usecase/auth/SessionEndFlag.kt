package com.spiderbiggen.manga.data.usecase.auth

import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionEndFlag : SessionEndNotice {
    private val pending = MutableStateFlow(false)
    override val isPending: StateFlow<Boolean> = pending.asStateFlow()

    fun raise() {
        pending.value = true
    }

    override fun dismiss() {
        pending.value = false
    }
}
