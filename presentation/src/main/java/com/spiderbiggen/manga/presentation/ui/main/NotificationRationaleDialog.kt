package com.spiderbiggen.manga.presentation.ui.main

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.spiderbiggen.manga.presentation.R

/**
 * Says what the notifications are for, before Android asks to allow them. Closing it without a
 * choice declines.
 */
@Composable
fun NotificationRationaleDialog(onAllow: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDecline,
        icon = { Icon(painterResource(R.drawable.notifications), contentDescription = null) },
        title = { Text(stringResource(R.string.notification_rationale_title)) },
        text = { Text(stringResource(R.string.notification_rationale_text)) },
        confirmButton = {
            TextButton(onClick = onAllow) {
                Text(stringResource(R.string.notification_rationale_allow))
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text(stringResource(R.string.notification_rationale_decline))
            }
        },
    )
}
