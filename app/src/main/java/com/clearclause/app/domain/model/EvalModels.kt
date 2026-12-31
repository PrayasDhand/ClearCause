package com.clearclause.app.domain.model

enum class DriftStatus {
    NOMINAL,
    LATENCY_DRIFT_WARN,
    ACCURACY_REGRESSION
}

data class GoldenEvalCase(
    val id: String,
    val name: String,
    val inputText: String,
    val expectedCategory: DocumentCategory,
    val expectedToolName: String,
    val expectedVerdict: RiskVerdict,
    val expectedMinHiddenCostInr: Double,
    val baselineLatencyMs: Long,
    val baselineTokens: Int
)

data class EvalCaseResult(
    val caseId: String,
    val caseName: String,
    val passed: Boolean,
    val categoryMatch: Boolean,
    val toolCallMatch: Boolean,
    val mathGroundedMatch: Boolean,
    val verdictMatch: Boolean,
    val actualHiddenCostInr: Double,
    val actualLatencyMs: Long,
    val latencyDeltaPct: Double,
    val tokenDeltaPct: Double,
    val driftAlertTriggered: Boolean,
    val notes: String
)

data class EvalSuiteReport(
    val executedAtMs: Long,
    val totalCases: Int,
    val passedCases: Int,
    val overallPassRatePct: Double,
    val avgLatencyMs: Long,
    val driftStatus: DriftStatus,
    val results: List<EvalCaseResult>
)
