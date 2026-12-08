package com.spiderbiggen.manga.presentation.framework.adapter

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.spiderbiggen.manga.presentation.coverage.CoverageExcluded
import com.spiderbiggen.manga.presentation.ui.main.notificationPermissionRequest

/**
 * Asks for the permission to show notifications once they are [wanted], on the versions of Android
 * that need it. See [notificationPermissionRequest] for when that is.
 */
@Composable
@CoverageExcluded
fun NotificationPermissionEffect(wanted: Boolean?) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(wanted) {
        val request = notificationPermissionRequest(wanted, asked)
        asked = request.hasAsked
        if (!request.ask || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return@LaunchedEffect
        }
        val permission = Manifest.permission.POST_NOTIFICATIONS
        if (context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(permission)
        }
    }
}
