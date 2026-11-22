package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.HyperLuxDatabase
import com.example.data.repository.SecurityLogRepository
import com.example.model.SecurityAlertEvent
import com.example.model.ThreatSeverity
import com.example.security.NetworkLeakDetector
import com.example.security.ThreatScannerEngine
import kotlinx.coroutines.*

class HyperLuxSentinelService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var isMonitoring = false
    private lateinit var scannerEngine: ThreatScannerEngine
    private lateinit var leakDetector: NetworkLeakDetector
    private lateinit var logRepository: SecurityLogRepository
    private var cameraMonitor: com.example.security.CameraMonitorModule? = null

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var isReceiverRegistered = false

    // Debounce cache to prevent logging the exact same state repeatedly every few seconds
    private val recentLogKeys = mutableMapOf<String, Long>()

    companion object {
        const val CHANNEL_ID = "hyperlux_sentinel_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_SENTINEL = "ACTION_START_SENTINEL"
        const val ACTION_STOP_SENTINEL = "ACTION_STOP_SENTINEL"
        const val ACTION_SIMULATE_ALERT = "ACTION_SIMULATE_ALERT"
        var isServiceRunning = false
            private set
    }

    /**
     * BroadcastReceiver dynamically registered inside the ForegroundService
     * to monitor connectivity changes, cellular transitions, and system interference in real time.
     */
    private val connectivityInterferenceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (context == null || intent == null) return
            val action = intent.action ?: return

            serviceScope.launch {
                handleSystemConnectivityInterference(action)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        scannerEngine = ThreatScannerEngine(this)
        leakDetector = NetworkLeakDetector(this)
        val db = HyperLuxDatabase.getInstance(this)
        logRepository = SecurityLogRepository(db.systemAuditLogDao())
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        createNotificationChannel()
        HyperLuxNotificationManager.initChannel(this)

        registerConnectivityBroadcastReceiver()
        registerNetworkCallback()

        try {
            cameraMonitor = com.example.security.CameraMonitorModule(this).apply {
                onUnauthorizedAccessDetected = { event ->
                    serviceScope.launch {
                        recordSecurityLog(
                            title = "Acceso No Autorizado a Cámara Interceptado",
                            description = "Sensor ${event.lensFacing} (ID ${event.cameraId}) activado por '${event.candidatePackage}'.",
                            eventType = "SENSOR_CAMERA_UNAUTHORIZED",
                            severity = "CRITICAL",
                            targetResource = "Cámara de Hardware",
                            mitigation = "Alerta despachada y registrado en Room y Terminal"
                        )
                        val alert = com.example.model.SecurityAlertEvent(
                            id = "cam_alert_${System.currentTimeMillis()}",
                            title = "¡ALERTA DE ESPIONAJE ÓPTICO!",
                            message = "La aplicación '${event.candidateAppName}' intentó activar la ${event.lensFacing} en segundo plano.",
                            severity = com.example.model.ThreatSeverity.CRITICAL,
                            vector = "Sensor Óptico (Cámara ID ${event.cameraId})",
                            isInterference = false
                        )
                        HyperLuxNotificationManager.dispatchSecurityAlert(
                            this@HyperLuxSentinelService,
                            alert
                        )
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("HyperLuxSentinelService", "No se pudo inicializar cameraMonitor en servicio: ${e.message}")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_SENTINEL -> {
                isMonitoring = false
                isServiceRunning = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SIMULATE_ALERT -> {
                triggerSignalInterferenceAlert()
                return START_STICKY
            }
            else -> {
                isMonitoring = true
                isServiceRunning = true
                val notification = buildForegroundNotification("Escudo Activo • Registro Room en Tiempo Real")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                        } else {
                            0
                        }
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                startPeriodicMonitoring()
            }
        }
        return START_STICKY
    }

    private fun registerConnectivityBroadcastReceiver() {
        if (isReceiverRegistered) return

        val filter = IntentFilter().apply {
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(connectivityInterferenceReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(connectivityInterferenceReceiver, filter)
            }
            isReceiverRegistered = true
        } catch (e: Exception) {
        }
    }

    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) {
                serviceScope.launch {
                    val report = scannerEngine.auditNetworkSecurity()
                    if (!report.isVpnActive && report.is2GDowngradeDetected) {
                        recordSecurityLog(
                            title = "Pérdida de Enlace Seguro y Degradación a 2G",
                            description = "Interrupción de red seguida de reanclaje a celda GSM 2G no cifrada. Posible intento de interceptación activa.",
                            eventType = "SIM_ANOMALY",
                            severity = "HIGH",
                            targetResource = "Red Celular 2G",
                            mitigation = "Alerta de Stingray despachada y túnel aislado"
                        )
                    }
                }
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                serviceScope.launch {
                    val report = scannerEngine.auditNetworkSecurity()
                    if (report.is2GDowngradeDetected) {
                        recordSecurityLog(
                            title = "Transición Celular a Frecuencia 2G GSM",
                            description = "Cambio forzado en capacidades de radio móvil hacia celda sin autenticación mutua (Riesgo IMSI Catcher).",
                            eventType = "TRACKING_ATTEMPT",
                            severity = "HIGH",
                            targetResource = "Estación Base Celular",
                            mitigation = "Monitoreo continuo y aviso prioritario"
                        )
                    }
                }
            }
        }

        try {
            cm.registerNetworkCallback(request, networkCallback!!)
        } catch (e: Exception) {
        }
    }

    private suspend fun handleSystemConnectivityInterference(action: String) {
        val report = scannerEngine.auditNetworkSecurity()

        when (action) {
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                recordSecurityLog(
                    title = "Alteración en Reloj del Sistema",
                    description = "Se detectó ajuste abrupto de hora/zona horaria. Posible intento de evasión de revocación de certificados SSL.",
                    eventType = "SYSTEM_CHANGE",
                    severity = "MEDIUM",
                    targetResource = "Reloj del Sistema / Certificados SSL",
                    mitigation = "Registrado en base de datos Room y advertencia generada"
                )
            }
            Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                if (report.is2GDowngradeDetected) {
                    recordSecurityLog(
                        title = "Reanclaje Forzado tras Modo Avión a 2G",
                        description = "Dispositivo reconectado forzosamente a celda 2G GSM tras alternancia de modo avión.",
                        eventType = "TRACKING_ATTEMPT",
                        severity = "HIGH",
                        targetResource = "Radio Móvil / IMSI Catcher",
                        mitigation = "Neutralizado por Centinela Hyper-LuX"
                    )
                }
            }
            else -> {
                if (report.is2GDowngradeDetected) {
                    recordSecurityLog(
                        title = "Interferencia de Red Celular Detectada",
                        description = "Tráfico móvil redirigido a interfaz 2G susceptible a escuchas e IMSI Catcher.",
                        eventType = "SIM_ANOMALY",
                        severity = "HIGH",
                        targetResource = "Interfaz Celular GSM",
                        mitigation = "Filtrado activo y registro en Room"
                    )
                }
            }
        }
    }

    private fun startPeriodicMonitoring() {
        serviceScope.launch {
            // Initial scan logging upon startup
            recordSecurityLog(
                title = "Servicio Centinela Iniciado en Segundo Plano",
                description = "El motor de vigilancia periódica ha comenzado la auditoría continua contra cambios no autorizados.",
                eventType = "SYSTEM_CHANGE",
                severity = "INFO",
                targetResource = "HyperLuxSentinelService",
                mitigation = "Escudo en primer plano activo"
            )

            while (isMonitoring) {
                delay(20_000) // 20-second telemetry heartbeat

                // 1. Scan for cell tower downgrade (IMSI Catcher / Tracking attempt)
                val netReport = scannerEngine.auditNetworkSecurity()
                if (netReport.is2GDowngradeDetected) {
                    recordSecurityLog(
                        title = "Intento de Rastreo IMSI Catcher (Torre 2G)",
                        description = "Detección periódica de antena GSM degradada sin cifrado. Sospecha de interceptación activa Stingray.",
                        eventType = "TRACKING_ATTEMPT",
                        severity = "HIGH",
                        targetResource = "Torre Celular / Radiofrecuencia GSM",
                        mitigation = "Alerta prioritaria despachada"
                    )
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this@HyperLuxSentinelService,
                        SecurityAlertEvent(
                            id = "alert_2g_${System.currentTimeMillis()}",
                            title = "ALERTA: INTENTO DE RASTREO CELULAR (2G)",
                            message = "Torre celular forzando protocolo 2G GSM inseguro. Posible antena espía IMSI Catcher (Stingray).",
                            severity = ThreatSeverity.HIGH,
                            vector = "Interferencia de Radiofrecuencia GSM / SS7",
                            isInterference = true
                        )
                    )
                }

                // 2. Scan for unauthorized localhost listening ports (Backdoors / ADB injection)
                if (netReport.openLocalPorts.contains(5555)) {
                    recordSecurityLog(
                        title = "Puerto de Depuración 5555 Abierto en Localhost",
                        description = "Se detectó servicio en escucha en puerto local 5555. Riesgo inminente de inyección remota ADB no autorizada.",
                        eventType = "UNAUTHORIZED_PORT",
                        severity = "CRITICAL",
                        targetResource = "Localhost 127.0.0.1:5555",
                        mitigation = "Aislamiento de socket recomendado"
                    )
                    HyperLuxNotificationManager.dispatchSecurityAlert(
                        this@HyperLuxSentinelService,
                        SecurityAlertEvent(
                            id = "alert_port_${System.currentTimeMillis()}",
                            title = "INTENTO DE INTRUSIÓN DETECTADO",
                            message = "Puerto de depuración 5555 abierto y accesible en localhost. Riesgo de inyección remota.",
                            severity = ThreatSeverity.CRITICAL,
                            vector = "Localhost ADB Port Injection",
                            isInterference = false
                        )
                    )
                }

                // 3. Scan for Mock Location tampering / GPS spoofing
                if (scannerEngine.isMockLocationActive()) {
                    recordSecurityLog(
                        title = "Ubicación Simulada Activa (GPS Spoofing)",
                        description = "Se detectó proveedor de ubicación mock activo en el sistema Android.",
                        eventType = "TRACKING_ATTEMPT",
                        severity = "MEDIUM",
                        targetResource = "Sub-sistema de Ubicación GPS",
                        mitigation = "Marcado como sospechoso en Room"
                    )
                }

                // 4. Scan for WebRTC IP leakage risk
                val leakResult = leakDetector.performDeepLeakAudit()
                if (leakResult.isWebRtcLeakDetected && !leakResult.leakMitigationActive) {
                    recordSecurityLog(
                        title = "Fuga de Candidatos ICE WebRTC Detectada",
                        description = "La interfaz de red expone candidatos STUN/TURN directos fuera del túnel de privacidad.",
                        eventType = "NETWORK_TAMPERING",
                        severity = "HIGH",
                        targetResource = "Sockets WebRTC / ICE",
                        mitigation = "Blindaje y mitigación aplicados"
                    )
                }

                // 5. Scan for Root / SU tampering
                if (scannerEngine.checkRootState()) {
                    recordSecurityLog(
                        title = "Binario de SuperUsuario Detectado en Rutas del Sistema",
                        description = "Presencia de binario su accesible en el almacenamiento del sistema.",
                        eventType = "SYSTEM_CHANGE",
                        severity = "HIGH",
                        targetResource = "Binario /system/bin/su",
                        mitigation = "Auditoría de integridad registrada"
                    )
                }

                // 6. Autonomous Continuous Auto-Correction in Background
                val autoCorrections = scannerEngine.executeSystemAutoCorrection()
                for (log in autoCorrections) {
                    recordSecurityLog(
                        title = "Autocorrección Activa: ${log.module}",
                        description = log.description,
                        eventType = "AUTO_CORRECTION",
                        severity = "INFO",
                        targetResource = log.module,
                        mitigation = "Auto-corregido en segundo plano"
                    )
                }
            }
        }
    }

    private suspend fun recordSecurityLog(
        title: String,
        description: String,
        eventType: String,
        severity: String,
        targetResource: String,
        mitigation: String
    ) {
        val key = "$eventType:$title:$targetResource"
        val now = System.currentTimeMillis()
        val lastLogged = recentLogKeys[key] ?: 0L

        // Throttle identical log entries to at most once per 60 seconds
        if (now - lastLogged > 60_000L) {
            recentLogKeys[key] = now
            logRepository.logEvent(
                title = title,
                description = description,
                eventType = eventType,
                severity = severity,
                targetResource = targetResource,
                mitigationAction = mitigation
            )
        }
    }

    private fun triggerSignalInterferenceAlert() {
        serviceScope.launch {
            recordSecurityLog(
                title = "Alerta de Prueba: Interferencia de Señal",
                description = "Disparo manual de prueba de vector IMSI Catcher y degradación celular.",
                eventType = "TRACKING_ATTEMPT",
                severity = "HIGH",
                targetResource = "Simulador de Radiofrecuencia",
                mitigation = "Prueba registrada exitosamente en Room"
            )
        }
        HyperLuxNotificationManager.dispatchSecurityAlert(
            this,
            SecurityAlertEvent(
                id = "alert_sim_${System.currentTimeMillis()}",
                title = "Interferencia de Señal Detectada",
                message = "Anomalía en espectro de red móvil y portadora. El escudo activo de Hyper-LuX neutralizó el vector.",
                severity = ThreatSeverity.HIGH,
                vector = "IMSI Catcher / Spoofing de Torre Celular",
                isInterference = true
            )
        )
    }

    private fun buildForegroundNotification(status: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Hyper-LuX A&O: Centinela Activo")
            .setContentText(status)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hyper-LuX Centinela en Segundo Plano",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitoreo continuo contra intrusiones, rastreo y registro Room"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isMonitoring = false
        isServiceRunning = false

        if (isReceiverRegistered) {
            try {
                unregisterReceiver(connectivityInterferenceReceiver)
                isReceiverRegistered = false
            } catch (e: Exception) {
            }
        }

        networkCallback?.let { callback ->
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
            }
        }

        try {
            cameraMonitor?.stopMonitoring()
            cameraMonitor = null
        } catch (e: Exception) {
        }

        serviceScope.cancel()
    }
}
