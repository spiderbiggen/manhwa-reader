package com.spiderbiggen.manga.presentation.ui.update

import androidx.lifecycle.ViewModel
import com.spiderbiggen.manga.domain.usecase.release.AppUpdates
import com.spiderbiggen.manga.presentation.extensions.defaultScope
import com.spiderbiggen.manga.presentation.extensions.suspended
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Looks for a newer version of the app when a screen opens and exposes what to tell the user. */
class UpdateNoticeViewModel(private val appUpdates: AppUpdates) : ViewModel() {
    val notice: StateFlow<UpdateNoticeViewData?> =
        appUpdates.notice
            .map { it?.toViewData() }
            .distinctUntilChanged()
            .stateIn(
                scope = defaultScope,
                started = SharingStarted.WhileSubscribed(500),
                initialValue = null,
            )

    init {
        suspended {
            // A failed check is not worth bothering the user with, the next launch tries again.
            val _ = appUpdates.check()
        }
    }

    /** Hides the current notice. */
    fun dismiss() {
        val current = notice.value ?: return
        suspended {
            val _ =
                when (current) {
                    is UpdateNoticeViewData.Available -> appUpdates.dismiss()
                    is UpdateNoticeViewData.Updated -> appUpdates.acknowledge()
                }
        }
    }
}
