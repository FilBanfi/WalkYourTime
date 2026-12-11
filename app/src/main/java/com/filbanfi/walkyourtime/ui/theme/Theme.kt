package com.filbanfi.walkyourtime.ui.theme

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.filbanfi.walkyourtime.R
import kotlinx.coroutines.delay

// ─── MOTION: M3 EXPRESSIVE EASING ──────────────────────────────────────────

val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

val LocalExpressiveAnimationsEnabled = staticCompositionLocalOf { true }

fun Modifier.expressiveBounce(interactionSource: MutableInteractionSource): Modifier = composed {
    val isEnabled = LocalExpressiveAnimationsEnabled.current
    if (!isEnabled) return@composed this

    val isPressed by interactionSource.collectIsPressedAsState()
    var tapTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            tapTrigger = true
        } else {
            delay(150)
            tapTrigger = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed || tapTrigger) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 700f
        ),
        label = "expressiveScale"
    )

    this.scale(scale)
}

fun Modifier.expressiveClickable(
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
): Modifier = composed {
    var clickTrigger by remember { mutableStateOf(false) }
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isPressed, clickTrigger) {
        if (isPressed) {
            clickTrigger = true
        } else {
            delay(150)
            clickTrigger = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed || clickTrigger) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 700f
        ),
        label = "expressiveClickScale"
    )

    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                clickTrigger = true
                onClick()
            }
        )
}

// ─── SHAPES ──────────────────────────────────────────────────────────────────

val WalkYourTimeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// ─── COLOR SCHEMES ───────────────────────────────────────────────────────────

// 1. Ethereal
val EtherealMintScheme = lightColorScheme(
    primary = Mint_Primary, onPrimary = Mint_OnPrimary, primaryContainer = Mint_PrimaryContainer, onPrimaryContainer = Mint_OnPrimaryContainer,
    secondary = Mint_Secondary, onSecondary = Mint_OnSecondary, secondaryContainer = Mint_SecondaryContainer, onSecondaryContainer = Mint_OnSecondaryContainer,
    tertiary = Mint_Tertiary, onTertiary = Mint_OnTertiary, tertiaryContainer = Mint_TertiaryContainer, onTertiaryContainer = Mint_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = Mint_Background, surface = Mint_Surface, surfaceVariant = Mint_SurfaceVariant, onSurface = Mint_OnSurface,
    onSurfaceVariant = Mint_OnSurfaceVariant, outline = Mint_Outline
)

val EtherealNoonScheme = darkColorScheme(
    primary = Night_Primary, onPrimary = Night_OnPrimary, primaryContainer = Night_PrimaryContainer, onPrimaryContainer = Night_OnPrimaryContainer,
    secondary = Night_Secondary, onSecondary = Night_OnSecondary, secondaryContainer = Night_SecondaryContainer, onSecondaryContainer = Night_OnSecondaryContainer,
    tertiary = Night_Tertiary, onTertiary = Night_OnTertiary, tertiaryContainer = Night_TertiaryContainer, onTertiaryContainer = Night_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = Night_Background, surface = Night_Surface, surfaceVariant = Night_SurfaceVariant, onSurface = Night_OnSurface,
    onSurfaceVariant = Night_OnSurfaceVariant, outline = Night_Outline
)

val EtherealVoidScheme = darkColorScheme(
    primary = Void_Primary, onPrimary = Void_OnPrimary, primaryContainer = Void_PrimaryContainer, onPrimaryContainer = Void_OnPrimaryContainer,
    secondary = Void_Secondary, onSecondary = Void_OnSecondary, secondaryContainer = Void_SecondaryContainer, onSecondaryContainer = Void_OnSecondaryContainer,
    tertiary = Void_Tertiary, onTertiary = Void_OnTertiary, tertiaryContainer = Void_TertiaryContainer, onTertiaryContainer = Void_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = Void_Background, surface = Void_Surface, surfaceVariant = Void_SurfaceVariant, onSurface = Void_OnSurface,
    onSurfaceVariant = Void_OnSurfaceVariant, outline = Void_Outline
)

// 2. High Accessibility
val HighAccessibilityDarkScheme = darkColorScheme(
    primary = Clarity_Primary, onPrimary = Clarity_OnPrimary, primaryContainer = Clarity_PrimaryContainer, onPrimaryContainer = Clarity_OnPrimaryContainer,
    secondary = Clarity_Secondary, onSecondary = Clarity_OnSecondary, secondaryContainer = Clarity_SecondaryContainer, onSecondaryContainer = Clarity_OnSecondaryContainer,
    tertiary = Clarity_Tertiary, onTertiary = Clarity_OnTertiary, tertiaryContainer = Clarity_TertiaryContainer, onTertiaryContainer = Clarity_OnTertiaryContainer,
    error = Clarity_Error, onError = Clarity_OnError, errorContainer = Clarity_ErrorContainer, onErrorContainer = Clarity_OnErrorContainer,
    background = Clarity_Background, surface = Clarity_Surface, surfaceVariant = Clarity_SurfaceVariant, onSurface = Clarity_OnSurface,
    onSurfaceVariant = Clarity_OnSurfaceVariant, outline = Clarity_Outline
)

val HighAccessibilityLightScheme = lightColorScheme(
    primary = ClarityLight_Primary, onPrimary = ClarityLight_OnPrimary, primaryContainer = ClarityLight_PrimaryContainer, onPrimaryContainer = ClarityLight_OnPrimaryContainer,
    secondary = ClarityLight_Secondary, onSecondary = ClarityLight_OnSecondary, secondaryContainer = ClarityLight_SecondaryContainer, onSecondaryContainer = ClarityLight_OnSecondaryContainer,
    tertiary = ClarityLight_Tertiary, onTertiary = ClarityLight_OnTertiary, tertiaryContainer = ClarityLight_TertiaryContainer, onTertiaryContainer = ClarityLight_OnTertiaryContainer,
    error = ClarityLight_Error, onError = ClarityLight_OnError, errorContainer = ClarityLight_ErrorContainer, onErrorContainer = ClarityLight_OnErrorContainer,
    background = ClarityLight_Background, surface = ClarityLight_Surface, surfaceVariant = ClarityLight_SurfaceVariant, onSurface = ClarityLight_OnSurface,
    onSurfaceVariant = ClarityLight_OnSurfaceVariant, outline = ClarityLight_Outline
)

// 3. BETA
val BetaDarkScheme = darkColorScheme(
    primary = BetaDark_Primary, onPrimary = BetaDark_OnPrimary, primaryContainer = BetaDark_PrimaryContainer, onPrimaryContainer = BetaDark_OnPrimaryContainer,
    secondary = BetaDark_Secondary, onSecondary = BetaDark_OnSecondary, secondaryContainer = BetaDark_SecondaryContainer, onSecondaryContainer = BetaDark_OnSecondaryContainer,
    tertiary = BetaDark_Tertiary, onTertiary = BetaDark_OnTertiary, tertiaryContainer = BetaDark_TertiaryContainer, onTertiaryContainer = BetaDark_OnTertiaryContainer,
    error = BetaDark_Error, onError = BetaDark_OnError, errorContainer = BetaDark_ErrorContainer, onErrorContainer = BetaDark_OnErrorContainer,
    background = BetaDark_Background, surface = BetaDark_Surface, surfaceVariant = BetaDark_SurfaceVariant, onSurface = BetaDark_OnSurface,
    onSurfaceVariant = BetaDark_OnSurfaceVariant, outline = BetaDark_Outline
)

val BetaDayScheme = lightColorScheme(
    primary = BetaLight_Primary, onPrimary = BetaLight_OnPrimary, primaryContainer = BetaLight_PrimaryContainer, onPrimaryContainer = BetaLight_OnPrimaryContainer,
    secondary = BetaLight_Secondary, onSecondary = BetaLight_OnSecondary, secondaryContainer = BetaLight_SecondaryContainer, onSecondaryContainer = BetaLight_OnSecondaryContainer,
    tertiary = BetaLight_Tertiary, onTertiary = BetaLight_OnTertiary, tertiaryContainer = BetaLight_TertiaryContainer, onTertiaryContainer = BetaLight_OnTertiaryContainer,
    error = BetaLight_Error, onError = BetaLight_OnError, errorContainer = BetaLight_ErrorContainer, onErrorContainer = BetaLight_OnErrorContainer,
    background = BetaLight_Background, surface = BetaLight_Surface, surfaceVariant = BetaLight_SurfaceVariant, onSurface = BetaLight_OnSurface,
    onSurfaceVariant = BetaLight_OnSurfaceVariant, outline = BetaLight_Outline
)

// 4. Sunset Amber
val SunsetLightScheme = lightColorScheme(
    primary = SunsetLight_Primary, onPrimary = SunsetLight_OnPrimary, primaryContainer = SunsetLight_PrimaryContainer, onPrimaryContainer = SunsetLight_OnPrimaryContainer,
    secondary = SunsetLight_Secondary, onSecondary = SunsetLight_OnSecondary, secondaryContainer = SunsetLight_SecondaryContainer, onSecondaryContainer = SunsetLight_OnSecondaryContainer,
    tertiary = SunsetLight_Tertiary, onTertiary = SunsetLight_OnTertiary, tertiaryContainer = SunsetLight_TertiaryContainer, onTertiaryContainer = SunsetLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = SunsetLight_Background, surface = SunsetLight_Surface, surfaceVariant = SunsetLight_SurfaceVariant, onSurface = SunsetLight_OnSurface,
    onSurfaceVariant = SunsetLight_OnSurfaceVariant, outline = SunsetLight_Outline
)

val SunsetDarkScheme = darkColorScheme(
    primary = SunsetDark_Primary, onPrimary = SunsetDark_OnPrimary, primaryContainer = SunsetDark_PrimaryContainer, onPrimaryContainer = SunsetDark_OnPrimaryContainer,
    secondary = SunsetDark_Secondary, onSecondary = SunsetDark_OnSecondary, secondaryContainer = SunsetDark_SecondaryContainer, onSecondaryContainer = SunsetDark_OnSecondaryContainer,
    tertiary = SunsetDark_Tertiary, onTertiary = SunsetDark_OnTertiary, tertiaryContainer = SunsetDark_TertiaryContainer, onTertiaryContainer = SunsetDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = SunsetDark_Background, surface = SunsetDark_Surface, surfaceVariant = SunsetDark_SurfaceVariant, onSurface = SunsetDark_OnSurface,
    onSurfaceVariant = SunsetDark_OnSurfaceVariant, outline = SunsetDark_Outline
)

val SunsetVoidScheme = darkColorScheme(
    primary = SunsetVoid_Primary, onPrimary = SunsetVoid_OnPrimary, primaryContainer = SunsetVoid_PrimaryContainer, onPrimaryContainer = SunsetVoid_OnPrimaryContainer,
    secondary = SunsetDark_Secondary, onSecondary = SunsetDark_OnSecondary, secondaryContainer = SunsetDark_SecondaryContainer, onSecondaryContainer = SunsetDark_OnSecondaryContainer,
    tertiary = SunsetDark_Tertiary, onTertiary = SunsetDark_OnTertiary, tertiaryContainer = SunsetDark_TertiaryContainer, onTertiaryContainer = SunsetDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = SunsetVoid_Background, surface = SunsetVoid_Surface, surfaceVariant = SunsetVoid_SurfaceVariant, onSurface = SunsetDark_OnSurface,
    onSurfaceVariant = SunsetDark_OnSurfaceVariant, outline = SunsetVoid_Outline
)

// 5. Ocean Deep
val OceanLightScheme = lightColorScheme(
    primary = OceanLight_Primary, onPrimary = OceanLight_OnPrimary, primaryContainer = OceanLight_PrimaryContainer, onPrimaryContainer = OceanLight_OnPrimaryContainer,
    secondary = OceanLight_Secondary, onSecondary = OceanLight_OnSecondary, secondaryContainer = OceanLight_SecondaryContainer, onSecondaryContainer = OceanLight_OnSecondaryContainer,
    tertiary = OceanLight_Tertiary, onTertiary = OceanLight_OnTertiary, tertiaryContainer = OceanLight_TertiaryContainer, onTertiaryContainer = OceanLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = OceanLight_Background, surface = OceanLight_Surface, surfaceVariant = OceanLight_SurfaceVariant, onSurface = OceanLight_OnSurface,
    onSurfaceVariant = OceanLight_OnSurfaceVariant, outline = OceanLight_Outline
)

val OceanDarkScheme = darkColorScheme(
    primary = OceanDark_Primary, onPrimary = OceanDark_OnPrimary, primaryContainer = OceanDark_PrimaryContainer, onPrimaryContainer = OceanDark_OnPrimaryContainer,
    secondary = OceanDark_Secondary, onSecondary = OceanDark_OnSecondary, secondaryContainer = OceanDark_SecondaryContainer, onSecondaryContainer = OceanDark_OnSecondaryContainer,
    tertiary = OceanDark_Tertiary, onTertiary = OceanDark_OnTertiary, tertiaryContainer = OceanDark_TertiaryContainer, onTertiaryContainer = OceanDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = OceanDark_Background, surface = OceanDark_Surface, surfaceVariant = OceanDark_SurfaceVariant, onSurface = OceanDark_OnSurface,
    onSurfaceVariant = OceanDark_OnSurfaceVariant, outline = OceanDark_Outline
)

val OceanVoidScheme = darkColorScheme(
    primary = OceanVoid_Primary, onPrimary = OceanVoid_OnPrimary, primaryContainer = OceanVoid_PrimaryContainer, onPrimaryContainer = OceanVoid_OnPrimaryContainer,
    secondary = OceanDark_Secondary, onSecondary = OceanDark_OnSecondary, secondaryContainer = OceanDark_SecondaryContainer, onSecondaryContainer = OceanDark_OnSecondaryContainer,
    tertiary = OceanDark_Tertiary, onTertiary = OceanDark_OnTertiary, tertiaryContainer = OceanDark_TertiaryContainer, onTertiaryContainer = OceanDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = OceanVoid_Background, surface = OceanVoid_Surface, surfaceVariant = OceanVoid_SurfaceVariant, onSurface = OceanDark_OnSurface,
    onSurfaceVariant = OceanDark_OnSurfaceVariant, outline = OceanVoid_Outline
)

// 6. Cyber Neon
val CyberLightScheme = lightColorScheme(
    primary = CyberLight_Primary, onPrimary = CyberLight_OnPrimary, primaryContainer = CyberLight_PrimaryContainer, onPrimaryContainer = CyberLight_OnPrimaryContainer,
    secondary = CyberLight_Secondary, onSecondary = CyberLight_OnSecondary, secondaryContainer = CyberLight_SecondaryContainer, onSecondaryContainer = CyberLight_OnSecondaryContainer,
    tertiary = CyberLight_Tertiary, onTertiary = CyberLight_OnTertiary, tertiaryContainer = CyberLight_TertiaryContainer, onTertiaryContainer = CyberLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = CyberLight_Background, surface = CyberLight_Surface, surfaceVariant = CyberLight_SurfaceVariant, onSurface = CyberLight_OnSurface,
    onSurfaceVariant = CyberLight_OnSurfaceVariant, outline = CyberLight_Outline
)

val CyberDarkScheme = darkColorScheme(
    primary = CyberDark_Primary, onPrimary = CyberDark_OnPrimary, primaryContainer = CyberDark_PrimaryContainer, onPrimaryContainer = CyberDark_OnPrimaryContainer,
    secondary = CyberDark_Secondary, onSecondary = CyberDark_OnSecondary, secondaryContainer = CyberDark_SecondaryContainer, onSecondaryContainer = CyberDark_OnSecondaryContainer,
    tertiary = CyberDark_Tertiary, onTertiary = CyberDark_OnTertiary, tertiaryContainer = CyberDark_TertiaryContainer, onTertiaryContainer = CyberDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = CyberDark_Background, surface = CyberDark_Surface, surfaceVariant = CyberDark_SurfaceVariant, onSurface = CyberDark_OnSurface,
    onSurfaceVariant = CyberDark_OnSurfaceVariant, outline = CyberDark_Outline
)

val CyberVoidScheme = darkColorScheme(
    primary = CyberVoid_Primary, onPrimary = CyberVoid_OnPrimary, primaryContainer = CyberVoid_PrimaryContainer, onPrimaryContainer = CyberVoid_OnPrimaryContainer,
    secondary = CyberDark_Secondary, onSecondary = CyberDark_OnSecondary, secondaryContainer = CyberDark_SecondaryContainer, onSecondaryContainer = CyberDark_OnSecondaryContainer,
    tertiary = CyberDark_Tertiary, onTertiary = CyberDark_OnTertiary, tertiaryContainer = CyberDark_TertiaryContainer, onTertiaryContainer = CyberDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = CyberVoid_Background, surface = CyberVoid_Surface, surfaceVariant = CyberVoid_SurfaceVariant, onSurface = CyberDark_OnSurface,
    onSurfaceVariant = CyberDark_OnSurfaceVariant, outline = CyberVoid_Outline
)

// 7. Crimson Rose
val CrimsonLightScheme = lightColorScheme(
    primary = CrimsonLight_Primary, onPrimary = CrimsonLight_OnPrimary, primaryContainer = CrimsonLight_PrimaryContainer, onPrimaryContainer = CrimsonLight_OnPrimaryContainer,
    secondary = CrimsonLight_Secondary, onSecondary = CrimsonLight_OnSecondary, secondaryContainer = CrimsonLight_SecondaryContainer, onSecondaryContainer = CrimsonLight_OnSecondaryContainer,
    tertiary = CrimsonLight_Tertiary, onTertiary = CrimsonLight_OnTertiary, tertiaryContainer = CrimsonLight_TertiaryContainer, onTertiaryContainer = CrimsonLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = CrimsonLight_Background, surface = CrimsonLight_Surface, surfaceVariant = CrimsonLight_SurfaceVariant, onSurface = CrimsonLight_OnSurface,
    onSurfaceVariant = CrimsonLight_OnSurfaceVariant, outline = CrimsonLight_Outline
)

val CrimsonDarkScheme = darkColorScheme(
    primary = CrimsonDark_Primary, onPrimary = CrimsonDark_OnPrimary, primaryContainer = CrimsonDark_PrimaryContainer, onPrimaryContainer = CrimsonDark_OnPrimaryContainer,
    secondary = CrimsonDark_Secondary, onSecondary = CrimsonDark_OnSecondary, secondaryContainer = CrimsonDark_SecondaryContainer, onSecondaryContainer = CrimsonDark_OnSecondaryContainer,
    tertiary = CrimsonDark_Tertiary, onTertiary = CrimsonDark_OnTertiary, tertiaryContainer = CrimsonDark_TertiaryContainer, onTertiaryContainer = CrimsonDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = CrimsonDark_Background, surface = CrimsonDark_Surface, surfaceVariant = CrimsonDark_SurfaceVariant, onSurface = CrimsonDark_OnSurface,
    onSurfaceVariant = CrimsonDark_OnSurfaceVariant, outline = CrimsonDark_Outline
)

val CrimsonVoidScheme = darkColorScheme(
    primary = CrimsonVoid_Primary, onPrimary = CrimsonVoid_OnPrimary, primaryContainer = CrimsonVoid_PrimaryContainer, onPrimaryContainer = CrimsonVoid_OnPrimaryContainer,
    secondary = CrimsonDark_Secondary, onSecondary = CrimsonDark_OnSecondary, secondaryContainer = CrimsonDark_SecondaryContainer, onSecondaryContainer = CrimsonDark_OnSecondaryContainer,
    tertiary = CrimsonDark_Tertiary, onTertiary = CrimsonDark_OnTertiary, tertiaryContainer = CrimsonDark_TertiaryContainer, onTertiaryContainer = CrimsonDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = CrimsonVoid_Background, surface = CrimsonVoid_Surface, surfaceVariant = CrimsonVoid_SurfaceVariant, onSurface = CrimsonDark_OnSurface,
    onSurfaceVariant = CrimsonDark_OnSurfaceVariant, outline = CrimsonVoid_Outline
)

// 8. Nordic Frost
val FrostLightScheme = lightColorScheme(
    primary = FrostLight_Primary, onPrimary = FrostLight_OnPrimary, primaryContainer = FrostLight_PrimaryContainer, onPrimaryContainer = FrostLight_OnPrimaryContainer,
    secondary = FrostLight_Secondary, onSecondary = FrostLight_OnSecondary, secondaryContainer = FrostLight_SecondaryContainer, onSecondaryContainer = FrostLight_OnSecondaryContainer,
    tertiary = FrostLight_Tertiary, onTertiary = FrostLight_OnTertiary, tertiaryContainer = FrostLight_TertiaryContainer, onTertiaryContainer = FrostLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = FrostLight_Background, surface = FrostLight_Surface, surfaceVariant = FrostLight_SurfaceVariant, onSurface = FrostLight_OnSurface,
    onSurfaceVariant = FrostLight_OnSurfaceVariant, outline = FrostLight_Outline
)

val FrostDarkScheme = darkColorScheme(
    primary = FrostDark_Primary, onPrimary = FrostDark_OnPrimary, primaryContainer = FrostDark_PrimaryContainer, onPrimaryContainer = FrostDark_OnPrimaryContainer,
    secondary = FrostDark_Secondary, onSecondary = FrostDark_OnSecondary, secondaryContainer = FrostDark_SecondaryContainer, onSecondaryContainer = FrostDark_OnSecondaryContainer,
    tertiary = FrostDark_Tertiary, onTertiary = FrostDark_OnTertiary, tertiaryContainer = FrostDark_TertiaryContainer, onTertiaryContainer = FrostDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = FrostDark_Background, surface = FrostDark_Surface, surfaceVariant = FrostDark_SurfaceVariant, onSurface = FrostDark_OnSurface,
    onSurfaceVariant = FrostDark_OnSurfaceVariant, outline = FrostDark_Outline
)

val FrostVoidScheme = darkColorScheme(
    primary = FrostVoid_Primary, onPrimary = FrostVoid_OnPrimary, primaryContainer = FrostVoid_PrimaryContainer, onPrimaryContainer = FrostVoid_OnPrimaryContainer,
    secondary = FrostDark_Secondary, onSecondary = FrostDark_OnSecondary, secondaryContainer = FrostDark_SecondaryContainer, onSecondaryContainer = FrostDark_OnSecondaryContainer,
    tertiary = FrostDark_Tertiary, onTertiary = FrostDark_OnTertiary, tertiaryContainer = FrostDark_TertiaryContainer, onTertiaryContainer = FrostDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = FrostVoid_Background, surface = FrostVoid_Surface, surfaceVariant = FrostVoid_SurfaceVariant, onSurface = FrostDark_OnSurface,
    onSurfaceVariant = FrostDark_OnSurfaceVariant, outline = FrostVoid_Outline
)

// 9. Warm Mocha
val MochaLightScheme = lightColorScheme(
    primary = MochaLight_Primary, onPrimary = MochaLight_OnPrimary, primaryContainer = MochaLight_PrimaryContainer, onPrimaryContainer = MochaLight_OnPrimaryContainer,
    secondary = MochaLight_Secondary, onSecondary = MochaLight_OnSecondary, secondaryContainer = MochaLight_SecondaryContainer, onSecondaryContainer = MochaLight_OnSecondaryContainer,
    tertiary = MochaLight_Tertiary, onTertiary = MochaLight_OnTertiary, tertiaryContainer = MochaLight_TertiaryContainer, onTertiaryContainer = MochaLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = MochaLight_Background, surface = MochaLight_Surface, surfaceVariant = MochaLight_SurfaceVariant, onSurface = MochaLight_OnSurface,
    onSurfaceVariant = MochaLight_OnSurfaceVariant, outline = MochaLight_Outline
)

val MochaDarkScheme = darkColorScheme(
    primary = MochaDark_Primary, onPrimary = MochaDark_OnPrimary, primaryContainer = MochaDark_PrimaryContainer, onPrimaryContainer = MochaDark_OnPrimaryContainer,
    secondary = MochaDark_Secondary, onSecondary = MochaDark_OnSecondary, secondaryContainer = MochaDark_SecondaryContainer, onSecondaryContainer = MochaDark_OnSecondaryContainer,
    tertiary = MochaDark_Tertiary, onTertiary = MochaDark_OnTertiary, tertiaryContainer = MochaDark_TertiaryContainer, onTertiaryContainer = MochaDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = MochaDark_Background, surface = MochaDark_Surface, surfaceVariant = MochaDark_SurfaceVariant, onSurface = MochaDark_OnSurface,
    onSurfaceVariant = MochaDark_OnSurfaceVariant, outline = MochaDark_Outline
)

val MochaVoidScheme = darkColorScheme(
    primary = MochaVoid_Primary, onPrimary = MochaVoid_OnPrimary, primaryContainer = MochaVoid_PrimaryContainer, onPrimaryContainer = MochaVoid_OnPrimaryContainer,
    secondary = MochaDark_Secondary, onSecondary = MochaDark_OnSecondary, secondaryContainer = MochaDark_SecondaryContainer, onSecondaryContainer = MochaDark_OnSecondaryContainer,
    tertiary = MochaDark_Tertiary, onTertiary = MochaDark_OnTertiary, tertiaryContainer = MochaDark_TertiaryContainer, onTertiaryContainer = MochaDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = MochaVoid_Background, surface = MochaVoid_Surface, surfaceVariant = MochaVoid_SurfaceVariant, onSurface = MochaDark_OnSurface,
    onSurfaceVariant = MochaDark_OnSurfaceVariant, outline = MochaVoid_Outline
)

// 10. Minimal Ink
val InkLightScheme = lightColorScheme(
    primary = InkLight_Primary, onPrimary = InkLight_OnPrimary, primaryContainer = InkLight_PrimaryContainer, onPrimaryContainer = InkLight_OnPrimaryContainer,
    secondary = InkLight_Secondary, onSecondary = InkLight_OnSecondary, secondaryContainer = InkLight_SecondaryContainer, onSecondaryContainer = InkLight_OnSecondaryContainer,
    tertiary = InkLight_Tertiary, onTertiary = InkLight_OnTertiary, tertiaryContainer = InkLight_TertiaryContainer, onTertiaryContainer = InkLight_OnTertiaryContainer,
    error = ErrorRed, onError = OnErrorRed, errorContainer = ErrorContainerRed, onErrorContainer = OnErrorContainerRed,
    background = InkLight_Background, surface = InkLight_Surface, surfaceVariant = InkLight_SurfaceVariant, onSurface = InkLight_OnSurface,
    onSurfaceVariant = InkLight_OnSurfaceVariant, outline = InkLight_Outline
)

val InkDarkScheme = darkColorScheme(
    primary = InkDark_Primary, onPrimary = InkDark_OnPrimary, primaryContainer = InkDark_PrimaryContainer, onPrimaryContainer = InkDark_OnPrimaryContainer,
    secondary = InkDark_Secondary, onSecondary = InkDark_OnSecondary, secondaryContainer = InkDark_SecondaryContainer, onSecondaryContainer = InkDark_OnSecondaryContainer,
    tertiary = InkDark_Tertiary, onTertiary = InkDark_OnTertiary, tertiaryContainer = InkDark_TertiaryContainer, onTertiaryContainer = InkDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = InkDark_Background, surface = InkDark_Surface, surfaceVariant = InkDark_SurfaceVariant, onSurface = InkDark_OnSurface,
    onSurfaceVariant = InkDark_OnSurfaceVariant, outline = InkDark_Outline
)

val InkVoidScheme = darkColorScheme(
    primary = InkVoid_Primary, onPrimary = InkVoid_OnPrimary, primaryContainer = InkVoid_PrimaryContainer, onPrimaryContainer = InkVoid_OnPrimaryContainer,
    secondary = InkDark_Secondary, onSecondary = InkDark_OnSecondary, secondaryContainer = InkDark_SecondaryContainer, onSecondaryContainer = InkDark_OnSecondaryContainer,
    tertiary = InkDark_Tertiary, onTertiary = InkDark_OnTertiary, tertiaryContainer = InkDark_TertiaryContainer, onTertiaryContainer = InkDark_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = InkVoid_Background, surface = InkVoid_Surface, surfaceVariant = InkVoid_SurfaceVariant, onSurface = InkVoid_Primary,
    onSurfaceVariant = InkDark_OnSurfaceVariant, outline = InkVoid_Outline
)

// 12. Leonida (GTA VI / Vice City Fluo)
val LeonidaScheme = darkColorScheme(
    primary = Leonida_Primary, onPrimary = Leonida_OnPrimary, primaryContainer = Leonida_PrimaryContainer, onPrimaryContainer = Leonida_OnPrimaryContainer,
    secondary = Leonida_Secondary, onSecondary = Leonida_OnSecondary, secondaryContainer = Leonida_SecondaryContainer, onSecondaryContainer = Leonida_OnSecondaryContainer,
    tertiary = Leonida_Tertiary, onTertiary = Leonida_OnTertiary, tertiaryContainer = Leonida_TertiaryContainer, onTertiaryContainer = Leonida_OnTertiaryContainer,
    error = ErrorRedDark, onError = OnErrorRedDark, errorContainer = ErrorContainerRedDark, onErrorContainer = OnErrorContainerRedDark,
    background = Leonida_Background, surface = Leonida_Surface, surfaceVariant = Leonida_SurfaceVariant, onSurface = Leonida_OnSurface,
    onSurfaceVariant = Leonida_OnSurfaceVariant, outline = Leonida_Outline
)

val LocalIsLeonidaTheme = staticCompositionLocalOf { false }



// ─── THEME MODELS & CATALOG ──────────────────────────────────────────────────

enum class ThemeModeType {
    LIGHT,
    DARK,
    OLED,
    AUTO,
    AUTO_OLED
}

data class ThemeVariant(
    val id: Int,
    val modeType: ThemeModeType,
    val nameRes: Int,
    val fallbackName: String
)

data class ThemeFamily(
    val key: String,
    val titleRes: Int,
    val fallbackTitle: String,
    val accentColor: Color,
    val isMonet: Boolean = false,
    val variants: List<ThemeVariant>
)

val ThemeFamilies: List<ThemeFamily> = listOf(
    // 1. Ethereal (Original preserved)
    ThemeFamily(
        key = "ethereal",
        titleRes = R.string.theme_family_ethereal,
        fallbackTitle = "Ethereal",
        accentColor = Mint_Primary,
        variants = listOf(
            ThemeVariant(1, ThemeModeType.LIGHT, R.string.theme_variant_mint, "Mint"),
            ThemeVariant(2, ThemeModeType.DARK, R.string.theme_variant_noon, "Noon"),
            ThemeVariant(3, ThemeModeType.OLED, R.string.theme_variant_void, "Void"),
            ThemeVariant(0, ThemeModeType.AUTO, R.string.theme_variant_auto_noon, "Auto (Noon)"),
            ThemeVariant(15, ThemeModeType.AUTO_OLED, R.string.theme_variant_auto_void, "Auto (Void)")
        )
    ),

    // 2. High Accessibility (Original Dark + New Ultra Light)
    ThemeFamily(
        key = "accessibility",
        titleRes = R.string.theme_family_accessibility,
        fallbackTitle = "High Accessibility",
        accentColor = Clarity_Primary,
        variants = listOf(
            ThemeVariant(16, ThemeModeType.LIGHT, R.string.theme_variant_clarity_light, "Light"),
            ThemeVariant(4, ThemeModeType.DARK, R.string.theme_variant_clarity_dark, "Ultra Dark"),
            ThemeVariant(17, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto")
        )
    ),

    // 3. BETA (Original preserved)
    ThemeFamily(
        key = "beta",
        titleRes = R.string.theme_family_beta,
        fallbackTitle = "BETA",
        accentColor = BetaDark_Primary,
        variants = listOf(
            ThemeVariant(11, ThemeModeType.LIGHT, R.string.theme_variant_beta_day, "Day"),
            ThemeVariant(10, ThemeModeType.DARK, R.string.theme_variant_beta_night, "Night"),
            ThemeVariant(9, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto")
        )
    ),

    // 4. Monet (Dynamic Material You)
    ThemeFamily(
        key = "monet",
        titleRes = R.string.theme_family_monet,
        fallbackTitle = "Monet",
        accentColor = Color(0xFF6750A4),
        isMonet = true,
        variants = listOf(
            ThemeVariant(13, ThemeModeType.LIGHT, R.string.theme_mode_light, "Light"),
            ThemeVariant(14, ThemeModeType.DARK, R.string.theme_mode_dark, "Dark"),
            ThemeVariant(12, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto")
        )
    ),

    // 5. Sunset Amber
    ThemeFamily(
        key = "sunset",
        titleRes = R.string.theme_family_sunset,
        fallbackTitle = "Sunset Amber",
        accentColor = Sunset_Accent,
        variants = listOf(
            ThemeVariant(41, ThemeModeType.LIGHT, R.string.theme_variant_aurora, "Aurora"),
            ThemeVariant(42, ThemeModeType.DARK, R.string.theme_variant_dusk, "Dusk"),
            ThemeVariant(43, ThemeModeType.OLED, R.string.theme_variant_solar_void, "Solar Void"),
            ThemeVariant(40, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(44, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 6. Ocean Deep
    ThemeFamily(
        key = "ocean",
        titleRes = R.string.theme_family_ocean,
        fallbackTitle = "Ocean Deep",
        accentColor = Ocean_Accent,
        variants = listOf(
            ThemeVariant(31, ThemeModeType.LIGHT, R.string.theme_variant_laguna, "Laguna"),
            ThemeVariant(32, ThemeModeType.DARK, R.string.theme_variant_abyss, "Abyss"),
            ThemeVariant(33, ThemeModeType.OLED, R.string.theme_variant_trench_void, "Trench Void"),
            ThemeVariant(30, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(34, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 7. Cyber Neon
    ThemeFamily(
        key = "cyber",
        titleRes = R.string.theme_family_cyber,
        fallbackTitle = "Cyber Neon",
        accentColor = Cyber_Accent,
        variants = listOf(
            ThemeVariant(51, ThemeModeType.LIGHT, R.string.theme_variant_iris, "Iris"),
            ThemeVariant(52, ThemeModeType.DARK, R.string.theme_variant_neon_night, "Neon Night"),
            ThemeVariant(53, ThemeModeType.OLED, R.string.theme_variant_cyber_void, "Cyber Void"),
            ThemeVariant(50, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(54, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 8. Crimson Rose
    ThemeFamily(
        key = "crimson",
        titleRes = R.string.theme_family_crimson,
        fallbackTitle = "Crimson Rose",
        accentColor = Crimson_Accent,
        variants = listOf(
            ThemeVariant(61, ThemeModeType.LIGHT, R.string.theme_variant_blush, "Blush"),
            ThemeVariant(62, ThemeModeType.DARK, R.string.theme_variant_ruby, "Ruby"),
            ThemeVariant(63, ThemeModeType.OLED, R.string.theme_variant_ruby_void, "Ruby Void"),
            ThemeVariant(60, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(64, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 9. Nordic Frost
    ThemeFamily(
        key = "frost",
        titleRes = R.string.theme_family_frost,
        fallbackTitle = "Nordic Frost",
        accentColor = Frost_Accent,
        variants = listOf(
            ThemeVariant(71, ThemeModeType.LIGHT, R.string.theme_variant_glacier, "Glacier"),
            ThemeVariant(72, ThemeModeType.DARK, R.string.theme_variant_polar, "Polar"),
            ThemeVariant(73, ThemeModeType.OLED, R.string.theme_variant_frost_void, "Frost Void"),
            ThemeVariant(70, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(74, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 10. Warm Mocha
    ThemeFamily(
        key = "mocha",
        titleRes = R.string.theme_family_mocha,
        fallbackTitle = "Warm Mocha",
        accentColor = Mocha_Accent,
        variants = listOf(
            ThemeVariant(81, ThemeModeType.LIGHT, R.string.theme_variant_latte, "Latte"),
            ThemeVariant(82, ThemeModeType.DARK, R.string.theme_variant_espresso, "Espresso"),
            ThemeVariant(83, ThemeModeType.OLED, R.string.theme_variant_espresso_void, "Espresso Void"),
            ThemeVariant(80, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(84, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 11. Minimal Ink
    ThemeFamily(
        key = "ink",
        titleRes = R.string.theme_family_ink,
        fallbackTitle = "Minimal Ink",
        accentColor = Ink_Accent,
        variants = listOf(
            ThemeVariant(21, ThemeModeType.LIGHT, R.string.theme_variant_paper, "Paper"),
            ThemeVariant(22, ThemeModeType.DARK, R.string.theme_variant_graphite, "Graphite"),
            ThemeVariant(23, ThemeModeType.OLED, R.string.theme_variant_ink_void, "Ink Void"),
            ThemeVariant(20, ThemeModeType.AUTO, R.string.theme_mode_auto, "Auto"),
            ThemeVariant(24, ThemeModeType.AUTO_OLED, R.string.theme_mode_auto_oled, "Auto OLED")
        )
    ),

    // 12. Leonida
    ThemeFamily(
        key = "leonida",
        titleRes = R.string.theme_family_leonida,
        fallbackTitle = "Leonida",
        accentColor = Leonida_Accent,
        variants = listOf(
            ThemeVariant(110, ThemeModeType.AUTO, R.string.theme_variant_vice_city, "Vice City")
        )
    )
)

/** Maps any legacy ID to its modern equivalent. */
fun normalizeThemeId(rawId: Int): Int = when (rawId) {
    5 -> 22 // legacy Ink Focus -> Minimal Ink Dark
    6 -> 22 // legacy Forest Nature -> Minimal Ink Dark
    7 -> 82 // legacy Forest Craft -> Warm Mocha Dark
    8 -> 22 // legacy Code -> Minimal Ink Dark
    in 90..94 -> 22 // removed Cyber Code -> Minimal Ink Dark
    in 100..104 -> 22 // removed Forest Nature -> Minimal Ink Dark
    else -> rawId
}

/** Finds the ThemeFamily that contains the given theme variant ID. */
fun findThemeFamilyForId(id: Int): ThemeFamily {
    val normId = normalizeThemeId(id)
    return ThemeFamilies.find { family ->
        family.variants.any { it.id == normId }
    } ?: ThemeFamilies.first()
}

/** Finds the specific ThemeVariant for the given ID. */
fun findVariantForId(id: Int): ThemeVariant {
    val normId = normalizeThemeId(id)
    for (family in ThemeFamilies) {
        val found = family.variants.find { it.id == normId }
        if (found != null) return found
    }
    return ThemeFamilies.first().variants.first()
}

/** Finds the best matching variant within a family for a given mode type. */
fun findEquivalentVariant(family: ThemeFamily, modeType: ThemeModeType): ThemeVariant {
    // Exact match
    family.variants.find { it.modeType == modeType }?.let { return it }

    // Fallbacks if OLED or AUTO_OLED are not available in family
    return when (modeType) {
        ThemeModeType.OLED -> family.variants.find { it.modeType == ThemeModeType.DARK }
            ?: family.variants.first()
        ThemeModeType.AUTO_OLED -> family.variants.find { it.modeType == ThemeModeType.AUTO }
            ?: family.variants.first()
        ThemeModeType.DARK -> family.variants.find { it.modeType == ThemeModeType.OLED }
            ?: family.variants.first()
        ThemeModeType.LIGHT -> family.variants.first()
        ThemeModeType.AUTO -> family.variants.first()
    }
}

// ─── THEME ENGINE ────────────────────────────────────────────────────────────

@Composable
fun WalkYourTimeTheme(
    themeMode: Int = 0,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemInDark = isSystemInDarkTheme()
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val effectiveId = normalizeThemeId(themeMode)

    val colorScheme = when (effectiveId) {
        // ── 1. Ethereal ──
        0 -> if (systemInDark) EtherealNoonScheme else EtherealMintScheme
        1 -> EtherealMintScheme
        2 -> EtherealNoonScheme
        3 -> EtherealVoidScheme
        15 -> if (systemInDark) EtherealVoidScheme else EtherealMintScheme

        // ── 2. High Accessibility ──
        4 -> HighAccessibilityDarkScheme
        16 -> HighAccessibilityLightScheme
        17 -> if (systemInDark) HighAccessibilityDarkScheme else HighAccessibilityLightScheme

        // ── 3. BETA ──
        9 -> if (systemInDark) BetaDarkScheme else BetaDayScheme
        10 -> BetaDarkScheme
        11 -> BetaDayScheme

        // ── 4. Monet ──
        12 -> if (supportsDynamic) {
            if (systemInDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (systemInDark) EtherealNoonScheme else EtherealMintScheme
        }
        13 -> if (supportsDynamic) dynamicLightColorScheme(context) else EtherealMintScheme
        14 -> if (supportsDynamic) dynamicDarkColorScheme(context) else EtherealNoonScheme

        // ── 5. Minimal Ink ──
        20 -> if (systemInDark) InkDarkScheme else InkLightScheme
        21 -> InkLightScheme
        22 -> InkDarkScheme
        23 -> InkVoidScheme
        24 -> if (systemInDark) InkVoidScheme else InkLightScheme

        // ── 6. Ocean Deep ──
        30 -> if (systemInDark) OceanDarkScheme else OceanLightScheme
        31 -> OceanLightScheme
        32 -> OceanDarkScheme
        33 -> OceanVoidScheme
        34 -> if (systemInDark) OceanVoidScheme else OceanLightScheme

        // ── 7. Sunset Amber ──
        40 -> if (systemInDark) SunsetDarkScheme else SunsetLightScheme
        41 -> SunsetLightScheme
        42 -> SunsetDarkScheme
        43 -> SunsetVoidScheme
        44 -> if (systemInDark) SunsetVoidScheme else SunsetLightScheme

        // ── 8. Cyber Neon ──
        50 -> if (systemInDark) CyberDarkScheme else CyberLightScheme
        51 -> CyberLightScheme
        52 -> CyberDarkScheme
        53 -> CyberVoidScheme
        54 -> if (systemInDark) CyberVoidScheme else CyberLightScheme

        // ── 9. Crimson Rose ──
        60 -> if (systemInDark) CrimsonDarkScheme else CrimsonLightScheme
        61 -> CrimsonLightScheme
        62 -> CrimsonDarkScheme
        63 -> CrimsonVoidScheme
        64 -> if (systemInDark) CrimsonVoidScheme else CrimsonLightScheme

        // ── 10. Nordic Frost ──
        70 -> if (systemInDark) FrostDarkScheme else FrostLightScheme
        71 -> FrostLightScheme
        72 -> FrostDarkScheme
        73 -> FrostVoidScheme
        74 -> if (systemInDark) FrostVoidScheme else FrostLightScheme

        // ── 11. Warm Mocha ──
        80 -> if (systemInDark) MochaDarkScheme else MochaLightScheme
        81 -> MochaLightScheme
        82 -> MochaDarkScheme
        83 -> MochaVoidScheme
        84 -> if (systemInDark) MochaVoidScheme else MochaLightScheme

        // ── 12. Leonida (GTA VI) ──
        110 -> LeonidaScheme

        else -> if (systemInDark) EtherealNoonScheme else EtherealMintScheme
    }

    val isLeonida = effectiveId == 110

    // High Accessibility themes disable bouncy animations for better accessibility
    val animationsEnabled = effectiveId != 4 && effectiveId != 16 && effectiveId != 17

    CompositionLocalProvider(
        LocalExpressiveAnimationsEnabled provides animationsEnabled,
        LocalIsLeonidaTheme provides isLeonida
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = WalkYourTimeShapes,
            content = content
        )
    }
}
