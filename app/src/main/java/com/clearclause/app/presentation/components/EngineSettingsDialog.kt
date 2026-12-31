package com.clearclause.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.clearclause.app.R
import com.clearclause.app.core.constants.EngineConstants
import com.clearclause.app.domain.model.EngineMode

@Composable
fun EngineSettingsDialog(
    currentMode: EngineMode,
    currentModelId: String,
    currentApiKey: String,
    onSave: (EngineMode, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(currentMode) }
    var modelId by remember { mutableStateOf(currentModelId) }
    var apiKey by remember { mutableStateOf(currentApiKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(stringResource(R.string.settings_mode_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == EngineMode.DEMO_SIMULATOR,
                        onClick = { mode = EngineMode.DEMO_SIMULATOR },
                        label = { Text(stringResource(R.string.engine_demo_label)) }
                    )
                    FilterChip(
                        selected = mode == EngineMode.LIVE_GEMINI,
                        onClick = { mode = EngineMode.LIVE_GEMINI },
                        label = { Text(stringResource(R.string.engine_live_label)) }
                    )
                }

                Text(stringResource(R.string.settings_model_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = modelId == EngineConstants.MODEL_FLASH_LITE,
                        onClick = { modelId = EngineConstants.MODEL_FLASH_LITE },
                        label = { Text(EngineConstants.MODEL_FLASH_LITE) }
                    )
                    FilterChip(
                        selected = modelId == EngineConstants.MODEL_FLASH,
                        onClick = { modelId = EngineConstants.MODEL_FLASH },
                        label = { Text(EngineConstants.MODEL_FLASH) }
                    )
                }

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text(stringResource(R.string.settings_api_key_label)) },
                    placeholder = { Text(stringResource(R.string.settings_api_key_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            Row {
                if (apiKey.isNotEmpty()) {
                    TextButton(onClick = { apiKey = "" }) {
                        Text(stringResource(R.string.settings_clear_key))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(mode, modelId, apiKey) }) {
                Text(stringResource(R.string.settings_save))
            }
        }
    )
}
