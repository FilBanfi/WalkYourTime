package com.filbanfi.walkyourtime.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.filbanfi.walkyourtime.ui.theme.expressiveBounce

@Composable
fun ExpressiveFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String?
) {
    val interactionSource = remember { MutableInteractionSource() }

    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.expressiveBounce(interactionSource),
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}
