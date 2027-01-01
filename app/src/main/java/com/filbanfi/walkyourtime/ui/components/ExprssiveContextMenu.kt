package com.filbanfi.walkyourtime.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset

@Composable
fun ExpressiveContextMenu(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(DpOffset.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onLongPress = { pressPosition ->
                    with(density) {
                        offset = DpOffset(pressPosition.x.toDp(), pressPosition.y.toDp())
                    }
                    expanded = true
                }
            )
        }
    ) {
        if (expanded) {
            ExpressiveDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                offset = offset
            ) {
                content()
            }
        }
    }
}
