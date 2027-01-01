package com.filbanfi.walkyourtime.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.filbanfi.walkyourtime.ui.theme.ExpressiveShapes

data class SegmentedItem(
    val label: String,
    val icon: ImageVector? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ExpressiveSegmentedButton(
    items: List<T>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemLabels: List<String> = items.map { it.toString() },
    itemIcons: List<ImageVector?> = List(items.size) { null }
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        items.forEachIndexed { index, item ->
            SegmentedButton(
                selected = index == selectedIndex,
                onClick = { onItemSelected(index) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = items.size,
                    baseShape = ExpressiveShapes.medium
                ),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    activeBorderColor = MaterialTheme.colorScheme.outline,
                    inactiveBorderColor = MaterialTheme.colorScheme.outline
                ),
                icon = {
                    itemIcons[index]?.let { icon ->
                        SegmentedButtonDefaults.Icon(active = index == selectedIndex) {
                            androidx.compose.material3.Icon(
                                imageVector = icon,
                                contentDescription = null
                            )
                        }
                    }
                }
            ) {
                Text(
                    text = itemLabels[index],
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
