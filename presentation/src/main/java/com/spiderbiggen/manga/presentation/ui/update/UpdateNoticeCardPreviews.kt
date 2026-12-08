package com.spiderbiggen.manga.presentation.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.spiderbiggen.manga.design.theme.InkyTheme

@PreviewLightDark
@Composable
private fun UpdateNoticeCardPreview() = InkyTheme {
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
