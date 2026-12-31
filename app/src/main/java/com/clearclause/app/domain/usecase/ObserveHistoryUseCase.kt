package com.clearclause.app.domain.usecase

import com.clearclause.app.domain.model.AuditResult
import com.clearclause.app.domain.repository.AuditRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveHistoryUseCase @Inject constructor(
    private val repository: AuditRepository
) {
    operator fun invoke(): Flow<List<AuditResult>> = repository.observeHistory()
    suspend fun deleteById(id: String) = repository.deleteHistoryItem(id)
    suspend fun clearAll() = repository.clearHistory()
}
