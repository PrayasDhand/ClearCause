package com.clearclause.app.domain.repository

import com.clearclause.app.domain.model.AuditInput
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.EngineConfig
import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.model.OrchestrationEvent
import com.clearclause.app.domain.model.SampleScenario
import kotlinx.coroutines.flow.Flow

interface AuditRepository {
    fun runAudit(input: AuditInput): Flow<OrchestrationEvent>
    fun observeHistory(): Flow<List<AuditResult>>
    suspend fun deleteHistoryItem(id: String)
    suspend fun clearHistory()
    fun getSampleScenarios(): List<SampleScenario>
    fun getEngineConfig(): EngineConfig
    fun saveEngineConfig(config: EngineConfig)
    suspend fun runGoldenEvalSuite(): EvalSuiteReport
}
