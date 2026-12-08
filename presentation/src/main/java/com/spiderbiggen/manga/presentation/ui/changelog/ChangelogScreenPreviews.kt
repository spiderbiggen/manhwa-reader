package com.spiderbiggen.manga.presentation.ui.changelog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.spiderbiggen.manga.design.components.plus
import com.spiderbiggen.manga.design.theme.InkyTheme
import com.spiderbiggen.manga.domain.model.release.ChangeKind
import kotlinx.collections.immutable.persistentListOf

@PreviewLightDark
@Composable
private fun ChangelogScreenPreview() = InkyTheme {
    ChangelogScreen(
        state =
            ChangelogViewState.Ready(
                releases =
                    persistentListOf(
                        ReleaseViewData(
                            version = "1.34.0",
                            date = "December 4 2026",
                            groups =
                                persistentListOf(
                                    ChangeGroupViewData(
                                        ChangeKind.Feature,
                                        persistentListOf("Check for updates from the library"),
                                    ),
                                    ChangeGroupViewData(
                                        ChangeKind.Fix,
                                        persistentListOf("Cover images no longer flicker"),
                                    ),
                                ),
                        ),
                        ReleaseViewData(
                            version = "1.33.1",
                            date = "November 20 2026",
                            groups =
                                persistentListOf(
                                    ChangeGroupViewData(
                                        ChangeKind.Performance,
                                        persistentListOf("Faster chapter list"),
                                    )
                                ),
                        ),
                    ),
                update = UpdateViewData("1.34.0", "https://example.com/app.apk"),
            ),
        installedVersion = "1.33.1",
        onBackClick = {},
        onRetryClick = {},
    )
}
