package com.clearclause.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.clearclause.app.core.constants.StorageConstants
import com.clearclause.app.domain.model.AuditResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = StorageConstants.TABLE_AUDITS)
data class AuditEntity(
    @PrimaryKey val id: String,
    val timestampMs: Long,
    val documentTitle: String,
    val payloadJson: String
) {
    fun toDomain(json: Json): AuditResult = json.decodeFromString(payloadJson)

    companion object {
        fun fromDomain(result: AuditResult, json: Json): AuditEntity = AuditEntity(
            id = result.id,
            timestampMs = result.timestampMs,
            documentTitle = result.documentTitle,
            payloadJson = json.encodeToString(result)
        )
    }
}
