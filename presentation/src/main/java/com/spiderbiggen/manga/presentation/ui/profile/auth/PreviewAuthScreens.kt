package com.spiderbiggen.manga.presentation.ui.profile.auth

import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

/** The window shapes that the sign in and registration screens lay out differently. */
@Preview(name = "Phone", device = Devices.PHONE, showSystemUi = true)
@Preview(name = "Phone landscape", device = "spec:width=891dp,height=411dp", showSystemUi = true)
@Preview(name = "Foldable", device = Devices.FOLDABLE, showSystemUi = true)
@Preview(name = "Tablet portrait", device = "spec:width=800dp,height=1280dp", showSystemUi = true)
@Preview(name = "Tablet landscape", device = Devices.TABLET, showSystemUi = true)
internal annotation class PreviewAuthScreens
