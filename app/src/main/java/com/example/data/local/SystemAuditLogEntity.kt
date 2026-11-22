package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "system_audit_logs")
data class SystemAuditLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val description: String,
    val eventType: String, // "TRACKING_ATTEMPT", "SYSTEM_CHANGE", "NETWORK_TAMPERING", "UNAUTHORIZED_PORT", "SIM_ANOMALY"
    val severity: String,  // "CRITICAL", "HIGH", "MEDIUM", "LOW", "INFO"
    val targetResource: String,
    val mitigationActionTaken: String
)
