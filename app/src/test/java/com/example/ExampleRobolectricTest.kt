package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HyperLuxDatabase
import com.example.data.local.SystemAuditLogEntity
import com.example.data.repository.SecurityLogRepository
import com.example.security.ThreatScannerEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var database: HyperLuxDatabase
    private lateinit var repository: SecurityLogRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, HyperLuxDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = SecurityLogRepository(database.systemAuditLogDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Hyper-LuX A&O", appName)
    }

    @Test
    fun `test threat scanner engine initialization`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = ThreatScannerEngine(context)
        assertNotNull(engine.selfPackageName)
    }

    @Test
    fun `test Room database insertion and retrieval of tracking attempts`() = runBlocking {
        val logId = repository.logEvent(
            title = "Intento de Rastreo IMSI Catcher (Torre 2G)",
            description = "Degradación forzada a 2G detectada. Posible antena espía Stingray.",
            eventType = "TRACKING_ATTEMPT",
            severity = "HIGH",
            targetResource = "Torre Celular GSM",
            mitigationAction = "Aislado y neutralizado"
        )

        assertTrue(logId > 0)

        val logs = repository.allLogs.first()
        assertEquals(1, logs.size)
        assertEquals("TRACKING_ATTEMPT", logs[0].eventType)
        assertEquals("HIGH", logs[0].severity)
        assertEquals("Torre Celular GSM", logs[0].targetResource)
    }

    @Test
    fun `test Room database query by event type and clearing logs`() = runBlocking {
        repository.logEvent(
            title = "Alteración en Partición del Sistema",
            description = "Binario su encontrado en /system/bin/su.",
            eventType = "SYSTEM_CHANGE",
            severity = "CRITICAL",
            targetResource = "Kernel /system",
            mitigationAction = "Integridad auditada"
        )

        repository.logEvent(
            title = "Fuga de Candidatos WebRTC",
            description = "STUN probe bloqueado.",
            eventType = "NETWORK_TAMPERING",
            severity = "MEDIUM",
            targetResource = "WebRTC Stack",
            mitigationAction = "Sockets blindados"
        )

        val systemLogs = repository.getLogsByType("SYSTEM_CHANGE").first()
        assertEquals(1, systemLogs.size)
        assertEquals("SYSTEM_CHANGE", systemLogs[0].eventType)

        val allLogs = repository.allLogs.first()
        assertEquals(2, allLogs.size)

        repository.clearAllLogs()
        val emptyLogs = repository.allLogs.first()
        assertEquals(0, emptyLogs.size)
    }
}
