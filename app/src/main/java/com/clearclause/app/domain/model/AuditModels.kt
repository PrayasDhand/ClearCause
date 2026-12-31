package com.clearclause.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class DocumentCategory {
    NO_COST_EMI,
    LOAN_OFFER,
    FX_RECEIPT,
    UNSUPPORTED
}

@Serializable
enum class EngineMode {
    DEMO_SIMULATOR,
    LIVE_GEMINI
}

@Serializable
enum class RiskVerdict {
    FAIR,
    HIDDEN_FEE_DETECTED,
    PREDATORY_TRAP
}

@Serializable
enum class SpanStatus {
    SUCCESS,
    RETRIED,
    FALLBACK
}

@Serializable
data class ExtractedFinancialTerms(
    val merchantOrLender: String,
    val principalInr: Double,
    val tenureMonths: Int,
    val advertisedInterestPct: Double,
    val advertisedMonthlyEmiInr: Double,
    val processingFeeInr: Double,
    val extraFeesInr: Double,
    val upfrontDiscountInr: Double,
    val gstRatePct: Double,
    val foreignAmount: Double = 0.0,
    val foreignCurrency: String = "USD",
    val midMarketRate: Double = 0.0,
    val chargedInr: Double = 0.0,
    val extractedClauses: List<String> = emptyList()
)

@Serializable
data class DeterministicAuditMath(
    val toolExecuted: String,
    val trueTotalOutflowInr: Double,
    val hiddenCostInr: Double,
    val effectiveAprPct: Double,
    val gstOrMarkupComponentInr: Double,
    val fxMarkupPct: Double = 0.0,
    val formulaBreakdown: String
)

@Serializable
data class AgentTraceSpan(
    val id: String,
    val agentName: String,
    val role: String,
    val status: SpanStatus,
    val latencyMs: Long,
    val inputTokens: Int,
    val outputTokens: Int,
    val costUsd: Double,
    val detail: String
)

@Serializable
data class AuditResult(
    val id: String,
    val timestampMs: Long,
    val documentTitle: String,
    val category: DocumentCategory,
    val engineMode: EngineMode,
    val modelUsed: String,
    val verdict: RiskVerdict,
    val headlineSummary: String,
    val terms: ExtractedFinancialTerms,
    val math: DeterministicAuditMath,
    val redFlags: List<String>,
    val recommendation: String,
    val traces: List<AgentTraceSpan>,
    val totalLatencyMs: Long,
    val totalTokens: Int,
    val totalCostUsd: Double,
    val usedFallback: Boolean
)

data class SampleScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val category: DocumentCategory,
    val rawDocumentText: String
)

data class EngineConfig(
    val mode: EngineMode,
    val modelId: String,
    val apiKey: String
)

data class AttachmentPayload(
    val title: String,
    val base64Data: String,
    val mimeType: String,
    val previewBytes: ByteArray? = null
)

data class AuditInput(
    val title: String,
    val textContent: String = "",
    val attachmentBase64: String? = null,
    val attachmentMimeType: String? = null,
    val sampleScenarioId: String? = null
)

sealed interface OrchestrationEvent {
    data class StepStarted(
        val stepIndex: Int,
        val totalSteps: Int,
        val agentName: String,
        val statusMessage: String
    ) : OrchestrationEvent

    data class Completed(val result: AuditResult) : OrchestrationEvent
}
