package com.spiderbiggen.manga.presentation.ui.main

import com.spiderbiggen.manga.domain.usecase.auth.SessionEndNotice
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionEndNotice(pending: Boolean = false) : SessionEndNotice {
    override val isPending = MutableStateFlow(pending)

    override fun dismiss() {
        isPending.value = false
    }
}
