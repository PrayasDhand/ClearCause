package com.clearclause.app.domain.usecase

import com.clearclause.app.domain.model.EvalSuiteReport
import com.clearclause.app.domain.repository.AuditRepository
import javax.inject.Inject

class RunGoldenEvalUseCase @Inject constructor(
    private val repository: AuditRepository
) {
    suspend operator fun invoke(): EvalSuiteReport = repository.runGoldenEvalSuite()
}
