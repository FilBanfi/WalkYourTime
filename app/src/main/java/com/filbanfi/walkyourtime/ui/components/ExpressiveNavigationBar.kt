package com.filbanfi.walkyourtime.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.filbanfi.walkyourtime.ui.motion.AppMotion
import com.filbanfi.walkyourtime.ui.theme.ExpressiveShapes

data class NavItem(
    val icon: ImageVector,
    val label: String
)

private const val WIDTH_BREAKPOINT_DP = 600
private val DOCK_HEIGHT = 72.dp
private val RAIL_WIDTH = 80.dp
private val ITEM_SIZE = 56.dp
private val ICON_SIZE = 24.dp

@Composable
fun ExpressiveAdaptiveNav(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val isWide = maxWidth >= WIDTH_BREAKPOINT_DP.dp

        if (isWide) {
            ExpressiveNavRail(
                items = items,
                selectedIndex = selectedIndex,
                onItemSelected = onItemSelected
            )
        } else {
            ExpressiveNavDock(
                items = items,
                selectedIndex = selectedIndex,
                onItemSelected = onItemSelected
            )
        }
    }
}

@Composable
private fun ExpressiveNavDock(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Surface(
        shape = ExpressiveShapes.extraLarge,
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(DOCK_HEIGHT)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .selectableGroup()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                DockItem(
                    item = item,
                    selected = index == selectedIndex,
                    isDark = isDark,
                    isHorizontal = true,
                    onClick = { onItemSelected(index) }
                )
            }
        }
    }
}

@Composable
private fun ExpressiveNavRail(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Surface(
        shape = ExpressiveShapes.extraLarge,
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxHeight()
            .width(RAIL_WIDTH)
            .padding(vertical = 16.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .selectableGroup()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEachIndexed { index, item ->
                DockItem(
                    item = item,
                    selected = index == selectedIndex,
                    isDark = isDark,
                    isHorizontal = false,
                    onClick = { onItemSelected(index) }
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    item: NavItem,
    selected: Boolean,
    isDark: Boolean,
    isHorizontal: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    val containerColor = when {
        !selected -> Color.Transparent
        isDark -> scheme.primary
        else -> scheme.surfaceContainer
    }

    val contentColor = when {
        !selected -> LocalContentColor.current
        isDark -> scheme.onPrimary
        else -> scheme.onSurface
    }

    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = AppMotion.micro,
        label = "navIconScale"
    )

    val itemSpring = spring<androidx.compose.ui.unit.IntSize>(
        dampingRatio = 0.45f,
        stiffness = 400f
    )

    Row(
        modifier = Modifier
            .then(if (isHorizontal) Modifier.height(ITEM_SIZE) else Modifier.width(ITEM_SIZE))
            .clip(ExpressiveShapes.extraLarge)
            .background(containerColor)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .defaultMinSize(minWidth = ITEM_SIZE, minHeight = ITEM_SIZE)
            .padding(
                horizontal = if (isHorizontal && selected) 16.dp else 12.dp,
                vertical = if (!isHorizontal && selected) 16.dp else 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isHorizontal) Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally) else Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = if (selected) null else item.label,
            tint = contentColor,
            modifier = Modifier
                .size(ICON_SIZE)
                .scale(iconScale)
        )

        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(animationSpec = AppMotion.micro) +
                    if (isHorizontal) expandHorizontally(
                        animationSpec = itemSpring,
                        clip = false
                    ) else expandVertically(
                        animationSpec = itemSpring,
                        clip = false
                    ),
            exit = fadeOut(animationSpec = AppMotion.micro) +
                    if (isHorizontal) shrinkHorizontally(
                        animationSpec = itemSpring,
                        clip = false
                    ) else shrinkVertically(
                        animationSpec = itemSpring,
                        clip = false
                    )
        ) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}
