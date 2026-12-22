package com.tulibun.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.tulibun.app.R
import java.time.YearMonth

@Composable
fun MonthPickerDialog(month: YearMonth, onDismiss: () -> Unit, onSelect: (YearMonth) -> Unit) {
    var selected by remember(month) { mutableStateOf(month) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.month_picker_title)) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = { selected = selected.minusMonths(1) }) { Text(stringResource(R.string.settings_back_arrow), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium) }
                Text(stringResource(R.string.month_year_label, selected.monthValue, selected.year), style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                IconButton(onClick = { selected = selected.plusMonths(1) }) { Text(stringResource(R.string.forward_arrow), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium) }
            }
        },
        confirmButton = { TextButton(onClick = { onSelect(selected) }) { Text(stringResource(R.string.month_picker_done)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
