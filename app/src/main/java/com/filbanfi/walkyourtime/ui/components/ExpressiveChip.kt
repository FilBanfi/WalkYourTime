package com.filbanfi.walkyourtime.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.filbanfi.walkyourtime.ui.motion.AppMotion
import com.filbanfi.walkyourtime.ui.theme.ExpressiveShapes

@Composable
fun ExpressiveChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val chipScale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = AppMotion.component,
        label = "chipScale"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else Color.Transparent,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
        label = "chipBackground"
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
        label = "chipContent"
    )

    val borderColor by animateColorAsState(
        targetValue = if (selected) Color.Transparent
        else MaterialTheme.colorScheme.outline,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
        label = "chipBorder"
    )

    Row(
        modifier = modifier
            .height(32.dp)
            .clip(ExpressiveShapes.small)
            .background(backgroundColor)
            .border(1.dp, borderColor, ExpressiveShapes.small)
            .scale(chipScale)
            .selectable(
                selected = selected,
                role = Role.Checkbox,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )

        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                fadeIn(animationSpec = AppMotion.micro) +
                        scaleIn(initialScale = 0.5f, animationSpec = AppMotion.micro) togetherWith
                        fadeOut(animationSpec = AppMotion.micro)
            },
            label = "chipCheckmark"
        ) { isSelected ->
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
