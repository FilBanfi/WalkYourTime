package com.filbanfi.designpack.ui.dialogs

import androidx.compose.foundation.interaction.MutableInteractionSource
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
import com.filbanfi.designpack.R
import com.filbanfi.designpack.ui.theme.expressiveBounce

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
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Allowed Apps",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.W900,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Choose which categories are excluded from blocking.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.W500
                )

                Spacer(modifier = Modifier.height(8.dp))

                ToggleRow(
                    label = "Camera Apps",
                    checked = allowCamera,
                    onCheckedChange = onAllowCameraChange
                )
                ToggleRow(
                    label = "Gallery Apps",
                    checked = allowGallery,
                    onCheckedChange = onAllowGalleryChange
                )
                ToggleRow(
                    label = "Messaging Apps",
                    checked = allowMessaging,
                    onCheckedChange = onAllowMessagingChange
                )
                ToggleRow(
                    label = "Web Browsers",
                    checked = allowBrowser,
                    onCheckedChange = onAllowBrowserChange
                )

                Spacer(modifier = Modifier.height(16.dp))

                val dismissInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onDismiss,
                    interactionSource = dismissInteraction,
                    modifier = Modifier
                        .align(Alignment.End)
                        .expressiveBounce(dismissInteraction),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "Close",
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.W900,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .expressiveBounce(interaction)
            .toggleable(
                value = checked,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCheckedChange(it)
                },
                role = Role.Switch,
                interactionSource = interaction,
                indication = null
            ),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.W700,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(
                checked = checked,
                onCheckedChange = null
            )
        }
    }
}
