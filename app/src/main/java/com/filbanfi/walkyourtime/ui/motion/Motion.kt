package com.filbanfi.walkyourtime.ui.motion

import androidx.compose.animation.core.*

/**
 * Motion tokens per Material 3 Expressive (WalkYourTime 2.0)
 */
object AppMotion {
    val micro = spring<Float>(
        dampingRatio = 0.75f,
        stiffness = 400f
    )

    val component = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = 250f
    )

    val page = spring<Float>(
        dampingRatio = 0.8f,
        stiffness = 150f
    )

    val playful = spring<Float>(
        dampingRatio = 0.55f,
        stiffness = 200f
    )

    const val STAGGER_DELAY = 50L
}
