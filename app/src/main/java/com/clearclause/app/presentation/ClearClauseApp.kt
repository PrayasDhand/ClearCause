package com.clearclause.app.presentation

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clearclause.app.R
import com.clearclause.app.core.constants.StorageConstants
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.EngineMode
import com.clearclause.app.presentation.components.AgentXRaySheet
import com.clearclause.app.presentation.components.EngineSettingsDialog
import com.clearclause.app.presentation.screens.AuditStudioScreen
import com.clearclause.app.presentation.screens.HistoryScreen
import com.clearclause.app.presentation.theme.EmeraldSafe
import com.clearclause.app.presentation.viewmodel.ClearClauseUiState
import com.clearclause.app.presentation.viewmodel.ClearClauseViewModel
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearClauseApp(
    state: ClearClauseUiState,
    history: List<AuditResult>,
    viewModel: ClearClauseViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            val stream = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, StorageConstants.JPEG_QUALITY, stream)
            viewModel.onCameraJpegCaptured(stream.toByteArray())
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.onUriPicked(uri.toString(), null)
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.onUriPicked(uri.toString(), StorageConstants.MIME_PDF)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name), fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    val isLive = state.engineMode == EngineMode.LIVE_GEMINI && state.apiKey.isNotBlank()
                    Surface(
                        onClick = { viewModel.setShowEngineSettings(true) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isLive) EmeraldSafe.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isLive) stringResource(R.string.engine_live_label) else stringResource(R.string.engine_demo_label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(onClick = { viewModel.setShowXRaySheet(true) }) {
                        Icon(Icons.Rounded.Analytics, contentDescription = stringResource(R.string.xray_button_label))
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_audit)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_history)) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (selectedTab == 0) {
                AuditStudioScreen(
                    state = state,
                    onTextChanged = viewModel::onTextInputChanged,
                    onLaunchCamera = { cameraLauncher.launch(null) },
                    onPickImage = { imagePicker.launch("image/*") },
                    onPickPdf = { pdfPicker.launch(StorageConstants.MIME_PDF) },
                    onClearAttachment = viewModel::clearAttachment,
                    onRunAudit = viewModel::runAudit,
                    onRunSample = viewModel::runSampleScenario,
                    onOpenXRay = { viewModel.setShowXRaySheet(true) }
                )
            } else {
                HistoryScreen(
                    items = history,
                    onSelectAudit = {
                        viewModel.selectHistoryItem(it)
                        selectedTab = 0
                    },
                    onDeleteAudit = viewModel::deleteHistoryItem,
                    onClearAll = viewModel::clearAllHistory
                )
            }
        }
    }

    if (state.showXRaySheet) {
        AgentXRaySheet(
            result = state.currentResult,
            evalReport = state.evalReport,
            isRunningEval = state.isRunningEval,
            onRunEvals = viewModel::runGoldenEvals,
            onDismiss = { viewModel.setShowXRaySheet(false) }
        )
    }

    if (state.showEngineSettings) {
        EngineSettingsDialog(
            currentMode = state.engineMode,
            currentModelId = state.modelId,
            currentApiKey = state.apiKey,
            onSave = viewModel::saveEngineConfig,
            onDismiss = { viewModel.setShowEngineSettings(false) }
        )
    }
}
