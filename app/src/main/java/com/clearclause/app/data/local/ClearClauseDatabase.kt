package com.clearclause.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AuditEntity::class], version = 1, exportSchema = false)
abstract class ClearClauseDatabase : RoomDatabase() {
    abstract fun auditDao(): AuditDao
}
