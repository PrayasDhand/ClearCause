package com.clearclause.app.presentation.viewmodel

import com.clearclause.app.core.constants.EngineConstants
import com.clearclause.app.domain.model.AttachmentPayload
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.EngineMode
import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.model.SampleScenario

data class PipelineStepUi(
    val stepIndex: Int,
    val totalSteps: Int,
    val agentName: String,
    val message: String
)

data class ClearClauseUiState(
    val engineMode: EngineMode = EngineMode.DEMO_SIMULATOR,
    val modelId: String = EngineConstants.MODEL_FLASH_LITE,
    val apiKey: String = "",
    val textInput: String = "",
    val attachment: AttachmentPayload? = null,
    val isAuditing: Boolean = false,
    val currentPipelineStep: PipelineStepUi? = null,
    val currentResult: AuditResult? = null,
    val samples: List<SampleScenario> = emptyList(),
    val isRunningEval: Boolean = false,
    val evalReport: EvalSuiteReport? = null,
    val showXRaySheet: Boolean = false,
    val showEngineSettings: Boolean = false
)
