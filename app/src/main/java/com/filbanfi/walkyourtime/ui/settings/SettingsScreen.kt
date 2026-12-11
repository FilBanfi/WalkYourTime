package com.filbanfi.walkyourtime.ui.settings

import android.content.Intent
import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.filbanfi.walkyourtime.BuildConfig
import com.filbanfi.walkyourtime.R
import com.filbanfi.walkyourtime.ui.theme.*
import kotlinx.coroutines.delay
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    allowCamera: Boolean,
    onAllowCameraChange: (Boolean) -> Unit,
    allowGallery: Boolean,
    onAllowGalleryChange: (Boolean) -> Unit,
    allowMessaging: Boolean,
    onAllowMessagingChange: (Boolean) -> Unit,
    allowBrowser: Boolean,
    onAllowBrowserChange: (Boolean) -> Unit,
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    appLanguage: String,
    onLanguageChange: (String) -> Unit,
    dynamicNotifications: Boolean,
    onDynamicNotificationsChange: (Boolean) -> Unit,
    stepSource: String = com.filbanfi.walkyourtime.PrefsKeys.STEP_SOURCE_PHONE,
    onStepSourceChange: (String) -> Unit = {},
    onRequestHealthConnectPermissions: () -> Unit = {},
    onOpenHealthConnectSettings: () -> Unit = {},
    onShowAppInfo: () -> Unit,
    onShowSupport: () -> Unit,
    onShowThanks: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenLicense: () -> Unit,
    onOpenAuthenticityPage: () -> Unit,
    onOpenGarminConnect: () -> Unit,
    onOpenHuaweiHealth: () -> Unit,
    isBlockingEnabled: Boolean,
    onToggleBlocking: (Boolean) -> Unit,
    tutorialStep: Int = 6,
    onTutorialNext: () -> Unit = {},
    onTutorialSkip: (() -> Unit)? = null
) {
    var showWhitelistedDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDebugDialog by remember { mutableStateOf(false) }
    var showHealthConnectDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    
    // Positioning for tutorial highlights
    var configSectionBounds by remember { mutableStateOf(Rect.Zero) }
    var integrationsSectionBounds by remember { mutableStateOf(Rect.Zero) }
    var controlSectionBounds by remember { mutableStateOf(Rect.Zero) }

    // Smooth auto-scroll logic for steps inside Settings
    LaunchedEffect(tutorialStep) {
        when (tutorialStep) {
            3 -> {
                scrollState.animateScrollTo(0, tween(600, easing = EmphasizedEasing))
            }
            4 -> {
                delay(300)
                // Scroll down to reveal Integrations section
                val targetScroll = (integrationsSectionBounds.top - 100f).coerceAtLeast(0f).toInt()
                if (targetScroll > 0) {
                    scrollState.animateScrollTo(targetScroll, tween(800, easing = EmphasizedEasing))
                }
            }
            5 -> {
                delay(300)
                // Scroll to the bottom to reveal the app control toggle
                scrollState.animateScrollTo(scrollState.maxValue, tween(800, easing = EmphasizedEasing))
            }
        }
    }

    if (showWhitelistedDialog) {
        WhitelistedAppsDialog(
            allowCamera = allowCamera,
            onAllowCameraChange = onAllowCameraChange,
            allowGallery = allowGallery,
            onAllowGalleryChange = onAllowGalleryChange,
            allowMessaging = allowMessaging,
            onAllowMessagingChange = onAllowMessagingChange,
            allowBrowser = allowBrowser,
            onAllowBrowserChange = onAllowBrowserChange,
            onDismiss = { showWhitelistedDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentMode = themeMode,
            onModeSelected = {
                onThemeModeChange(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLang = appLanguage,
            onLangSelected = {
                onLanguageChange(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showDebugDialog) {
        DebugInfoDialog(onDismiss = { showDebugDialog = false })
    }

    if (showHealthConnectDialog) {
        HealthConnectDialog(
            isHealthConnectSelected = stepSource == com.filbanfi.walkyourtime.PrefsKeys.STEP_SOURCE_HEALTH_CONNECT,
            onSelectSource = { useHc ->
                val newSource = if (useHc) com.filbanfi.walkyourtime.PrefsKeys.STEP_SOURCE_HEALTH_CONNECT else com.filbanfi.walkyourtime.PrefsKeys.STEP_SOURCE_PHONE
                onStepSourceChange(newSource)
            },
            onRequestPermissions = onRequestHealthConnectPermissions,
            onOpenHealthConnectSettings = onOpenHealthConnectSettings,
            onDismiss = { showHealthConnectDialog = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.W900
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // ── Appearance & Exceptions ──────────────────────────────────
                Column(
                    modifier = Modifier.onGloballyPositioned { 
                        configSectionBounds = it.boundsInRoot()
                    },
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    SettingsSection(title = stringResource(R.string.settings_appearance_title)) {
                        val activeFamily = remember(themeMode) { findThemeFamilyForId(themeMode) }
                        val activeVariant = remember(themeMode) { findVariantForId(themeMode) }
                        val familyName = stringResource(activeFamily.titleRes)
                        val variantName = stringResource(activeVariant.nameRes)

                        SettingsItem(
                            icon = Icons.Default.Palette,
                            label = stringResource(R.string.settings_theme_title),
                            subtitle = "$familyName • $variantName",
                            accentColor = activeFamily.accentColor,
                            onClick = { showThemeDialog = true }
                        )
                        SettingsItem(
                            icon = Icons.Default.Language,
                            label = stringResource(R.string.settings_language_title),
                            onClick = { showLanguageDialog = true }
                        )
                        /* Dynamic notifications commented out for v2.0 drop
                        ToggleSettingsItem(
                            icon = Icons.Default.FlashOn,
                            label = stringResource(R.string.settings_dynamic_notifications_title),
                            checked = dynamicNotifications,
                            onCheckedChange = onDynamicNotificationsChange
                        )
                        */
                    }

                    SettingsSection(title = stringResource(R.string.settings_blocking_exceptions)) {
                        SettingsItem(
                            icon = Icons.Default.AppRegistration,
                            label = stringResource(R.string.settings_allowed_apps_title),
                            onClick = { showWhitelistedDialog = true }
                        )
                    }
                }

                // ── Info & support ───────────────────────────────────────────────
                SettingsSection(title = stringResource(R.string.settings_about_section_title)) {
                    SettingsItem(
                        icon = Icons.Default.BugReport,
                        label = stringResource(R.string.settings_debug_info_btn),
                        onClick = { showDebugDialog = true }
                    )
                    SettingsItem(
                        icon = Icons.Default.Info,
                        label = stringResource(R.string.app_info_title),
                        onClick = onShowAppInfo
                    )
                    SettingsItem(
                        icon = Icons.Default.PrivacyTip,
                        label = stringResource(R.string.settings_privacy_title),
                        onClick = onOpenPrivacyPolicy,
                        isExternal = true
                    )
                    SettingsItem(
                        icon = Icons.Default.Description,
                        label = stringResource(R.string.settings_license_title),
                        onClick = onOpenLicense,
                        isExternal = true
                    )
                    SettingsItem(
                        icon = Icons.Default.VolunteerActivism,
                        label = stringResource(R.string.support_title),
                        onClick = onShowSupport
                    )
                    SettingsItem(
                        icon = Icons.Default.Favorite,
                        label = stringResource(R.string.settings_thanks_title),
                        onClick = onShowThanks
                    )
                }

                // ── Integrations ─────────────────────────────────────────────────
                SettingsSection(
                    title = stringResource(R.string.integrations_title),
                    modifier = Modifier.onGloballyPositioned {
                        integrationsSectionBounds = it.boundsInRoot()
                    }
                ) {
                    SettingsItem(
                        icon = Icons.Default.HealthAndSafety,
                        label = stringResource(R.string.connect_health_connect),
                        subtitle = stringResource(if (stepSource == com.filbanfi.walkyourtime.PrefsKeys.STEP_SOURCE_HEALTH_CONNECT) R.string.hc_source_health_connect else R.string.hc_source_phone),
                        onClick = { showHealthConnectDialog = true }
                    )
                    /* Huawei Health and Garmin Connect integrations commented out for v2.0 drop
                    SettingsItem(
                        icon = Icons.Default.FitnessCenter,
                        label = stringResource(R.string.connect_garmin_connect),
                        onClick = onOpenGarminConnect,
                        isComingSoon = true
                    )
                    SettingsItem(
                        icon = Icons.Default.FitnessCenter,
                        label = stringResource(R.string.connect_huawei_health),
                        onClick = onOpenHuaweiHealth,
                        isComingSoon = true
                    )
                    */
                }

                // ── App Control ──────────────────────────────────────────────
                SettingsSection(
                    title = stringResource(R.string.settings_app_control_title),
                    modifier = Modifier.onGloballyPositioned { 
                        controlSectionBounds = it.boundsInRoot()
                    }
                ) {
                    ToggleSettingsItem(
                        icon = Icons.Default.Block,
                        label = stringResource(if (isBlockingEnabled) R.string.blocking_on else R.string.blocking_off),
                        checked = isBlockingEnabled,
                        onCheckedChange = onToggleBlocking
                    )
                }

                // ─── Authenticity Warning ──────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.5f).padding(bottom = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        thickness = 2.dp
                    )
                    
                    Text(
                        text = stringResource(R.string.settings_anti_clone_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.W900,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = stringResource(R.string.settings_anti_clone_description),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.W500,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onOpenAuthenticityPage,
                        interactionSource = interaction,
                        modifier = Modifier
                            .height(56.dp)
                            .expressiveBounce(interaction),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 32.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.settings_anti_clone_button),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.W900,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(48.dp))
            }
        }

        /* Tutorial temporarily disabled / commented out
        if (tutorialStep in 3..5) {
            com.filbanfi.walkyourtime.ui.tutorial.WalkYourTimeTutorialOverlay(
                step = tutorialStep,
                targetBounds = when (tutorialStep) {
                    3 -> configSectionBounds
                    4 -> integrationsSectionBounds
                    5 -> controlSectionBounds
                    else -> Rect.Zero
                },
                onNext = onTutorialNext,
                onSkip = onTutorialSkip
            )
        }
        */
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.W900,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            tonalElevation = 1.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun ToggleSettingsItem(
    icon: ImageVector,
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
        color = Color.Transparent,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.W700,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = checked,
                onCheckedChange = null
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    accentColor: Color? = null,
    isComingSoon: Boolean = false,
    isExternal: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .expressiveBounce(interaction),
        color = Color.Transparent,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.W700,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (accentColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (isComingSoon) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_coming_soon_short), 
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.W900
                    )
                }
            }
            Icon(
                imageVector = if (isExternal) Icons.AutoMirrored.Filled.OpenInNew else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ThemeSelectionDialog(currentMode: Int, onModeSelected: (Int) -> Unit, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val currentFamily = remember(currentMode) { findThemeFamilyForId(currentMode) }
    val currentVariant = remember(currentMode) { findVariantForId(currentMode) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ── Dialog Header ────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.theme_selection_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.W900,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // ── Active Theme Variant Selector ────────────────────────────
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(currentFamily.accentColor)
                            )
                            Text(
                                text = stringResource(currentFamily.titleRes),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.W900,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "• " + stringResource(currentVariant.nameRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.W700,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Variants Horizontal List
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentFamily.variants.forEach { variant ->
                                val isVariantSelected = variant.id == currentVariant.id
                                val variantInteraction = remember { MutableInteractionSource() }

                                val iconVector: ImageVector = when (variant.modeType) {
                                    ThemeModeType.LIGHT -> Icons.Default.LightMode
                                    ThemeModeType.DARK -> Icons.Default.DarkMode
                                    ThemeModeType.OLED -> Icons.Default.Contrast
                                    ThemeModeType.AUTO -> Icons.Default.BrightnessAuto
                                    ThemeModeType.AUTO_OLED -> Icons.Default.BrightnessAuto
                                }

                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onModeSelected(variant.id)
                                    },
                                    interactionSource = variantInteraction,
                                    modifier = Modifier.expressiveBounce(variantInteraction),
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isVariantSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                    border = if (isVariantSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                             else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                    tonalElevation = if (isVariantSelected) 4.dp else 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = iconVector,
                                            contentDescription = null,
                                            tint = if (isVariantSelected) MaterialTheme.colorScheme.primary
                                                   else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = stringResource(variant.nameRes),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isVariantSelected) FontWeight.W900 else FontWeight.W700,
                                                color = if (isVariantSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                                       else MaterialTheme.colorScheme.onSurface
                                            )
                                            val modeLabelRes = when (variant.modeType) {
                                                ThemeModeType.LIGHT -> R.string.theme_mode_light
                                                ThemeModeType.DARK -> R.string.theme_mode_dark
                                                ThemeModeType.OLED -> R.string.theme_mode_oled
                                                ThemeModeType.AUTO -> R.string.theme_mode_auto
                                                ThemeModeType.AUTO_OLED -> R.string.theme_mode_auto_oled
                                            }
                                            Text(
                                                text = stringResource(modeLabelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isVariantSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                                       else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // ── Theme Family List ────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeFamilies.forEach { family ->
                        val isFamilyActive = family.key == currentFamily.key
                        val isEnabled = !family.isMonet || supportsDynamic
                        val familyInteraction = remember { MutableInteractionSource() }

                        Surface(
                            onClick = {
                                if (isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val newVariant = findEquivalentVariant(family, currentVariant.modeType)
                                    onModeSelected(newVariant.id)
                                }
                            },
                            interactionSource = familyInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (isEnabled) Modifier.expressiveBounce(familyInteraction) else Modifier),
                            color = if (isFamilyActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else Color.Transparent,
                            shape = MaterialTheme.shapes.large,
                            enabled = isEnabled
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                                    .alpha(if (isEnabled) 1f else 0.38f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Accent dot (pallino)
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(family.accentColor)
                                        .border(
                                            width = 1.5.dp,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = CircleShape
                                        )
                                )

                                Spacer(Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(family.titleRes),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isFamilyActive) FontWeight.W900 else FontWeight.W700,
                                        color = if (isFamilyActive) MaterialTheme.colorScheme.primary
                                               else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (family.isMonet && !supportsDynamic) {
                                        Text(
                                            text = stringResource(R.string.android_12_plus),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                if (isFamilyActive) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSelectionDialog(currentLang: String, onLangSelected: (String) -> Unit, onDismiss: () -> Unit) {
    val languages = listOf(
        "system" to "System",
        "af" to "Afrikaans",
        "ar" to "العربية",
        "in" to "Bahasa Indonesia",
        "ms" to "Bahasa Melayu",
        "bn" to "বাংলা",
        "bg" to "Български",
        "ca" to "Català",
        "cs" to "Čeština",
        "da" to "Dansk",
        "de" to "Deutsch",
        "el" to "Ελληνικά",
        "en-rGB" to "English (UK)",
        "en-rUS" to "English (US)",
        "es" to "Español (España)",
        "es-rMX" to "Español (México)",
        "fa" to "فارسی",
        "tl" to "Filipino",
        "fr" to "Français",
        "hi" to "हिन्दी",
        "hr" to "Hrvatski",
        "it" to "Italiano",
        "ja" to "日本語",
        "ko" to "한국어",
        "hu" to "Magyar",
        "mr" to "मराठी",
        "nl" to "Nederlands",
        "no" to "Norsk",
        "pl" to "Polski",
        "pt-rBR" to "Português (Brasil)",
        "pt-rPT" to "Português (Portugal)",
        "ro" to "Română",
        "ru" to "Русский",
        "sk" to "Slovenčina",
        "sr" to "Српски",
        "fi" to "Suomi",
        "sv" to "Svenska",
        "ta" to "தமிழ்",
        "te" to "తెలుగు",
        "th" to "ไทย",
        "vi" to "Tiếng Việt",
        "tr" to "Türkçe",
        "uk" to "Українська",
        "ur" to "اردو",
        "zh" to "简体中文",
        "zh-rTW" to "繁體中文",
        "zh-rHK" to "繁體中文 (香港)"
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.language_selection_title), 
                    style = MaterialTheme.typography.headlineSmall, 
                    fontWeight = FontWeight.W900, 
                    modifier = Modifier.padding(bottom = 16.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    languages.forEach { (code, name) ->
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onLangSelected(code) },
                            interactionSource = interaction,
                            modifier = Modifier.fillMaxWidth().expressiveBounce(interaction),
                            color = if (code == currentLang) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (code == currentLang) FontWeight.W900 else FontWeight.W500,
                                modifier = Modifier.padding(16.dp),
                                color = if (code == currentLang) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DebugInfoDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    
    val installer = remember {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName ?: "Manual"
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName) ?: "Manual"
            }
        } catch (e: Exception) { "Unknown" }
    }

    val debugData = remember {
        mapOf(
            "app_version" to BuildConfig.VERSION_NAME,
            "build_number" to BuildConfig.VERSION_CODE.toString(),
            "codename" to "Bufalo",
            "installer" to (installer ?: "Manual"),
            "device" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "android_os" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_debug_info_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.W900,
                    color = MaterialTheme.colorScheme.primary
                )

                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DebugLine(stringResource(R.string.debug_app_version), debugData["app_version"]!!)
                        DebugLine(stringResource(R.string.debug_build_number), debugData["build_number"]!!)
                        
                        // Stealth clickable codename
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${stringResource(R.string.debug_codename)}: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = debugData["codename"]!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { /* Stealth trigger placeholder */ }
                                )
                            )
                        }

                        DebugLine(stringResource(R.string.debug_installer), debugData["installer"]!!)
                        DebugLine(stringResource(R.string.debug_device), debugData["device"]!!)
                        DebugLine(stringResource(R.string.debug_os), debugData["android_os"]!!)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val exportInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val json = JSONObject(debugData).toString(4)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export JSON"))
                        },
                        interactionSource = exportInteraction,
                        modifier = Modifier.weight(1f).height(56.dp).expressiveBounce(exportInteraction),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.btn_export_json),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.W900,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    val okInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = onDismiss,
                        interactionSource = okInteraction,
                        modifier = Modifier.width(80.dp).height(56.dp).expressiveBounce(okInteraction),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.btn_ok),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.W900,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebugLine(label: String, value: String) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun ExpressiveInfoDialog(title: String, message: String, onDismiss: () -> Unit) {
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
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.W900,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.W500,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onDismiss,
                    interactionSource = interaction,
                    modifier = Modifier
                        .align(Alignment.End)
                        .expressiveBounce(interaction),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = stringResource(R.string.btn_ok),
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
