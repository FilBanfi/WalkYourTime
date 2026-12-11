package com.filbanfi.walkyourtime.ui.onboarding

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.filbanfi.walkyourtime.R
import com.filbanfi.walkyourtime.ui.theme.*

// ─── ROM BRAND DETECTION ──────────────────────────────────────────────────────

private enum class RomBrand(
    val displayNameRes: Int,
    val step1Res: Int,
    val step2Res: Int,
    val step3Res: Int,
    val noteRes: Int? = null
) {
    SAMSUNG(
        R.string.brand_samsung,
        R.string.acc_step_samsung_1,
        R.string.acc_step_samsung_2,
        R.string.acc_step_samsung_3
    ),
    XIAOMI(
        R.string.brand_xiaomi,
        R.string.acc_step_xiaomi_1,
        R.string.acc_step_xiaomi_2,
        R.string.acc_step_xiaomi_3,
        R.string.acc_note_xiaomi
    ),
    HUAWEI(
        R.string.brand_huawei,
        R.string.acc_step_huawei_1,
        R.string.acc_step_huawei_2,
        R.string.acc_step_huawei_3
    ),
    ONEPLUS(
        R.string.brand_oneplus,
        R.string.acc_step_oneplus_1,
        R.string.acc_step_oneplus_2,
        R.string.acc_step_oneplus_3
    ),
    OPPO(
        R.string.brand_oppo,
        R.string.acc_step_oppo_1,
        R.string.acc_step_oppo_2,
        R.string.acc_step_oppo_3
    ),
    VIVO(
        R.string.brand_vivo,
        R.string.acc_step_vivo_1,
        R.string.acc_step_vivo_2,
        R.string.acc_step_vivo_3
    ),
    MOTOROLA(
        R.string.brand_motorola,
        R.string.acc_step_motorola_1,
        R.string.acc_step_motorola_2,
        R.string.acc_step_motorola_3
    ),
    SONY(
        R.string.brand_sony,
        R.string.acc_step_sony_1,
        R.string.acc_step_sony_2,
        R.string.acc_step_sony_3
    ),
    STOCK(
        R.string.brand_stock,
        R.string.acc_step_stock_1,
        R.string.acc_step_stock_2,
        R.string.acc_step_stock_3
    )
}

private fun detectRomBrand(): RomBrand {
    val manufacturer = Build.MANUFACTURER.lowercase()
    val brand = Build.BRAND.lowercase()
    return when {
        "samsung" in manufacturer || "samsung" in brand -> RomBrand.SAMSUNG
        "xiaomi" in manufacturer || "xiaomi" in brand || "poco" in brand || "redmi" in brand -> RomBrand.XIAOMI
        "huawei" in manufacturer || "huawei" in brand || "honor" in brand -> RomBrand.HUAWEI
        "oneplus" in manufacturer || "oneplus" in brand -> RomBrand.ONEPLUS
        "oppo" in manufacturer || "oppo" in brand || "realme" in brand -> RomBrand.OPPO
        "vivo" in manufacturer || "vivo" in brand -> RomBrand.VIVO
        "motorola" in manufacturer || "motorola" in brand -> RomBrand.MOTOROLA
        "sony" in manufacturer || "sony" in brand -> RomBrand.SONY
        else -> RomBrand.STOCK
    }
}

// ─── SCREENS ─────────────────────────────────────────────────────────────────

@Composable
fun OnboardingWelcomeScreen(onNext: () -> Unit) {
    OnboardingScaffold(
        heroImageRes = R.drawable.onboarding_welcome_hero,
        title = stringResource(R.string.onboarding_welcome_title),
        description = stringResource(R.string.onboarding_welcome_description),
        primaryButtonText = stringResource(R.string.onboarding_next),
        onPrimaryClick = onNext
    )
}

@Composable
fun OnboardingPermissionScreen(
    titleRes: Int,
    descriptionRes: Int,
    heroImageRes: Int,
    buttonTextRes: Int,
    onRequestPermission: () -> Unit,
    onPermissionAlreadyGranted: () -> Unit
) {
    val isAccessibility = titleRes == R.string.onboarding_accessibility_title

    OnboardingScaffold(
        heroImageRes = heroImageRes,
        title = stringResource(titleRes),
        description = stringResource(descriptionRes),
        primaryButtonText = stringResource(buttonTextRes),
        onPrimaryClick = onRequestPermission,
        secondaryButtonText = stringResource(R.string.onboarding_already_done),
        onSecondaryClick = onPermissionAlreadyGranted,
        extraContent = {
            if (isAccessibility) {
                Spacer(modifier = Modifier.height(32.dp))
                AccessibilityInstructionCard()
            }
        }
    )
}

@Composable
private fun AccessibilityInstructionCard() {
    val detectedBrand = remember { detectRomBrand() }
    var selectedBrand by remember { mutableStateOf(detectedBrand) }
    val isAutoDetected = selectedBrand == detectedBrand && detectedBrand != RomBrand.STOCK

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Header ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = stringResource(R.string.onboarding_accessibility_guide_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.W900,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (isAutoDetected) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Smartphone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.onboarding_acc_auto_detected),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.W700,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // ── Brand chip selector ──────────────────────────────────────────
            Text(
                text = stringResource(R.string.onboarding_acc_brand_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.W500
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RomBrand.values().forEach { brand ->
                    val isSelected = selectedBrand == brand
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedBrand = brand },
                        label = {
                            Text(
                                text = stringResource(brand.displayNameRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.W900 else FontWeight.W600
                            )
                        }
                    )
                }
            }

            // ── Steps ────────────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InstructionLine(stringResource(selectedBrand.step1Res))
                InstructionLine(stringResource(selectedBrand.step2Res))
                InstructionLine(stringResource(selectedBrand.step3Res))
            }

            // ── Optional brand-specific note ─────────────────────────────────
            selectedBrand.noteRes?.let { noteRes ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = stringResource(noteRes),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.W600,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InstructionLine(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.W700,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth()
        )
    }
}

@Composable
fun OnboardingPrivacyScreen(
    heroImageRes: Int,
    titleRes: Int,
    descriptionRes: Int,
    onViewPrivacyPolicy: () -> Unit,
    onAccept: () -> Unit
) {
    OnboardingScaffold(
        heroImageRes = heroImageRes,
        title = stringResource(titleRes),
        description = stringResource(descriptionRes),
        primaryButtonText = stringResource(R.string.onboarding_accept_privacy),
        onPrimaryClick = onAccept,
        extraContent = {
            Spacer(modifier = Modifier.height(24.dp))
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = onViewPrivacyPolicy,
                interactionSource = interaction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .expressiveBounce(interaction),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.onboarding_view_privacy),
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
    )
}

@Composable
fun OnboardingReadyScreen(
    heroImageRes: Int,
    titleRes: Int,
    descriptionRes: Int,
    onStart: () -> Unit
) {
    OnboardingScaffold(
        heroImageRes = heroImageRes,
        title = stringResource(titleRes),
        description = stringResource(descriptionRes),
        primaryButtonText = stringResource(R.string.onboarding_start_app),
        onPrimaryClick = onStart
    )
}

// ─── SHARED SCAFFOLD ─────────────────────────────────────────────────────────

@Composable
private fun OnboardingScaffold(
    heroImageRes: Int,
    title: String,
    description: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    extraContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    val animationsEnabled = LocalExpressiveAnimationsEnabled.current
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable Content
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 32.dp)
                    .padding(top = 64.dp, bottom = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Image
                var visible by remember { mutableStateOf(!animationsEnabled) }
                LaunchedEffect(Unit) { visible = true }

                androidx.compose.animation.AnimatedVisibility(
                    visible = visible,
                    enter = scaleIn(animationSpec = tween(700, easing = EmphasizedDecelerate)) + fadeIn(tween(500))
                ) {
                    Image(
                        painter = painterResource(heroImageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.W900,
                    textAlign = TextAlign.Center,
                    lineHeight = MaterialTheme.typography.displayMedium.lineHeight * 0.95
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.3,
                    fontWeight = FontWeight.W500
                )

                extraContent?.invoke(this)
            }

            // ── Persistent scroll indicator ───────────────────────────────────
            // Visible whenever there's still content below (not near the bottom)
            val showScrollIndicator by remember {
                derivedStateOf {
                    scrollState.maxValue > 0 && scrollState.value < scrollState.maxValue - 80
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollIndicator,
                enter = fadeIn(animationSpec = tween(400)),
                exit = fadeOut(animationSpec = tween(300)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Gradient fade + bouncing arrow + hint text
                val surfaceColor = MaterialTheme.colorScheme.surface
                val primaryColor = MaterialTheme.colorScheme.primary

                val infiniteTransition = rememberInfiniteTransition(label = "scrollHint")
                val arrowOffset by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = if (animationsEnabled) 8f else 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "arrowBounce"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    surfaceColor.copy(alpha = 0.72f),
                                    surfaceColor.copy(alpha = 0.95f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .offset { IntOffset(0, arrowOffset.dp.roundToPx()) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = stringResource(R.string.onboarding_scroll_hint),
                            tint = primaryColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.onboarding_scroll_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor.copy(alpha = 0.85f),
                            fontWeight = FontWeight.W700,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Fixed Bottom Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.extraLarge.copy(
                bottomStart = CornerSize(0.dp),
                bottomEnd = CornerSize(0.dp)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SpringButton(
                    text = primaryButtonText,
                    onClick = onPrimaryClick
                )

                if (secondaryButtonText != null && onSecondaryClick != null) {
                    TextButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = secondaryButtonText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.W700
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AccessibilityConsentDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        )
    ) {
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
                    text = stringResource(R.string.accessibility_dialog_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.W900,
                    color = MaterialTheme.colorScheme.primary
                )

                val rawMessage = stringResource(R.string.accessibility_dialog_message)
                val sections = remember(rawMessage) {
                    rawMessage.split("\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                }

                if (sections.isNotEmpty()) {
                    Text(
                        text = sections.first(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.W600,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        sections.drop(1).forEach { section ->
                            val cleanSection = section
                                .removePrefix("•")
                                .removePrefix("&#8226;")
                                .trim()

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.W900,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = cleanSection,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.W600,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.35
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = rawMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.W500,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
                    )
                }

                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm()
                    },
                    enabled = true,
                    interactionSource = interaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .expressiveBounce(interaction),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.accessibility_dialog_confirm),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.W900,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.accessibility_dialog_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.W700,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SpringButton(
    text: String,
    onClick: () -> Unit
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
            .height(72.dp)
            .expressiveBounce(interaction),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        tonalElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.W900,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

