package com.spiderbiggen.manga.presentation.ui.profile.overview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import kotlinx.coroutines.isActive

private const val TONAL_ALPHA = 0.14f
private const val TURN_MILLIS = 1000
private const val FULL_TURN = 360f

@Immutable internal data class SyncState(val isSynchronizing: Boolean, val lastTime: String?)

@Composable
internal fun SyncCard(state: SyncState, onSyncClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = profileCardColor(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(R.string.profile_sync),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = syncDetail(state),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            SyncButton(state.isSynchronizing, onSyncClick)
        }
    }
}

@Composable
private fun syncDetail(state: SyncState): String =
    when {
        state.isSynchronizing -> stringResource(R.string.profile_sync_running)
        state.lastTime == null -> stringResource(R.string.profile_sync_never)
        else -> stringResource(R.string.profile_sync_last, state.lastTime)
    }

@Composable
private fun SyncButton(
    isSynchronizing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation = rememberRotationAnimation(isSynchronizing)
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = !isSynchronizing,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = TONAL_ALPHA),
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
    ) {
        Icon(
            painterResource(R.drawable.sync),
            contentDescription = null,
            modifier =
                Modifier.padding(end = 8.dp).size(18.dp).graphicsLayer {
                    rotationZ = rotation.value
                },
        )
        Text(
            stringResource(
                if (isSynchronizing) R.string.profile_syncing else R.string.profile_sync_now
            )
        )
    }
}

/** Turns for as long as [enabled], and finishes the turn it is on when that stops. */
@Composable
private fun rememberRotationAnimation(enabled: Boolean): State<Float> {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(enabled) {
        if (enabled) {
            while (isActive) {
                rotation.finishTurn(LinearEasing)
            }
        } else if (rotation.value > 0f) {
            rotation.finishTurn(EaseOutQuad)
        }
    }
    return rotation.asState()
}

private suspend fun Animatable<Float, AnimationVector1D>.finishTurn(easing: Easing) {
    val duration = ((FULL_TURN - value) / FULL_TURN * TURN_MILLIS).toInt().coerceAtLeast(1)
    animateTo(FULL_TURN, tween(duration, easing = easing))
    // Back to the start, to turn again without going backwards.
    snapTo(0f)
}
