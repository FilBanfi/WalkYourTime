package com.filbanfi.walkyourtime.ui.main

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.filbanfi.walkyourtime.R
import com.filbanfi.walkyourtime.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkYourTimeApp(
    todaySteps: Int,
    remainingMinutes: Long,
    stepsPerMinuteRatio: Int,
    isBlockingEnabled: Boolean,
    onStepsPerMinuteChange: (Int) -> Unit,
    onToggleBlocking: () -> Unit,
    onOpenSettings: () -> Unit,
    tutorialStep: Int = 6, // 6 = Done
    onTutorialNext: () -> Unit = {},
    onTutorialSkip: (() -> Unit)? = null
) {
    // Positioning for tutorial highlights
    var ratioCardBounds by remember { mutableStateOf(Rect.Zero) }
    var settingsButtonBounds by remember { mutableStateOf(Rect.Zero) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.W900,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    actions = {
                        val settingsBtnInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = onOpenSettings,
                            interactionSource = settingsBtnInteraction,
                            modifier = Modifier
                                .onGloballyPositioned { 
                                    settingsButtonBounds = it.boundsInRoot()
                                }
                                .expressiveBounce(settingsBtnInteraction)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.settings_title)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { padding ->
            WalkYourTimeContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                todaySteps = todaySteps,
                remainingMinutes = remainingMinutes,
                stepsPerMinuteRatio = stepsPerMinuteRatio,
                isBlockingEnabled = isBlockingEnabled,
                onStepsPerMinuteChange = onStepsPerMinuteChange,
                onToggleBlocking = onToggleBlocking,
                onRatioCardPositioned = { ratioCardBounds = it }
            )
        }

        /* Tutorial temporarily disabled / commented out
        if (tutorialStep in 1..2) {
            com.filbanfi.walkyourtime.ui.tutorial.WalkYourTimeTutorialOverlay(
                step = tutorialStep,
                targetBounds = when (tutorialStep) {
                    1 -> ratioCardBounds
                    2 -> settingsButtonBounds
                    else -> Rect.Zero
                },
                isCircle = tutorialStep == 2,
                onNext = onTutorialNext,
                onSkip = onTutorialSkip
            )
        }
        */
    }
}
@Composable
private fun WalkYourTimeContent(
    modifier: Modifier = Modifier,
    todaySteps: Int,
    remainingMinutes: Long,
    stepsPerMinuteRatio: Int,
    isBlockingEnabled: Boolean,
    onStepsPerMinuteChange: (Int) -> Unit,
    onToggleBlocking: () -> Unit,
    onRatioCardPositioned: (Rect) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val animationsEnabled = LocalExpressiveAnimationsEnabled.current

    // ─── MOTION: VALUES ──────────────────────────────────────────────────────

    val animatedSteps by animateIntAsState(
        targetValue = todaySteps,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "steps"
    )

    var lastSteps by remember { mutableIntStateOf(todaySteps) }
    var jumperTrigger by remember { mutableStateOf(false) }
    
    LaunchedEffect(todaySteps) {
        if (todaySteps > lastSteps && animationsEnabled) {
            jumperTrigger = true
            delay(300)
            jumperTrigger = false
        }
        lastSteps = todaySteps
    }

    val jumperOffset by animateDpAsState(
        targetValue = if (jumperTrigger) (-32).dp else 0.dp,
        animationSpec = spring(Spring.DampingRatioHighBouncy, Spring.StiffnessLow),
        label = "jumperOffset"
    )

    val animatedMinutes by animateIntAsState(
        targetValue = remainingMinutes.coerceAtLeast(0L).toInt(),
        animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow),
        label = "remainingMinutes"
    )

    val isLowTime = remainingMinutes in 1..5
    val infiniteTransition = rememberInfiniteTransition(label = "heroPulse")
    val pulseScale by if (isLowTime && animationsEnabled) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = EmphasizedEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ── HERO CARD ────────────────────────────────────────────────────────
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .scale(pulseScale),
            shape = MaterialTheme.shapes.extraLarge,
            color = if (isLowTime) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f) 
                    else MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
            tonalElevation = if (isLowTime) 0.dp else 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isLeonida = LocalIsLeonidaTheme.current
                val heroDrawable = if (isLeonida) R.drawable.main_hero_leonida else R.drawable.main_hero
                Image(
                    painter = painterResource(heroDrawable),
                    contentDescription = null,
                    modifier = Modifier
                        .height(180.dp)
                        .padding(bottom = 24.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = stringResource(R.string.main_remaining_time_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.W700
                )

                val timeColor by animateColorAsState(
                    targetValue = if (remainingMinutes > 5L) MaterialTheme.colorScheme.primary
                                 else if (remainingMinutes > 0L) MaterialTheme.colorScheme.error
                                 else MaterialTheme.colorScheme.outline,
                    label = "timeColor"
                )

                AnimatedContent(
                    targetState = formatTimeDisplay(animatedMinutes),
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(500, easing = EmphasizedDecelerate)) { h -> -h } + fadeIn())
                            .togetherWith(slideOutVertically(animationSpec = tween(500, easing = EmphasizedAccelerate)) { h -> h } + fadeOut())
                    },
                    label = "timeDisplay"
                ) { displayText ->
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.displayMedium,
                        color = timeColor,
                        fontWeight = FontWeight.W900,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (remainingMinutes > 0L) stringResource(R.string.main_remaining_time_subtitle) else stringResource(R.string.no_time_left),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (remainingMinutes > 0L) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.W500,
                    textAlign = TextAlign.Center
                )
            }
        }

        // ── STEPS CARD ───────────────────────────────────────────────────────
        val stepsCardInteraction = remember { MutableInteractionSource() }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .expressiveBounce(stepsCardInteraction)
                .clickable(
                    interactionSource = stepsCardInteraction,
                    indication = null,
                    onClick = {}
                ),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.main_steps_today_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.W700
                    )
                    Text(
                        text = "%,d".format(animatedSteps),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.W900
                    )
                }
                Text(
                    text = "🚶",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.offset(y = jumperOffset)
                )
            }
        }

        // ── FORMULA CARD ─────────────────────────────────────────────────────
        val sliderInteraction = remember { MutableInteractionSource() }
        val isDragging by sliderInteraction.collectIsDraggedAsState()
        var visualSliderValue by remember { mutableFloatStateOf(stepsPerMinuteRatio.toFloat()) }
        
        LaunchedEffect(stepsPerMinuteRatio) {
            if (!isDragging) {
                if (animationsEnabled) {
                    animate(
                        initialValue = visualSliderValue,
                        targetValue = stepsPerMinuteRatio.toFloat(),
                        animationSpec = tween(durationMillis = 500, easing = EmphasizedEasing)
                    ) { value, _ -> visualSliderValue = value }
                } else {
                    visualSliderValue = stepsPerMinuteRatio.toFloat()
                }
            }
        }

        val ratioScale by animateFloatAsState(
            targetValue = if (isDragging) 1.2f else 1f,
            animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
            label = "ratioScale"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { onRatioCardPositioned(it.boundsInRoot()) },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = stringResource(R.string.main_ratio_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.W700,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.main_ratio_value, stepsPerMinuteRatio),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.W900,
                        maxLines = 1,
                        modifier = Modifier.scale(ratioScale)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Slider(
                    value = if (isDragging) stepsPerMinuteRatio.toFloat() else visualSliderValue,
                    onValueChange = { 
                        visualSliderValue = it
                        if (it.toInt() != stepsPerMinuteRatio) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onStepsPerMinuteChange(it.toInt()) 
                    },
                    valueRange = 1f..300f,
                    interactionSource = sliderInteraction,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.main_ratio_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.W500
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

private fun formatTimeDisplay(minutes: Int): String {
    if (minutes <= 0) return "0 min"
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}min" else "${m}min"
}
