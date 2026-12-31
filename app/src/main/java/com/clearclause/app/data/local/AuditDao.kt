package com.clearclause.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.clearclause.app.core.constants.StorageConstants
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditDao {
    @Query("SELECT * FROM ${StorageConstants.TABLE_AUDITS} ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<AuditEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AuditEntity)

    @Query("DELETE FROM ${StorageConstants.TABLE_AUDITS} WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM ${StorageConstants.TABLE_AUDITS}")
    suspend fun clearAll()
}
