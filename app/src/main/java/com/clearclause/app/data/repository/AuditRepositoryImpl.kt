package com.clearclause.app.data.repository

import com.clearclause.app.data.agent.ClearClauseSupervisorAgent
import com.clearclause.app.data.agent.EvalAndDriftEngine
import com.clearclause.app.data.local.AuditDao
import com.clearclause.app.data.local.AuditEntity
import com.clearclause.app.data.preferences.EnginePreferences
import com.clearclause.app.data.sample.SampleScenariosRepository
import com.clearclause.app.domain.model.AuditInput
import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.model.EngineConfig
import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.model.OrchestrationEvent
import com.clearclause.app.domain.model.SampleScenario
import com.clearclause.app.domain.repository.AuditRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuditRepositoryImpl @Inject constructor(
    private val supervisorAgent: ClearClauseSupervisorAgent,
    private val evalEngine: EvalAndDriftEngine,
    private val sampleRepository: SampleScenariosRepository,
    private val preferences: EnginePreferences,
    private val auditDao: AuditDao,
    private val json: Json
) : AuditRepository {

    override fun runAudit(input: AuditInput): Flow<OrchestrationEvent> =
        supervisorAgent.executeAudit(input).onEach { event ->
            if (event is OrchestrationEvent.Completed) {
                withContext(Dispatchers.IO) {
                    auditDao.insert(AuditEntity.fromDomain(event.result, json))
                }
            }
        }

    override fun observeHistory(): Flow<List<AuditResult>> =
        auditDao.observeAll().map { entities ->
            entities.mapNotNull { runCatching { it.toDomain(json) }.getOrNull() }
        }

    override suspend fun deleteHistoryItem(id: String) = withContext(Dispatchers.IO) {
        auditDao.deleteById(id)
    }

    override suspend fun clearHistory() = withContext(Dispatchers.IO) {
        auditDao.clearAll()
    }

    override fun getSampleScenarios(): List<SampleScenario> = sampleRepository.getSampleScenarios()

    override fun getEngineConfig(): EngineConfig = preferences.getConfig()

    override fun saveEngineConfig(config: EngineConfig) = preferences.saveConfig(config)

    override suspend fun runGoldenEvalSuite(): EvalSuiteReport = evalEngine.runGoldenSuite()
}
