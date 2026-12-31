package com.clearclause.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clearclause.app.domain.model.AuditInput
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.EngineConfig
import com.clearclause.app.domain.model.EngineMode
import com.clearclause.app.domain.model.OrchestrationEvent
import com.clearclause.app.domain.model.SampleScenario
import com.clearclause.app.domain.repository.AttachmentReader
import com.clearclause.app.domain.repository.AuditRepository
import com.clearclause.app.domain.usecase.ObserveHistoryUseCase
import com.clearclause.app.domain.usecase.RunAuditUseCase
import com.clearclause.app.domain.usecase.RunGoldenEvalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClearClauseViewModel @Inject constructor(
    private val runAuditUseCase: RunAuditUseCase,
    private val observeHistoryUseCase: ObserveHistoryUseCase,
    private val runGoldenEvalUseCase: RunGoldenEvalUseCase,
    private val auditRepository: AuditRepository,
    private val attachmentReader: AttachmentReader
) : ViewModel() {

    private val initialConfig = auditRepository.getEngineConfig()

    private val _uiState = MutableStateFlow(
        ClearClauseUiState(
            engineMode = initialConfig.mode,
            modelId = initialConfig.modelId,
            apiKey = initialConfig.apiKey,
            samples = auditRepository.getSampleScenarios()
        )
    )
    val uiState: StateFlow<ClearClauseUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<AuditResult>> = observeHistoryUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onTextInputChanged(value: String) {
        _uiState.update { it.copy(textInput = value) }
    }

    fun clearAttachment() {
        _uiState.update { it.copy(attachment = null) }
    }

    fun onCameraJpegCaptured(jpegBytes: ByteArray) {
        viewModelScope.launch {
            val payload = attachmentReader.encodeCameraImage(jpegBytes)
            _uiState.update { it.copy(attachment = payload) }
        }
    }

    fun onUriPicked(uriString: String, mimeHint: String?) {
        viewModelScope.launch {
            val payload = attachmentReader.readFromUri(uriString, mimeHint)
            if (payload != null) {
                _uiState.update { it.copy(attachment = payload) }
            }
        }
    }

    fun onSharedTextReceived(sharedText: String) {
        _uiState.update { it.copy(textInput = sharedText) }
        runAudit()
    }

    fun runSampleScenario(scenario: SampleScenario) {
        _uiState.update {
            it.copy(
                textInput = scenario.rawDocumentText,
                attachment = null
            )
        }
        executeAuditPipeline(
            AuditInput(
                title = scenario.title,
                textContent = scenario.rawDocumentText,
                sampleScenarioId = scenario.id
            )
        )
    }

    fun runAudit() {
        val state = _uiState.value
        val attachment = state.attachment
        if (state.textInput.isBlank() && attachment == null) return

        executeAuditPipeline(
            AuditInput(
                title = attachment?.title ?: "Custom Offer Audit",
                textContent = state.textInput,
                attachmentBase64 = attachment?.base64Data,
                attachmentMimeType = attachment?.mimeType
            )
        )
    }

    private fun executeAuditPipeline(input: AuditInput) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuditing = true, currentPipelineStep = null) }
            runAuditUseCase(input).collect { event ->
                when (event) {
                    is OrchestrationEvent.StepStarted -> {
                        _uiState.update {
                            it.copy(
                                currentPipelineStep = PipelineStepUi(
                                    stepIndex = event.stepIndex,
                                    totalSteps = event.totalSteps,
                                    agentName = event.agentName,
                                    message = event.statusMessage
                                )
                            )
                        }
                    }

                    is OrchestrationEvent.Completed -> {
                        _uiState.update {
                            it.copy(
                                isAuditing = false,
                                currentPipelineStep = null,
                                currentResult = event.result
                            )
                        }
                    }
                }
            }
        }
    }

    fun selectHistoryItem(result: AuditResult) {
        _uiState.update { it.copy(currentResult = result) }
    }

    fun deleteHistoryItem(id: String) {
        viewModelScope.launch { observeHistoryUseCase.deleteById(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { observeHistoryUseCase.clearAll() }
    }

    fun setShowXRaySheet(show: Boolean) {
        _uiState.update { it.copy(showXRaySheet = show) }
    }

    fun setShowEngineSettings(show: Boolean) {
        _uiState.update { it.copy(showEngineSettings = show) }
    }

    fun saveEngineConfig(mode: EngineMode, modelId: String, apiKey: String) {
        auditRepository.saveEngineConfig(EngineConfig(mode, modelId, apiKey))
        _uiState.update {
            it.copy(
                engineMode = mode,
                modelId = modelId,
                apiKey = apiKey.trim(),
                showEngineSettings = false
            )
        }
    }

    fun runGoldenEvals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRunningEval = true) }
            val report = runGoldenEvalUseCase()
            _uiState.update { it.copy(isRunningEval = false, evalReport = report) }
        }
    }
}
