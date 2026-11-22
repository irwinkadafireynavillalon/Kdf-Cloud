package com.example.data.repository

import com.example.data.local.SystemAuditLogDao
import com.example.data.local.SystemAuditLogEntity
import kotlinx.coroutines.flow.Flow

class SecurityLogRepository(private val dao: SystemAuditLogDao) {

    val allLogs: Flow<List<SystemAuditLogEntity>> = dao.getAllLogs()
    val highPriorityLogs: Flow<List<SystemAuditLogEntity>> = dao.getHighPriorityLogs()
    val logCount: Flow<Int> = dao.getLogCount()

    fun getLogsByType(type: String): Flow<List<SystemAuditLogEntity>> {
        return dao.getLogsByType(type)
    }

    suspend fun logEvent(
        title: String,
        description: String,
        eventType: String,
        severity: String,
        targetResource: String,
        mitigationAction: String
    ): Long {
        val entity = SystemAuditLogEntity(
            title = title,
            description = description,
            eventType = eventType,
            severity = severity,
            targetResource = targetResource,
            mitigationActionTaken = mitigationAction
        )
        return dao.insertLog(entity)
    }

    suspend fun insertLogs(logs: List<SystemAuditLogEntity>) {
        dao.insertLogs(logs)
    }

    suspend fun deleteLogById(id: Long) {
        dao.deleteLogById(id)
    }

    suspend fun clearAllLogs() {
        dao.clearAllLogs()
    }
}
