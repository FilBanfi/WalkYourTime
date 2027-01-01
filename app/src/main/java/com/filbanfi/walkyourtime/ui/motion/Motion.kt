package com.filbanfi.walkyourtime.ui.motion

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Material 3 Expressive Motion Tokens
 */
object AppMotion {

    val micro: SpringSpec<Float> = spring(
        dampingRatio = 0.55f,
        stiffness = Spring.StiffnessMedium
    )

    val component: SpringSpec<Float> = spring(
        dampingRatio = 0.45f,
        stiffness = 400f
    )

    val page: SpringSpec<Float> = spring(
        dampingRatio = 0.6f,
        stiffness = 250f
    )

    val large: SpringSpec<Float> = spring(
        dampingRatio = 0.65f,
        stiffness = 180f
    )

    val playful: SpringSpec<Float> = spring(
        dampingRatio = 0.4f,
        stiffness = 350f
    )

    const val DURATION_MICRO = 100L
    const val DURATION_COMPONENT = 200L
    const val DURATION_PAGE = 300L
    const val DURATION_LARGE = 400L
    const val STAGGER_DELAY = 40L
}
