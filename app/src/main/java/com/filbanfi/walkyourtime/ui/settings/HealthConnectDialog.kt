package com.filbanfi.walkyourtime.ui.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.filbanfi.walkyourtime.HealthConnectManager
import com.filbanfi.walkyourtime.R
import com.filbanfi.walkyourtime.ui.theme.expressiveBounce

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthConnectDialog(
    isHealthConnectSelected: Boolean,
    onSelectSource: (useHealthConnect: Boolean) -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenHealthConnectSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hcManager = remember { HealthConnectManager(context) }
    
    val isAvailable = remember { hcManager.isHealthConnectAvailable() }
    val isNotInstalled = remember { hcManager.isHealthConnectNotInstalled() }
    val isAndroid14Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    var hasPermissions by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hasPermissions = hcManager.hasAllPermissions()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Icon + Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hc_dialog_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(if (isHealthConnectSelected) R.string.hc_source_health_connect else R.string.hc_source_phone),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Intro Subtitle
                Text(
                    text = stringResource(R.string.hc_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Android Version Status Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isAndroid14Plus) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                        else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isAndroid14Plus) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isAndroid14Plus) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = stringResource(if (isAndroid14Plus) R.string.hc_os_android14_plus else R.string.hc_os_android13_below),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (isAndroid14Plus) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }

                // 3-Step Setup Guide
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.hc_guide_header_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Step 1
                        StepGuideItem(
                            stepNumber = "1",
                            title = stringResource(R.string.hc_guide_step1_title),
                            description = stringResource(if (isAndroid14Plus) R.string.hc_guide_step1_built_in else R.string.hc_guide_step1_download)
                        )

                        // Step 2
                        StepGuideItem(
                            stepNumber = "2",
                            title = stringResource(R.string.hc_guide_step2_title),
                            description = stringResource(R.string.hc_guide_step2_desc)
                        )

                        // Step 3
                        StepGuideItem(
                            stepNumber = "3",
                            title = stringResource(R.string.hc_guide_step3_title),
                            description = stringResource(R.string.hc_guide_step3_desc)
                        )
                    }
                }

                // Download Button if API < 34 and Health Connect not installed
                if (isNotInstalled && !isAndroid14Plus) {
                    val downloadInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = {
                            try {
                                context.startActivity(HealthConnectManager.getPlayStoreIntent())
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        interactionSource = downloadInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressiveBounce(downloadInteraction),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.hc_btn_download),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else if (isAvailable && !hasPermissions) {
                    // Grant permissions button
                    val grantInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onRequestPermissions,
                        interactionSource = grantInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressiveBounce(grantInteraction),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LockOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.hc_btn_grant_permissions),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Switch / Toggle section to select Health Connect as active source
                val toggleInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onSelectSource(!isHealthConnectSelected) },
                    interactionSource = toggleInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressiveBounce(toggleInteraction)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hc_enable_source_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.hc_enable_source_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = isHealthConnectSelected,
                            onCheckedChange = { useHc ->
                                onSelectSource(useHc)
                            }
                        )
                    }
                }

                // Manage permissions / open settings if available
                if (isAvailable) {
                    val settingsInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onOpenHealthConnectSettings,
                        interactionSource = settingsInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressiveBounce(settingsInteraction),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.hc_btn_open_settings))
                    }
                }

                // Close Button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = stringResource(R.string.btn_close),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StepGuideItem(
    stepNumber: String,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
