package com.spiderbiggen.manga.presentation.ui.profile.overview

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.components.animation.ExpressiveAnimatedVisibility
import com.spiderbiggen.manga.design.components.input.AccentButtonDefaults
import com.spiderbiggen.manga.design.theme.PanelDefaults
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.components.AvatarImage
import kotlinx.coroutines.launch

internal val avatarSize = 128.dp
private val avatarBorder = 4.dp
private val editButtonOverhang = 8.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProfileAvatar(
    state: ProfileOverviewViewState.Authenticated,
    onChangeAvatar: (Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pickMedia =
        rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            // Called with nothing when the picker is closed without choosing.
            if (uri != null) {
                Log.d("PhotoPicker", "Selected URI: $uri")
                onChangeAvatar(uri)
            }
        }

    Box(modifier.size(avatarSize), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = PanelDefaults.containerColor) {
            key(state.avatarUrl, state.updatedAt) {
                AvatarImage(
                    model = state.avatarUrl,
                    contentDescription = stringResource(R.string.profile_avatar),
                    modifier = Modifier.size(avatarSize).padding(avatarBorder),
                    fallbackTint = MaterialTheme.colorScheme.outline,
                )
            }
        }
        ExpressiveAnimatedVisibility(
            state.isUpdatingAvatar,
            Modifier.size(avatarSize),
            "AvatarProgress",
        ) {
            CircularWavyProgressIndicator(Modifier.size(avatarSize), waveSpeed = 40.dp)
        }
        FilledIconButton(
            onClick = {
                pickMedia.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            },
            modifier =
                Modifier.align(Alignment.BottomEnd)
                    .offset(x = editButtonOverhang, y = editButtonOverhang)
                    .size(48.dp),
            colors = AccentButtonDefaults.filledIconButtonColors(),
            enabled = !state.isUpdatingAvatar,
        ) {
            Icon(painterResource(R.drawable.edit), stringResource(R.string.profile_edit_avatar))
        }
    }
}

@Composable
internal fun ProfileIdentity(name: String, email: String?, modifier: Modifier = Modifier) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        if (email != null) {
            Text(
                text = email,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
