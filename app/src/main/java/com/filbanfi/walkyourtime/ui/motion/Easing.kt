package com.filbanfi.walkyourtime.ui.motion

import androidx.compose.animation.core.CubicBezierEasing

/**
 * Material 3 Expressive Easing Curves
 */
object ExpressiveEasing {

    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardDecelerate = CubicBezierEasing(0f, 0f, 0f, 1f)
    val StandardAccelerate = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val Playful = CubicBezierEasing(0.1f, 0.8f, 0.2f, 1.2f)
}
