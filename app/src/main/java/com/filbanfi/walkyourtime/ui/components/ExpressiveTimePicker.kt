package com.filbanfi.walkyourtime.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.filbanfi.walkyourtime.ui.theme.ExpressiveShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveTimePickerDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit = { Text("Select time", style = MaterialTheme.typography.labelLarge) },
    timePickerState: TimePickerState = rememberTimePickerState(),
    dismissButton: @Composable (() -> Unit)? = null
) {
    if (visible) {
        TimePickerDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
            title = title,
            modifier = modifier,
            shape = ExpressiveShapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    clockDialColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    clockDialSelectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    clockDialUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    selectorColor = MaterialTheme.colorScheme.primary,
                    timeSelectorSelectedContainerColor = MaterialTheme.colorScheme.primary,
                    timeSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    timeSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primary,
                    periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    periodSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    periodSelectorUnselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    periodSelectorBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}
