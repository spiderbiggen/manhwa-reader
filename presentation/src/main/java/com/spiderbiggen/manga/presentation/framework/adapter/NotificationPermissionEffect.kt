package com.spiderbiggen.manga.presentation.framework.adapter

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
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
import com.spiderbiggen.manga.presentation.ui.main.NotificationPermissionAnswer
import com.spiderbiggen.manga.presentation.ui.main.NotificationRationaleDialog
import com.spiderbiggen.manga.presentation.ui.main.notificationPermissionAnswer
import com.spiderbiggen.manga.presentation.ui.main.notificationPermissionRequest

/**
 * Asks for the permission to show notifications once they are [wanted], on the versions of Android
 * that need it, after saying what it is for. See [notificationPermissionRequest] for when that is.
 */
@Composable
@CoverageExcluded
fun NotificationPermissionEffect(
    wanted: Boolean?,
    refusedBefore: Boolean,
    onGrant: () -> Unit,
    onRefuse: () -> Unit,
    onDecline: () -> Unit,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val activity = LocalActivity.current
    val permission = Manifest.permission.POST_NOTIFICATIONS
    fun canExplain() = activity?.shouldShowRequestPermissionRationale(permission) == true

    var asked by rememberSaveable { mutableStateOf(false) }
    var explaining by rememberSaveable { mutableStateOf(false) }
    var couldExplain by rememberSaveable { mutableStateOf(false) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val answer =
                notificationPermissionAnswer(granted, couldExplain, canExplain(), refusedBefore)
            when (answer) {
                NotificationPermissionAnswer.Granted -> onGrant()
                NotificationPermissionAnswer.Declined -> onRefuse()
                NotificationPermissionAnswer.Blocked ->
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
            }
        }
    LaunchedEffect(wanted) {
        val request = notificationPermissionRequest(wanted, asked)
        asked = request.hasAsked
        val missing = context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED
        if (request.ask && missing) explaining = true
    }
    if (explaining && wanted == true) {
        NotificationRationaleDialog(
            onAllow = {
                explaining = false
                couldExplain = canExplain()
                launcher.launch(permission)
            },
            onDecline = {
                explaining = false
                onDecline()
            },
        )
    }
}
