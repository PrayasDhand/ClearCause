package com.clearclause.app.data.agent

import com.clearclause.app.core.constants.EvalConstants
import com.clearclause.app.data.sample.SampleScenariosRepository
import com.clearclause.app.domain.model.AuditInput
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.DriftStatus
import com.clearclause.app.domain.model.EvalCaseResult
import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.model.OrchestrationEvent
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class EvalAndDriftEngine @Inject constructor(
    private val supervisorAgent: ClearClauseSupervisorAgent,
    private val sampleRepository: SampleScenariosRepository
) {
    suspend fun runGoldenSuite(): EvalSuiteReport {
        val cases = sampleRepository.getGoldenEvalCases()
        val results = mutableListOf<EvalCaseResult>()

        for (golden in cases) {
            val completed: AuditResult = supervisorAgent.executeAudit(
                AuditInput(
                    title = golden.name,
                    textContent = golden.inputText,
                    sampleScenarioId = golden.id
                )
            ).filterIsInstance<OrchestrationEvent.Completed>().first().result

            val categoryMatch = completed.category == golden.expectedCategory
            val toolCallMatch = completed.math.toolExecuted == golden.expectedToolName
            val mathGroundedMatch =
                completed.math.hiddenCostInr + EvalConstants.MATH_GROUNDING_TOLERANCE_INR >= golden.expectedMinHiddenCostInr
            val verdictMatch = completed.verdict == golden.expectedVerdict

            val latencyDeltaPct =
                ((completed.totalLatencyMs - golden.baselineLatencyMs).toDouble() / golden.baselineLatencyMs) * 100.0
            val tokenDeltaPct =
                ((completed.totalTokens - golden.baselineTokens).toDouble() / golden.baselineTokens) * 100.0

            val driftAlert = latencyDeltaPct > EvalConstants.DRIFT_LATENCY_THRESHOLD_PCT ||
                tokenDeltaPct > EvalConstants.DRIFT_TOKEN_THRESHOLD_PCT

            val passed = categoryMatch && toolCallMatch && mathGroundedMatch && verdictMatch

            results += EvalCaseResult(
                caseId = golden.id,
                caseName = golden.name,
                passed = passed,
                categoryMatch = categoryMatch,
                toolCallMatch = toolCallMatch,
                mathGroundedMatch = mathGroundedMatch,
                verdictMatch = verdictMatch,
                actualHiddenCostInr = completed.math.hiddenCostInr,
                actualLatencyMs = completed.totalLatencyMs,
                latencyDeltaPct = (latencyDeltaPct * 10).roundToInt() / 10.0,
                tokenDeltaPct = (tokenDeltaPct * 10).roundToInt() / 10.0,
                driftAlertTriggered = driftAlert,
                notes = "Route=${completed.category.name}, Tool=${completed.math.toolExecuted}, Hidden=₹${completed.math.hiddenCostInr}, Latency=${completed.totalLatencyMs}ms"
            )
        }

        val passedCount = results.count { it.passed }
        val passRate = (passedCount.toDouble() / results.size.coerceAtLeast(1)) * 100.0
        val avgLatency = results.map { it.actualLatencyMs }.average().toLong()

        val driftStatus = when {
            passedCount < results.size -> DriftStatus.ACCURACY_REGRESSION
            results.any { it.driftAlertTriggered } -> DriftStatus.LATENCY_DRIFT_WARN
            else -> DriftStatus.NOMINAL
        }

        return EvalSuiteReport(
            executedAtMs = System.currentTimeMillis(),
            totalCases = results.size,
            passedCases = passedCount,
            overallPassRatePct = (passRate * 10).roundToInt() / 10.0,
            avgLatencyMs = avgLatency,
            driftStatus = driftStatus,
            results = results
        )
    }
}
