package com.filbanfi.walkyourtime.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.filbanfi.walkyourtime.ui.motion.AppMotion
import com.filbanfi.walkyourtime.ui.motion.ExpressiveEasing

@Composable
fun AnimatedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = imageVector,
        transitionSpec = {
            fadeIn(tween(AppMotion.DURATION_COMPONENT.toInt(), easing = ExpressiveEasing.EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = 0.7f,
                    animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f)
                ) togetherWith
                fadeOut(tween((AppMotion.DURATION_COMPONENT / 2).toInt()))
        },
        label = "iconMorph"
    ) { targetIcon ->
        Icon(imageVector = targetIcon, contentDescription = contentDescription, modifier = modifier)
    }
}
