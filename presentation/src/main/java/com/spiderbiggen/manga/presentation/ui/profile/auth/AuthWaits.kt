package com.spiderbiggen.manga.presentation.ui.profile.auth

import java.util.concurrent.ConcurrentHashMap
import kotlin.time.TimeMark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * Counts down how long attempts are refused. Signing in and replacing a password share a wait,
 * registering has its own, and a wait carries on while the other form is shown. Nothing is retried.
 */
internal class AuthWaits(
    private val scope: CoroutineScope,
    private val onState: (AuthState) -> Unit,
) {
    private val ends = ConcurrentHashMap<Boolean, TimeMark>()
    private var countdown: Job? = null

    fun start(form: AuthForm, end: TimeMark) {
        ends[form.isRegistration] = end
        resume(form)
    }

    /** Shows what is left of the wait for [form], if anything. */
    @Synchronized
    fun resume(form: AuthForm) {
        countdown?.cancel()
        val end = ends[form.isRegistration]?.takeIf { it.hasNotPassedNow() } ?: return
        onState(AuthState.Waiting(0))
        countdown = scope.launch {
            countDownTo(end) {
                ensureActive()
                onState(AuthState.Waiting(it))
            }
            ensureActive()
            onState(AuthState.Idle)
        }
    }

    private val AuthForm.isRegistration: Boolean
        get() = this == AuthForm.Register
}
