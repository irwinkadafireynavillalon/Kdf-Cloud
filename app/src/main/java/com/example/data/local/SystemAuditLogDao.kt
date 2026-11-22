package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SystemAuditLogDao {

    @Query("SELECT * FROM system_audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SystemAuditLogEntity>>

    @Query("SELECT * FROM system_audit_logs WHERE eventType = :type ORDER BY timestamp DESC")
    fun getLogsByType(type: String): Flow<List<SystemAuditLogEntity>>

    @Query("SELECT * FROM system_audit_logs WHERE severity IN ('CRITICAL', 'HIGH') ORDER BY timestamp DESC")
    fun getHighPriorityLogs(): Flow<List<SystemAuditLogEntity>>

    @Query("SELECT COUNT(*) FROM system_audit_logs")
    fun getLogCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SystemAuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<SystemAuditLogEntity>)

    @Query("DELETE FROM system_audit_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM system_audit_logs")
    suspend fun clearAllLogs()
}
