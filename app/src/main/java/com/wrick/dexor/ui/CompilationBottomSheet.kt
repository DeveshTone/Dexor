package com.wrick.dexor.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wrick.dexor.R
import com.wrick.dexor.model.CompileMode
import com.wrick.dexor.ui.theme.DexorDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompilationBottomSheet(
    batchCount: Int,
    onDismissRequest: () -> Unit,
    onCompileModeSelected: (CompileMode) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(CompileMode.DEFAULT) }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            Text(stringResource(R.string.batch_title, batchCount), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            CompileModeList(selected, Modifier.weight(1f, fill = false)) { selected = it }
            val total = selected.estimatedSecondsPerApp * batchCount
            Text(
                stringResource(R.string.estimated_total, total / 60, total % 60),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            Button(
                onClick = { onCompileModeSelected(selected) },
                modifier = Modifier.fillMaxWidth().heightIn(min = DexorDimensions.minTouchTarget)
            ) {
                Text(stringResource(R.string.start_batch, selected.id))
            }
        }
    }
}

@Composable
internal fun CompileModeList(
    selected: CompileMode,
    modifier: Modifier = Modifier,
    onSelect: (CompileMode) -> Unit
) {
    Column(modifier.selectableGroup().verticalScroll(rememberScrollState())) {
        CompileMode.entries.forEach { mode ->
            val checked = selected == mode
            Surface(
                color = if (checked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                shape = RoundedCornerShape(DexorDimensions.cornerMedium)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(selected = checked, role = Role.RadioButton, onClick = { onSelect(mode) })
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = checked, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(mode.id, style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(mode.description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            stringResource(R.string.estimated_per_app, mode.estimatedSecondsPerApp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
