package com.filbanfi.walkyourtime.ui.tutorial

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filbanfi.walkyourtime.ui.theme.expressiveBounce

/**
 * Spotlighting Tutorial Overlay (Material 3 Expressive Design Pack)
 */
@Composable
fun ExpressiveTutorialOverlay(
    step: Int,
    totalSteps: Int = 5,
    title: String,
    description: String,
    actionText: String = "Next",
    targetBounds: Rect = Rect.Zero,
    isCircle: Boolean = false,
    onNext: () -> Unit,
    onSkip: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val infiniteTransition = rememberInfiniteTransition(label = "targetBreathing")
    val breatheAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheAlpha"
    )
    val breatheSpread by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheSpread"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    var cardHeightPx by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(alpha = 0.99f)
            .background(Color.Black.copy(alpha = 0.82f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .drawWithContent {
                drawContent()

                if (targetBounds != Rect.Zero && targetBounds.width > 0 && targetBounds.height > 0) {
                    val paddingPx = 8.dp.toPx()
                    val spreadPx = breatheSpread.dp.toPx()

                    if (isCircle) {
                        val baseRadius = (targetBounds.width.coerceAtLeast(targetBounds.height) / 2f) + paddingPx
                        drawCircle(
                            color = primaryColor.copy(alpha = breatheAlpha * 0.4f),
                            center = targetBounds.center,
                            radius = baseRadius + spreadPx + 4.dp.toPx()
                        )
                        drawCircle(
                            color = Color.Transparent,
                            center = targetBounds.center,
                            radius = baseRadius,
                            blendMode = BlendMode.Clear
                        )
                        drawCircle(
                            color = primaryColor.copy(alpha = breatheAlpha),
                            center = targetBounds.center,
                            radius = baseRadius,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                        )
                    } else {
                        val left = targetBounds.left - paddingPx
                        val top = targetBounds.top - paddingPx
                        val width = targetBounds.width + (paddingPx * 2f)
                        val height = targetBounds.height + (paddingPx * 2f)
                        val corner = 22.dp.toPx()
                        drawRoundRect(
                            color = primaryColor.copy(alpha = breatheAlpha * 0.35f),
                            topLeft = Offset(left - spreadPx, top - spreadPx),
                            size = Size(width + spreadPx * 2f, height + spreadPx * 2f),
                            cornerRadius = CornerRadius(corner + spreadPx)
                        )
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = Size(width, height),
                            cornerRadius = CornerRadius(corner),
                            blendMode = BlendMode.Clear
                        )
                        drawRoundRect(
                            color = primaryColor.copy(alpha = breatheAlpha),
                            topLeft = Offset(left, top),
                            size = Size(width, height),
                            cornerRadius = CornerRadius(corner),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                        )
                    }
                }
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenWidthDp = maxWidth
            val screenHeightDp = maxHeight
            val screenHeightPx = with(density) { screenHeightDp.toPx() }

            val clearancePx = with(density) { 16.dp.toPx() }
            val edgeMarginPx = with(density) { 12.dp.toPx() }

            val spotTop = if (targetBounds != Rect.Zero) targetBounds.top else 0f
            val spotBottom = if (targetBounds != Rect.Zero) targetBounds.bottom else 0f

            val spaceAbovePx = (spotTop - clearancePx - edgeMarginPx).coerceAtLeast(0f)
            val spaceBelowPx = (screenHeightPx - spotBottom - clearancePx - edgeMarginPx).coerceAtLeast(0f)

            val cardNeededPx = (cardHeightPx + with(density) { 8.dp.toPx() }).coerceAtLeast(1f)

            val showBelow = when {
                targetBounds == Rect.Zero -> true
                spaceBelowPx >= cardNeededPx -> true
                spaceAbovePx >= cardNeededPx -> false
                else -> spaceBelowPx >= spaceAbovePx
            }

            val hPadding: Dp = when {
                screenWidthDp < 340.dp -> 12.dp
                screenWidthDp < 400.dp -> 16.dp
                else -> 20.dp
            }

            val vEdge = 12.dp

            val availableSpacePx = if (showBelow) spaceBelowPx else spaceAbovePx
            val availableForCardDp: Dp = if (targetBounds == Rect.Zero) {
                (screenHeightDp * 0.45f).coerceIn(160.dp, 360.dp)
            } else {
                val measuredDp = with(density) { availableSpacePx.toDp() }
                measuredDp.coerceIn(140.dp, screenHeightDp * 0.7f)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(if (showBelow) Alignment.BottomCenter else Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = hPadding)
                    .padding(
                        top = if (showBelow) 4.dp else vEdge,
                        bottom = if (showBelow) vEdge else 4.dp
                    )
                    .heightIn(max = availableForCardDp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp,
                    border = BorderStroke(
                        1.5.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { cardHeightPx = it.height }
                ) {
                    val isCompact = screenHeightDp < 600.dp
                    val hInner = if (screenWidthDp < 360.dp) 16.dp else 24.dp
                    val vInner = if (isCompact) 14.dp else 24.dp

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = hInner, vertical = vInner)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "$step / $totalSteps",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.W900,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    )
                                )
                            }

                            if (onSkip != null && step < totalSteps) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onSkip()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Skip",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.W700,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(if (isCompact) 10.dp else 16.dp))

                        Text(
                            text = title,
                            style = if (isCompact) MaterialTheme.typography.titleMedium
                                    else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.W900,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = if (isCompact) 22.sp else 28.sp
                        )

                        Spacer(Modifier.height(if (isCompact) 4.dp else 8.dp))

                        Text(
                            text = description,
                            style = if (isCompact) MaterialTheme.typography.bodySmall
                                    else MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.W500,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = if (isCompact) 18.sp else 22.sp
                        )

                        Spacer(Modifier.height(if (isCompact) 14.dp else 24.dp))

                        val buttonInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNext()
                            },
                            interactionSource = buttonInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompact) 48.dp else 56.dp)
                                .expressiveBounce(buttonInteraction),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = actionText,
                                    style = if (isCompact) MaterialTheme.typography.labelLarge
                                            else MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.W900,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (step == totalSteps) Icons.Default.Check
                                                  else Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkYourTimeTutorialOverlay(
    step: Int,
    totalSteps: Int = 5,
    title: String,
    description: String,
    actionText: String = "Next",
    targetBounds: Rect = Rect.Zero,
    isCircle: Boolean = false,
    onNext: () -> Unit,
    onSkip: (() -> Unit)? = null
) {
    ExpressiveTutorialOverlay(
        step = step,
        totalSteps = totalSteps,
        title = title,
        description = description,
        actionText = actionText,
        targetBounds = targetBounds,
        isCircle = isCircle,
        onNext = onNext,
        onSkip = onSkip
    )
}
