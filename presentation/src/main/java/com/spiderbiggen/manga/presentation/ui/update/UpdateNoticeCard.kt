package com.spiderbiggen.manga.presentation.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.presentation.R
import com.spiderbiggen.manga.presentation.theme.MangaReaderTheme

/** A tonal card that tells the user a new version exists, or that the app was just updated. */
@Composable
fun UpdateNoticeCard(
    notice: UpdateNoticeViewData,
    onDismiss: () -> Unit,
    onShowChangelog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, body) =
        when (notice) {
            is UpdateNoticeViewData.Available ->
                stringResource(R.string.update_available_title) to
                    stringResource(R.string.update_available_body, notice.version)
            is UpdateNoticeViewData.Updated ->
                stringResource(R.string.update_updated_title, notice.version) to
                    stringResource(R.string.update_updated_body)
        }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.update_dismiss)) }
                Button(onClick = onShowChangelog) {
                    Text(stringResource(R.string.update_whats_new))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UpdateNoticeCardPreview() = MangaReaderTheme {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        UpdateNoticeCard(
            notice = UpdateNoticeViewData.Available("1.34.0", "https://example.com/app.apk"),
            onDismiss = {},
            onShowChangelog = {},
        )
        UpdateNoticeCard(
            notice = UpdateNoticeViewData.Updated("1.34.0"),
            onDismiss = {},
            onShowChangelog = {},
        )
    }
}
