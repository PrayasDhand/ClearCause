package com.clearclause.app.domain.usecase

import com.clearclause.app.domain.model.AuditInput
import com.clearclause.app.domain.model.OrchestrationEvent
import com.clearclause.app.domain.repository.AuditRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RunAuditUseCase @Inject constructor(
    private val repository: AuditRepository
) {
    operator fun invoke(input: AuditInput): Flow<OrchestrationEvent> = repository.runAudit(input)
}
