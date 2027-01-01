package com.filbanfi.walkyourtime.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.filbanfi.walkyourtime.R

@Composable
fun WhitelistedAppsDialog(
    allowCamera: Boolean,
    onAllowCameraChange: (Boolean) -> Unit,
    allowGallery: Boolean,
    onAllowGalleryChange: (Boolean) -> Unit,
    allowMessaging: Boolean,
    onAllowMessagingChange: (Boolean) -> Unit,
    allowBrowser: Boolean,
    onAllowBrowserChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Whitelisted Apps & Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select which features remain accessible even when walking time is locked:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                WhitelistItem(
                    title = "Camera & Photos",
                    checked = allowCamera,
                    onCheckedChange = {
                        onAllowCameraChange(it)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )

                WhitelistItem(
                    title = "Gallery & Media",
                    checked = allowGallery,
                    onCheckedChange = {
                        onAllowGalleryChange(it)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )

                WhitelistItem(
                    title = "Messaging Apps",
                    checked = allowMessaging,
                    onCheckedChange = {
                        onAllowMessagingChange(it)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )

                WhitelistItem(
                    title = "Web Browsers",
                    checked = allowBrowser,
                    onCheckedChange = {
                        onAllowBrowserChange(it)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = onDismiss) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun WhitelistItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}
