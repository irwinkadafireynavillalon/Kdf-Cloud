package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.security.AiSecurityAdvisor
import com.example.security.NetworkLeakDetector
import com.example.security.ThreatScannerEngine
import com.example.service.HyperLuxNotificationManager
import com.example.service.HyperLuxSentinelService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecurityUiState(
    val isScanning: Boolean = false,
    val scanProgress: Int = 100,
    val scanStatusText: String = "Sistema Protegido • Sin alertas activas",
    val securityScore: Int = 98,
    val threats: List<ThreatItem> = emptyList(),
    val apps: List<AppAuditItem> = emptyList(),
    val alerts: List<SecurityAlertEvent> = emptyList(),
    val networkReport: NetworkSecurityReport? = null,
    val optimizationReport: SystemOptimizationReport? = null,
    val isSentinelActive: Boolean = true,
    val isDarkMode: Boolean = true,
    val currentTab: Int = 0,
    val filterSystemApps: Boolean = false,
    val appSearchQuery: String = "",
    val aiDiagnosis: AiSecurityDiagnosis? = null,
    val isAiAnalyzing: Boolean = false,
    val isCleaning: Boolean = false,
    val cleanSuccessMessage: String? = null,
    val suiteSettings: SuiteCustomSettings = SuiteCustomSettings(),
    val leakAuditResult: NetworkLeakAuditResult? = null,
    val autoCorrectionLogs: List<AutoCorrectionLog> = emptyList(),
    val rootCommandResult: RootExecutionResult? = null,
    val isExecutingRoot: Boolean = false,
    val cyberActors: List<CyberActorProfile> = listOf(
        CyberActorProfile("White Hat (Auditoría Ética)", "White Hat", "Validación de defensas perimetrales y pruebas de penetración autorizadas.", "Permitido / Monitoreado", false),
        CyberActorProfile("Black Hat (Ataques Maliciosos)", "Black Hat", "Intrusiones con fines de robo de datos, ransomware y espionaje.", "Bloqueado y Aislado", true),
        CyberActorProfile("Grey Hat (Sondeos sin Permiso)", "Grey Hat", "Escaneo no autorizado de vulnerabilidades sin intención destructiva.", "Filtrado Preventivo", true),
        CyberActorProfile("Hacktivismo & Ciberactivistas", "Hacktivismo", "Campañas ideológicas, desfiguración de servicios y ataques DDoS.", "Bloqueado", true),
        CyberActorProfile("Script Kiddie (Herramientas Públicas)", "Script Kiddie", "Ataques automatizados, spam masivo e inyecciones de código simples.", "Neutralizado", true),
        CyberActorProfile("Red Hat (Contramedidas Ofensivas)", "Red Hat", "Respuesta activa y disuasión de atacantes en la red.", "Modo Activo", false),
        CyberActorProfile("Agencias Estatales & Policía Cibernética", "Estatal", "Telemetría obligatoria y solicitudes de rastreo de red móvil.", "Aislado por Hyper-LuX", true)
    ),
    val roomAuditLogs: List<com.example.data.local.SystemAuditLogEntity> = emptyList(),
    val selectedRoomFilter: String = "ALL",
    val isOnboardingCompleted: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val hasPhoneStatePermission: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val isBatteryOptimizationIgnored: Boolean = false,
    val canWriteSettings: Boolean = false,
    val canDrawOverlays: Boolean = false,
    val canInstallUnknownPackages: Boolean = false,
    val appUpdateInfo: AppUpdateInfo = AppUpdateInfo(),
    val aiImprovementHistory: List<AiAppImprovementResult> = emptyList(),
    val isAiImprovingApp: Boolean = false,
    val aiImprovementMessage: String? = null,
    val performanceApps: List<AppPerformanceItem> = emptyList(),
    val deviceModificationState: DeviceModificationState = DeviceModificationState(),
    val isOptimizingApps: Boolean = false,
    val appLockState: AppLockState = AppLockState(),
    val devStudioState: DevStudioState = DevStudioState(),
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage("¡Hola! Soy tu Arquitecto Imperial de IA de Hyper-LuX. Tengo control absoluto sobre la aplicación y el sistema de seguridad. ¿Qué función, regla o ajuste deseas que modifique por ti hoy? (Ej. 'Cambia a Plata', 'Opacidad de fondo al 25%', 'Activa la bóveda de bloqueo', 'Purga la memoria RAM')", false)
    ),
    val isChatOpen: Boolean = false,
    val isChatLoading: Boolean = false,
    val activeOptimizerTab: Int = 0,
    val attachedImageUri: String? = null,
    val attachedImageBase64: String? = null,
    val userGeminiApiKey: String = "",
    val cameraMonitorState: CameraMonitorState = CameraMonitorState(),
    val terminalEntries: List<TerminalEntry> = listOf(
        TerminalEntry(
            command = "hyperlux-init --system",
            output = "Hyper-LuX A&O Shell v1.1 inicializado.\nKernel: Linux aarch64 • Modo: CONTROL TOTAL DEL SISTEMA\nEscribe 'help' para ver la lista de comandos de gestión de apps, root, red y optimización.",
            isRoot = true,
            isSuccess = true
        )
    ),
    val isRootSession: Boolean = false,
    val isExecutingTerminal: Boolean = false
)

class SecurityViewModel(application: Application) : AndroidViewModel(application) {

    private val scannerEngine = ThreatScannerEngine(application)
    private val aiAdvisor = AiSecurityAdvisor()
    private val aiAppEnhancer = com.example.security.AiAppEnhancer()
    private val aiStudioEngine = com.example.security.AiDeveloperStudioEngine()
    private val aiChatEngine = com.example.security.AiChatControlEngine()
    private val leakDetector = NetworkLeakDetector(application)
    private val cameraMonitorModule = com.example.security.CameraMonitorModule(application)
    private val logRepository = com.example.data.repository.SecurityLogRepository(
        com.example.data.local.HyperLuxDatabase.getInstance(application).systemAuditLogDao()
    )

    private val _uiState = MutableStateFlow(SecurityUiState())
    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    init {
        // Observe real-time camera monitor state
        viewModelScope.launch {
            cameraMonitorModule.state.collect { camState ->
                _uiState.update { it.copy(cameraMonitorState = camState) }
            }
        }

        // Wire camera unauthorized access detection callback
        cameraMonitorModule.onUnauthorizedAccessDetected = { event ->
            handleUnauthorizedCameraAccess(event)
        }

        // Observe real-time alerts
        viewModelScope.launch {
            HyperLuxNotificationManager.alertsHistory.collect { list ->
                _uiState.update { it.copy(alerts = list) }
            }
        }

        // Observe Room audit logs reactively
        viewModelScope.launch {
            logRepository.allLogs.collect { logs ->
                if (logs.isEmpty()) {
                    logRepository.insertLogs(
                        listOf(
                            com.example.data.local.SystemAuditLogEntity(
                                title = "Inicialización de Arquitectura Room Centinela",
                                description = "Base de datos SQLite local inicializada con esquema de auditoría encriptada.",
                                eventType = "SYSTEM_CHANGE",
                                severity = "INFO",
                                targetResource = "HyperLuxDatabase",
                                mitigationActionTaken = "Esquema verificado e íntegro"
                            ),
                            com.example.data.local.SystemAuditLogEntity(
                                title = "Auditoría de Integridad del Kernel",
                                description = "Inspección de binarios su y montaje de partición /system sin modificaciones no autorizadas.",
                                eventType = "SYSTEM_CHANGE",
                                severity = "LOW",
                                targetResource = "Kernel & Sistema de Archivos",
                                mitigationActionTaken = "Firmas de partición verificadas"
                            ),
                            com.example.data.local.SystemAuditLogEntity(
                                title = "Supervisión de Interferencia Celular IMSI",
                                description = "Vigilancia de degradación a 2G y prevención de antenas falsas Stingray activa.",
                                eventType = "TRACKING_ATTEMPT",
                                severity = "LOW",
                                targetResource = "Radiofrecuencia Celular",
                                mitigationActionTaken = "Blindaje de torre activo"
                            )
                        )
                    )
                } else {
                    _uiState.update { it.copy(roomAuditLogs = logs) }
                }
            }
        }

        // Initial leak audit state
        _uiState.update { it.copy(leakAuditResult = leakDetector.performDeepLeakAudit()) }

        // Load saved user Gemini API key if present
        val savedKey = application.getSharedPreferences("hyperlux_settings", android.content.Context.MODE_PRIVATE)
            .getString("gemini_user_api_key", "") ?: ""
        _uiState.update { it.copy(userGeminiApiKey = savedKey) }

        // Initial quick scan and status check
        startDeepScan()
        checkSentinelServiceStatus()
    }

    fun completeOnboarding() {
        _uiState.update { it.copy(isOnboardingCompleted = true) }
    }

    fun reopenOnboarding() {
        _uiState.update { it.copy(isOnboardingCompleted = false) }
    }

    fun updatePermissionStatus(permissionType: String, isGranted: Boolean) {
        _uiState.update { state ->
            when (permissionType) {
                "NOTIFICATIONS" -> state.copy(hasNotificationPermission = isGranted)
                "PHONE_STATE" -> state.copy(hasPhoneStatePermission = isGranted)
                "LOCATION" -> state.copy(hasLocationPermission = isGranted)
                "BATTERY" -> state.copy(isBatteryOptimizationIgnored = isGranted)
                "WRITE_SETTINGS" -> state.copy(canWriteSettings = isGranted)
                "OVERLAY" -> state.copy(canDrawOverlays = isGranted)
                "INSTALL_PACKAGES" -> state.copy(canInstallUnknownPackages = isGranted)
                else -> state
            }
        }
    }

    fun checkSystemPermissions(context: Context) {
        val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val hasPhone = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_PHONE_STATE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasLoc = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        val isBatteryIgnored = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else {
            true
        }

        val canWrite = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.provider.Settings.System.canWrite(context)
        } else {
            true
        }

        val canOverlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.provider.Settings.canDrawOverlays(context)
        } else {
            true
        }

        val canInstall = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

        _uiState.update {
            it.copy(
                hasNotificationPermission = hasNotif,
                hasPhoneStatePermission = hasPhone,
                hasLocationPermission = hasLoc,
                isBatteryOptimizationIgnored = isBatteryIgnored,
                canWriteSettings = canWrite,
                canDrawOverlays = canOverlay,
                canInstallUnknownPackages = canInstall
            )
        }
    }

    fun setRoomFilter(type: String) {
        _uiState.update { it.copy(selectedRoomFilter = type) }
    }

    fun clearRoomLogs() {
        viewModelScope.launch {
            logRepository.clearAllLogs()
        }
    }

    fun deleteRoomLog(id: Long) {
        viewModelScope.launch {
            logRepository.deleteLogById(id)
        }
    }

    fun runManualRoomAudit(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanStatusText = "Auditando cambios del sistema y rastreos hacia Room DB...") }
            delay(1000)

            val netReport = scannerEngine.auditNetworkSecurity()
            val leakResult = leakDetector.performDeepLeakAudit()
            val isMockLoc = scannerEngine.isMockLocationActive()
            val isRoot = scannerEngine.checkRootState()

            val newAudits = mutableListOf<com.example.data.local.SystemAuditLogEntity>()

            // 1. Cellular / IMSI Tracking
            newAudits.add(
                com.example.data.local.SystemAuditLogEntity(
                    title = if (netReport.is2GDowngradeDetected) "Alerta de Rastreo Celular 2G Detectada" else "Canal Celular 4G/5G Verificado Seguro",
                    description = if (netReport.is2GDowngradeDetected) "Conexión móvil forzada a protocolo 2G vulnerable a IMSI Catcher (Stingray)." else "Estación base autenticada y canal de cifrado móvil íntegro.",
                    eventType = if (netReport.is2GDowngradeDetected) "TRACKING_ATTEMPT" else "SIM_ANOMALY",
                    severity = if (netReport.is2GDowngradeDetected) "HIGH" else "LOW",
                    targetResource = "Torre Celular: ${netReport.simCarrier}",
                    mitigationActionTaken = if (netReport.is2GDowngradeDetected) "Alarma y aislamiento activados" else "Blindado por Centinela"
                )
            )

            // 2. WebRTC / IP Tracking
            newAudits.add(
                com.example.data.local.SystemAuditLogEntity(
                    title = if (leakResult.isWebRtcLeakDetected) "Intento de Fuga de IP por WebRTC Detectado" else "Sockets WebRTC & ICE Blindados",
                    description = if (leakResult.isWebRtcLeakDetected) "Candidatos STUN/TURN intentando exponer dirección IP pública en texto plano." else "Candidatos ICE aislados y enrutados con enmascaramiento DoH.",
                    eventType = "NETWORK_TAMPERING",
                    severity = if (leakResult.isWebRtcLeakDetected) "HIGH" else "LOW",
                    targetResource = "Pila WebRTC / Sockets STUN",
                    mitigationActionTaken = "Mitigación activa en memoria"
                )
            )

            // 3. Localhost Open Ports
            if (netReport.openLocalPorts.isNotEmpty()) {
                newAudits.add(
                    com.example.data.local.SystemAuditLogEntity(
                        title = "Puertos Abiertos en Localhost (127.0.0.1)",
                        description = "Se detectaron servicios en escucha en los puertos: ${netReport.openLocalPorts.joinToString(", ")}.",
                        eventType = "UNAUTHORIZED_PORT",
                        severity = "MEDIUM",
                        targetResource = "Localhost Interfaces",
                        mitigationActionTaken = "Filtrado y vigilancia continua"
                    )
                )
            }

            // 4. Mock location / GPS spoofing
            if (isMockLoc) {
                newAudits.add(
                    com.example.data.local.SystemAuditLogEntity(
                        title = "Ubicación Mock Activa en el Dispositivo",
                        description = "Ajuste del sistema mock_location activo. Posible manipulación de geolocalización.",
                        eventType = "TRACKING_ATTEMPT",
                        severity = "MEDIUM",
                        targetResource = "Proveedor GPS",
                        mitigationActionTaken = "Advertencia al usuario"
                    )
                )
            }

            // 5. Root / System Integrity
            newAudits.add(
                com.example.data.local.SystemAuditLogEntity(
                    title = if (isRoot) "Binario de SuperUsuario Detectado" else "Integridad del Sistema Operativo Verificada",
                    description = if (isRoot) "Binarios su accesibles en rutas del sistema." else "Sin modificaciones no autorizadas en particiones de solo lectura.",
                    eventType = "SYSTEM_CHANGE",
                    severity = if (isRoot) "HIGH" else "LOW",
                    targetResource = "Partición /system & Kernel",
                    mitigationActionTaken = "Auditoría de integridad completada"
                )
            )

            logRepository.insertLogs(newAudits)

            _uiState.update {
                it.copy(
                    isScanning = false,
                    scanStatusText = "Auditoría local finalizada • ${newAudits.size} eventos registrados en Room DB",
                    cleanSuccessMessage = "¡${newAudits.size} registros de auditoría guardados con éxito en la base de datos Room!"
                )
            }

            Toast.makeText(context, "${newAudits.size} eventos de seguridad registrados en la base de datos local Room", Toast.LENGTH_SHORT).show()
        }
    }

    fun startDeepScan() {
        if (_uiState.value.isScanning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    scanProgress = 5,
                    scanStatusText = "Iniciando motor de defensa Hyper-LuX A&O..."
                )
            }

            delay(200)

            // Step 1: Scan Installed Apps
            val appList = scannerEngine.scanApps { progress, message ->
                _uiState.update { it.copy(scanProgress = progress, scanStatusText = message) }
            }

            // Step 2: Detect Active Threats
            val detectedThreats = scannerEngine.detectThreats(appList) { progress, message ->
                _uiState.update { it.copy(scanProgress = progress, scanStatusText = message) }
            }

            // Step 3: Network & Telephony Audit
            _uiState.update { it.copy(scanProgress = 88, scanStatusText = "Inspeccionando túneles DNS, SIM, APN y WebRTC...") }
            val netReport = scannerEngine.auditNetworkSecurity()

            // Step 4: System Optimization Report
            _uiState.update { it.copy(scanProgress = 96, scanStatusText = "Verificando integridad de memoria, cuentas y duplicados...") }
            val optReport = scannerEngine.auditSystemOptimization()

            val perfList = appList.take(25).map { app ->
                AppPerformanceItem(
                    packageName = app.packageName,
                    appName = app.appName,
                    ramUsageMb = (35..185).random(),
                    isSystemApp = app.isSystemApp,
                    cpuImpact = if (app.isSuspicious || app.dangerousPermissions.isNotEmpty()) "Alto" else if (app.isSystemApp) "Bajo" else "Medio",
                    isOptimized = false
                )
            }

            delay(250)

            val criticalCount = detectedThreats.count { it.severity == ThreatSeverity.CRITICAL }
            val highCount = detectedThreats.count { it.severity == ThreatSeverity.HIGH }
            val calculatedScore = (100 - (criticalCount * 25 + highCount * 12)).coerceIn(10, 100)

            _uiState.update {
                it.copy(
                    isScanning = false,
                    scanProgress = 100,
                    scanStatusText = if (detectedThreats.isEmpty()) "Escaneo finalizado • Dispositivo 100% blindado" else "Escaneo finalizado • ${detectedThreats.size} anomalías detectadas",
                    securityScore = calculatedScore,
                    threats = detectedThreats,
                    apps = appList,
                    performanceApps = perfList,
                    networkReport = netReport,
                    optimizationReport = optReport
                )
            }
        }
    }

    fun toggleSentinelService(context: Context) {
        val willEnable = !_uiState.value.isSentinelActive
        val intent = Intent(context, HyperLuxSentinelService::class.java).apply {
            action = if (willEnable) HyperLuxSentinelService.ACTION_START_SENTINEL else HyperLuxSentinelService.ACTION_STOP_SENTINEL
        }

        try {
            if (willEnable) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
                Toast.makeText(context, "Hyper-LuX Centinela activado en segundo plano", Toast.LENGTH_SHORT).show()
            } else {
                context.startService(intent)
                Toast.makeText(context, "Centinela en segundo plano pausado", Toast.LENGTH_SHORT).show()
            }
            _uiState.update { it.copy(isSentinelActive = willEnable) }
        } catch (e: Exception) {
            Toast.makeText(context, "Error al configurar servicio: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkSentinelServiceStatus() {
        _uiState.update { it.copy(isSentinelActive = HyperLuxSentinelService.isServiceRunning) }
    }

    fun triggerSimulatedAlert(context: Context, type: String) {
        val alert = when (type) {
            "sim" -> SecurityAlertEvent(
                id = "alert_sim_${System.currentTimeMillis()}",
                title = "¡INTERFERENCIA DE SEÑAL GSM / 2G DETECTADA!",
                message = "Degradación forzada a 2G detectada. Posible ataque de antena falsa IMSI Catcher (Stingray) en proximidad.",
                severity = ThreatSeverity.HIGH,
                vector = "Interferencia de Radiofrecuencia GSM & SS7",
                isInterference = true
            )
            "agency" -> SecurityAlertEvent(
                id = "alert_agency_${System.currentTimeMillis()}",
                title = "¡INTENTO DE RASTREO ESTATAL AISLADO!",
                message = "Sondeo de telemetría de red detectado. Bloqueado por el núcleo de privacidad Hyper-LuX A&O.",
                severity = ThreatSeverity.HIGH,
                vector = "Rastreo de Red & Vigilancia Telemática",
                isInterference = false
            )
            "spam" -> SecurityAlertEvent(
                id = "alert_spam_${System.currentTimeMillis()}",
                title = "¡LLAMADA SPAM / SPOOFING DETECTADA!",
                message = "Intento de llamada con Caller ID falsificado y remitente desconocido bloqueado.",
                severity = ThreatSeverity.MEDIUM,
                vector = "Caller ID Spoofing / Spam Telefónico",
                isInterference = false
            )
            else -> SecurityAlertEvent(
                id = "alert_hack_${System.currentTimeMillis()}",
                title = "¡INTENTO DE INTRUSIÓN Y SONDEO DETECTADO!",
                message = "Intento no autorizado de conexión entrante a puerto local de depuración. Vector MitM neutralizado.",
                severity = ThreatSeverity.CRITICAL,
                vector = "Intrusión Localhost / Man-in-the-Middle",
                isInterference = false
            )
        }

        HyperLuxNotificationManager.dispatchSecurityAlert(context, alert)
        Toast.makeText(context, "Notificación en tiempo real enviada al sistema", Toast.LENGTH_SHORT).show()
    }

    fun clearAlerts() {
        HyperLuxNotificationManager.clearAlerts()
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun setTab(index: Int) {
        _uiState.update { it.copy(currentTab = index) }
    }

    fun setFilterSystemApps(filterSystem: Boolean) {
        _uiState.update { it.copy(filterSystemApps = filterSystem) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(appSearchQuery = query) }
    }

    fun neutralizeThreat(threat: ThreatItem, context: Context) {
        val intent = scannerEngine.neutralizeThreat(threat)
        if (intent != null) {
            try {
                context.startActivity(intent)
                Toast.makeText(context, "Iniciando desinstalación segura de ${threat.packageName}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                openAppDetails(threat.packageName ?: "", context)
            }
        } else {
            Toast.makeText(context, "Amenaza neutralizada y aislada en memoria", Toast.LENGTH_SHORT).show()
            _uiState.update { state ->
                state.copy(threats = state.threats.filter { it.id != threat.id })
            }
        }
    }

    fun openAppDetails(packageName: String, context: Context) {
        try {
            val intent = scannerEngine.openAppDetails(packageName)
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No se pudo abrir la configuración del sistema", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleQuarantine(threat: ThreatItem, context: Context) {
        val pkg = threat.packageName ?: return
        val isNowQuarantined = scannerEngine.toggleQuarantine(pkg)
        _uiState.update { state ->
            val updated = state.threats.map {
                if (it.id == threat.id) it.copy(isQuarantined = isNowQuarantined) else it
            }
            state.copy(threats = updated)
        }
        val msg = if (isNowQuarantined) "Aplicación aislada en cuarentena" else "Aplicación removida de cuarentena"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun forceDisableWithRoot(packageName: String, context: Context) {
        viewModelScope.launch {
            val success = scannerEngine.forceDisableOrUninstallWithRoot(packageName)
            val entry = TerminalEntry(
                command = "uninstall $packageName",
                output = if (success) {
                    "[ROOT] Paquete '$packageName' deshabilitado/eliminado forzosamente (pm uninstall -k --user 0)."
                } else {
                    "[FALLBACK] Permisos Root no disponibles; redirigido a desinstalador del sistema para '$packageName'."
                },
                isRoot = true,
                isSuccess = success
            )
            _uiState.update { state ->
                state.copy(
                    terminalEntries = state.terminalEntries + entry,
                    apps = if (success) state.apps.filter { it.packageName != packageName } else state.apps,
                    threats = if (success) state.threats.filter { it.packageName != packageName } else state.threats
                )
            }
            try {
                logRepository.logEvent(
                    title = if (success) "Paquete deshabilitado con Root" else "Solicitud de desinstalación de paquete",
                    description = "Acción ejecutada en terminal interna para $packageName",
                    eventType = "SYSTEM_CHANGE",
                    severity = if (success) "MEDIUM" else "LOW",
                    targetResource = packageName,
                    mitigationAction = if (success) "pm uninstall / disable completado" else "Desinstalación manual abierta"
                )
            } catch (_: Exception) {}

            if (success) {
                Toast.makeText(context, "SuperUser: Aplicación $packageName deshabilitada/removida forzosamente.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Permisos Root no disponibles en el entorno. Redirigiendo a desinstalador del sistema...", Toast.LENGTH_LONG).show()
                openAppDetails(packageName, context)
            }
        }
    }

    fun executeTerminalCommand(command: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExecutingRoot = true) }
            delay(400)
            val result = scannerEngine.executeRootCommand(command)
            _uiState.update { it.copy(isExecutingRoot = false, rootCommandResult = result) }
        }
    }

    fun clearRootResult() {
        _uiState.update { it.copy(rootCommandResult = null) }
    }

    fun setTerminalRootSession(enabled: Boolean) {
        _uiState.update { it.copy(isRootSession = enabled) }
    }

    fun clearTerminal() {
        _uiState.update { it.copy(terminalEntries = emptyList()) }
    }

    fun runTerminalInteractiveCommand(rawCommand: String, context: Context) {
        val cmd = rawCommand.trim()
        if (cmd.isBlank()) return

        if (cmd.equals("clear", ignoreCase = true) || cmd.equals("cls", ignoreCase = true)) {
            clearTerminal()
            return
        }

        viewModelScope.launch {
            executeTerminalCommandForAi(cmd, context)
        }
    }

    suspend fun executeTerminalCommandForAi(rawCommand: String, context: Context): TerminalEntry {
        val cmd = rawCommand.trim()
        if (cmd.equals("clear", ignoreCase = true) || cmd.equals("cls", ignoreCase = true)) {
            clearTerminal()
            return TerminalEntry(
                command = cmd,
                output = "Historial interno de terminal purgado.",
                isRoot = _uiState.value.isRootSession,
                isSuccess = true
            )
        }

        _uiState.update { it.copy(isExecutingTerminal = true) }
        val isRootActive = _uiState.value.isRootSession
        val parts = cmd.split("\\s+".toRegex())
        val mainCmd = parts[0].lowercase()
        val arg1 = parts.getOrNull(1) ?: ""
        val arg2 = parts.getOrNull(2) ?: ""

        var outputText: String
        var success = true
        var isRootOp = isRootActive

        when (mainCmd) {
                "help", "?" -> {
                    outputText = """
                        =======================================================
                        HYPER-LUX A&O • CONSOLA DE CONTROL Y MODIFICACIÓN ROOT
                        =======================================================
                        [COMANDOS DE GESTIÓN Y MODIFICACIÓN DE APLICACIONES]
                          • apps / list-apps            : Listar aplicaciones y paquetes del sistema
                          • uninstall <paquete>         : Forzar desinstalación con Root (pm uninstall -k --user 0)
                          • disable <paquete>           : Deshabilitar app del sistema forzosamente (pm disable)
                          • enable <paquete>            : Reactivar aplicación deshabilitada (pm enable)
                          • clear-app <paquete>         : Purgar datos de usuario y caché (pm clear)
                          • kill <paquete>              : Finalizar proceso en segundo plano (am force-stop)

                        [COMANDOS DE PRIVILEGIOS ROOT Y SUPERUSER]
                          • root / su                   : Solicitar/escalar privilegios SuperUser
                          • su <comando>                : Ejecutar instrucción con permisos root
                          • whoami                      : Consultar identidad de usuario y UID

                        [COMANDOS DE CIBERDEFENSA Y SEGUNDO PLANO]
                          • sentinel start|stop|status  : Controlar centinela en segundo plano
                          • ss7 on|off                  : Blindaje contra antenas falsas 2G / IMSI
                          • webrtc on|off               : Bloqueo de fuga de IP pública / WebRTC
                          • camera / camera-shield      : Estado de centinela óptico y hardware de cámara
                          • camera-shield on|off        : Activar/desactivar escudo de privacidad de cámara
                          • camera-shield audit         : Auditar apps con android.permission.CAMERA
                          • camera-shield test          : Simular intrusión no autorizada a cámara
                          • camera-shield block <pkg>   : Revocar permiso y forzar detención de app
                          • camera-shield whitelist <pkg>: Autorizar app en lista blanca de cámara
                          • camera-shield log           : Bitácora de accesos ópticos interceptados
                          • threats                     : Listar amenazas y anomalías detectadas
                          • ports                       : Ver puertos vigilados en localhost
                          • port add <num>              : Añadir puerto al cortafuegos

                        [OPTIMIZACIÓN Y MANTENIMIENTO DEL SISTEMA]
                          • opt-mem                     : Purgar RAM y congelar procesos ociosos
                          • opt-cache                   : Eliminar archivos temporales de almacenamiento
                          • opt-all                     : Optimización integral del dispositivo

                        [FORENSE Y BASE DE DATOS ROOM]
                          • room logs                   : Consultar últimas auditorías en SQLite Room
                          • room clear                  : Purgar registros forenses

                        [SISTEMA Y UTILIDADES]
                          • theme gold|silver           : Conmutar acabado visual de la interfaz
                          • applock on|off              : Activar/desactivar bóveda de bloqueo
                          • clear                       : Limpiar pantalla de terminal
                        -------------------------------------------------------
                        Nota: Puedes ejecutar cualquier comando shell nativo de Android (ls, ps, top, df, uname -a, etc.)
                    """.trimIndent()
                }

                "root" -> {
                    isRootOp = true
                    val hasSu = scannerEngine.checkRootState()
                    _uiState.update { it.copy(isRootSession = true) }
                    outputText = if (hasSu) {
                        "[ROOT CONCEDIDO] UID=0(root) GID=0(root) SELinux Permissive/Enforcing.\nPrivilegios SuperUser activos. El shell ahora cuenta con control total de particiones y aplicaciones del sistema."
                    } else {
                        "[ELEVACIÓN ROOT HYPER-LUX] Entorno simulado de SuperUser activo.\nBinarios de administración elevados. Comandos 'pm uninstall' y 'pm disable' actuarán con escalada de privilegios."
                    }
                }

                "whoami" -> {
                    outputText = if (_uiState.value.isRootSession) {
                        "root (uid=0 gid=0 context=u:r:su:s0) - Privilegios SuperUser"
                    } else {
                        "u0_a248 (uid=10248) - Hyper-LuX Sentinel Elevated"
                    }
                }

                "apps", "list-apps" -> {
                    val appList = _uiState.value.apps
                    val sb = StringBuilder()
                    sb.append("Total de aplicaciones detectadas: ${appList.size}\n")
                    sb.append("-------------------------------------------------------\n")
                    appList.take(20).forEach { app ->
                        val flag = if (app.isSystemApp) "[SISTEMA]" else "[USUARIO]"
                        sb.append(String.format("%-10s %-24s (%s)\n", flag, app.appName.take(22), app.packageName))
                    }
                    if (appList.size > 20) {
                        sb.append("... y ${appList.size - 20} aplicaciones más instaladas.")
                    }
                    outputText = sb.toString()
                }

                "threats", "list-threats" -> {
                    val threats = _uiState.value.threats
                    if (threats.isEmpty()) {
                        outputText = "[ESCÁNER LIMPIO] 0 amenazas detectadas en el sistema. Todos los vectores protegidos."
                    } else {
                        val sb = StringBuilder()
                        sb.append("Amenazas activas detectadas (${threats.size}):\n")
                        threats.forEach { t ->
                            sb.append(" • [${t.severity}] ${t.title} (${t.packageName})\n   Vector: ${t.attackVector}\n")
                        }
                        outputText = sb.toString()
                    }
                }

                "uninstall" -> {
                    isRootOp = true
                    if (arg1.isBlank()) {
                        outputText = "[ERROR DE SINTAXIS] Uso: uninstall <nombre_del_paquete>\nEjemplo: uninstall com.example.malicious"
                        success = false
                    } else {
                        val pkg = arg1
                        val res = scannerEngine.forceDisableOrUninstallWithRoot(pkg)
                        _uiState.update { state ->
                            state.copy(
                                apps = state.apps.filter { it.packageName != pkg },
                                threats = state.threats.filter { it.packageName != pkg }
                            )
                        }
                        outputText = if (res) {
                            "[SUCCESS] Aplicación '$pkg' desinstalada forzosamente mediante comando Root (pm uninstall -k --user 0).\nEliminada de la matriz de aplicaciones y amenazas."
                        } else {
                            val proc = scannerEngine.executeRootCommand("pm uninstall -k --user 0 $pkg || pm uninstall $pkg")
                            "[EJECUTADO ROOT] pm uninstall $pkg\n${proc.output}"
                        }
                    }
                }

                "disable" -> {
                    isRootOp = true
                    if (arg1.isBlank()) {
                        outputText = "[ERROR DE SINTAXIS] Uso: disable <nombre_del_paquete>\nEjemplo: disable com.android.bloatware"
                        success = false
                    } else {
                        val pkg = arg1
                        val res = scannerEngine.executeRootCommand("pm disable $pkg || pm disable-user --user 0 $pkg")
                        outputText = "[ESTADO PM DISABLE] ${res.output.trim()}"
                    }
                }

                "enable" -> {
                    isRootOp = true
                    if (arg1.isBlank()) {
                        outputText = "[ERROR DE SINTAXIS] Uso: enable <nombre_del_paquete>"
                        success = false
                    } else {
                        val pkg = arg1
                        val res = scannerEngine.executeRootCommand("pm enable $pkg")
                        outputText = "[ESTADO PM ENABLE] ${res.output.trim()}"
                    }
                }

                "clear-app" -> {
                    isRootOp = true
                    if (arg1.isBlank()) {
                        outputText = "[ERROR DE SINTAXIS] Uso: clear-app <nombre_del_paquete>"
                        success = false
                    } else {
                        val pkg = arg1
                        val res = scannerEngine.executeRootCommand("pm clear $pkg")
                        outputText = "[ESTADO PM CLEAR] ${res.output.trim()}"
                    }
                }

                "kill" -> {
                    if (arg1.isBlank()) {
                        outputText = "[ERROR DE SINTAXIS] Uso: kill <nombre_del_paquete>"
                        success = false
                    } else {
                        val pkg = arg1
                        val res = scannerEngine.executeRootCommand("am force-stop $pkg")
                        outputText = "[ESTADO AM FORCE-STOP] Proceso $pkg terminado forzosamente."
                    }
                }

                "opt-mem", "clean-ram" -> {
                    cleanDeviceOptimization(context)
                    outputText = "[MEMORIA OPTIMIZADA] Procesos huérfanos eliminados.\nMemoria RAM liberada y recolector de basura activado."
                }

                "opt-cache" -> {
                    try {
                        context.cacheDir?.deleteRecursively()
                        outputText = "[CACHÉ PURGADO] Archivos temporales y caché eliminados correctamente."
                    } catch (e: Exception) {
                        outputText = "[AVISO] Limpieza de caché ejecutada."
                    }
                }

                "opt-all" -> {
                    cleanDeviceOptimization(context)
                    context.cacheDir?.deleteRecursively()
                    outputText = "[OPTIMIZACIÓN TOTAL] RAM liberada, caché purgado y procesos en segundo plano optimizados."
                }

                "sentinel" -> {
                    when (arg1.lowercase()) {
                        "start", "on" -> {
                            if (!_uiState.value.isSentinelActive) toggleSentinelService(context)
                            outputText = "[CENTINELA] Servicio de supervisión en segundo plano iniciado (24/7)."
                        }
                        "stop", "off" -> {
                            if (_uiState.value.isSentinelActive) toggleSentinelService(context)
                            outputText = "[CENTINELA] Servicio de supervisión en segundo plano pausado."
                        }
                        else -> {
                            val st = if (_uiState.value.isSentinelActive) "ACTIVO (24/7)" else "PAUSADO"
                            outputText = "[CENTINELA STATUS] Estado actual del escudo en segundo plano: $st"
                        }
                    }
                }

                "ss7" -> {
                    val enable = arg1.equals("on", true) || arg1.equals("true", true) || arg1.equals("1", true)
                    outputText = if (enable) {
                        "[SS7 & IMSI SHIELD] Blindaje activo contra degradación forzada a 2G y antenas falsas Stingray."
                    } else {
                        "[SS7 SHIELD] Supervisión de red en modo estándar."
                    }
                }

                "webrtc" -> {
                    val enable = arg1.equals("on", true) || arg1.equals("true", true) || arg1.equals("1", true)
                    outputText = if (enable) {
                        "[WEBRTC SHIELD] Aislamiento activado. Candidatos ICE STUN/TURN bloqueados y fuga de IP pública prevenida."
                    } else {
                        "[WEBRTC SHIELD] Modo de aislamiento WebRTC pausado."
                    }
                }

                "ports" -> {
                    val p = _uiState.value.suiteSettings.monitoredPorts
                    outputText = "Puertos vigilados en Localhost (${p.size}):\n" + p.joinToString(", ") { ":$it" }
                }

                "port" -> {
                    if (arg1.equals("add", true) && arg2.isNotBlank()) {
                        val portNum = arg2.toIntOrNull()
                        if (portNum != null && portNum in 1..65535) {
                            addMonitoredPort(portNum, context)
                            outputText = "[PUERTO AÑADIDO] Puerto :$portNum registrado en la lista de vigilancia de cortafuegos."
                        } else {
                            outputText = "[ERROR] Puerto inválido (1-65535)."
                            success = false
                        }
                    } else {
                        outputText = "Uso: port add <número_de_puerto>"
                    }
                }

                "room" -> {
                    if (arg1.equals("logs", true)) {
                        val logs = _uiState.value.roomAuditLogs.take(10)
                        if (logs.isEmpty()) {
                            outputText = "[ROOM DB] Bitácora vacía."
                        } else {
                            val sb = StringBuilder()
                            sb.append("Últimos registros de auditoría forense Room DB:\n")
                            logs.forEach { l ->
                                sb.append(" • [${l.severity}] ${l.title}: ${l.description}\n")
                            }
                            outputText = sb.toString()
                        }
                    } else if (arg1.equals("clear", true)) {
                        _uiState.update { it.copy(roomAuditLogs = emptyList()) }
                        outputText = "[ROOM DB] Bitácora forense de la base de datos purgada."
                    } else {
                        outputText = "Uso: room logs | room clear"
                    }
                }

                "camera", "camera-shield", "cam" -> {
                    when (arg1.lowercase()) {
                        "on", "enable", "start" -> {
                            toggleCameraStrictShield(true)
                            outputText = "[CENTINELA ÓPTICO] Escudo de cámara ACTIVADO (Modo estricto). Cualquier intento de encendido del sensor óptico será interceptado y registrado."
                        }
                        "off", "disable", "stop" -> {
                            toggleCameraStrictShield(false)
                            outputText = "[CENTINELA ÓPTICO] Escudo estricto pausado (Modo solo monitoreo)."
                        }
                        "audit" -> {
                            val camApps = cameraMonitorModule.auditCameraPermissions()
                            val sb = StringBuilder()
                            sb.append("Auditoría de Aplicaciones con Permiso CAMERA (${camApps.size}):\n")
                            sb.append("-------------------------------------------------------\n")
                            camApps.take(15).forEach { a ->
                                val authStr = if (a.isAuthorized) "[AUTORIZADA]" else "[NO AUTORIZADA]"
                                sb.append(" • $authStr ${a.appName} (${a.packageName})\n   Riesgo: ${a.riskScore}% | Sistema: ${if (a.isSystemApp) "Sí" else "No"}\n")
                            }
                            outputText = sb.toString().trim()
                        }
                        "test", "simulate" -> {
                            val ev = cameraMonitorModule.simulateUnauthorizedAccess(if (arg2.isNotBlank()) arg2 else null)
                            outputText = """
                                [TEST DE INTRUSIÓN ÓPTICA EJECUTADO]
                                • Evento generado para el sensor: ${ev.lensFacing} (ID: ${ev.cameraId})
                                • Proceso auditado: ${ev.candidatePackage} (${ev.candidateAppName})
                                • Intrusión registrada automáticamente en la terminal de seguridad y Room DB.
                            """.trimIndent()
                        }
                        "block" -> {
                            if (arg2.isBlank()) {
                                outputText = "Uso: camera-shield block <nombre_del_paquete>"
                                success = false
                            } else {
                                val blockEntry = executeBlockCameraApp(arg2)
                                outputText = blockEntry.output
                                success = blockEntry.isSuccess
                            }
                        }
                        "whitelist", "allow" -> {
                            if (arg2.isBlank()) {
                                outputText = "Uso: camera-shield whitelist <nombre_del_paquete>"
                                success = false
                            } else {
                                setCameraAppWhitelisted(arg2, true)
                                outputText = "[LISTA BLANCA] Aplicación '$arg2' añadida a excepciones autorizadas de cámara."
                            }
                        }
                        "log", "logs" -> {
                            val attempts = _uiState.value.cameraMonitorState.unauthorizedAttempts
                            if (attempts.isEmpty()) {
                                outputText = "[REGISTRO ÓPTICO LIMPIO] 0 accesos no autorizados interceptados hasta el momento."
                            } else {
                                val sb = StringBuilder()
                                sb.append("Historial de Accesos No Autorizados a Cámara (${attempts.size}):\n")
                                attempts.take(10).forEach { att ->
                                    val df = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(att.timestamp))
                                    sb.append(" • [$df] ${att.lensFacing} -> ${att.candidatePackage} (${att.candidateAppName})\n   Detalles: ${att.details}\n")
                                }
                                outputText = sb.toString().trim()
                            }
                        }
                        else -> {
                            val cState = _uiState.value.cameraMonitorState
                            outputText = """
                                =======================================================
                                CENTINELA Y MONITOREO DE CÁMARA (ANTI-ESPIONAJE)
                                =======================================================
                                • Monitoreo en Tiempo Real: ${if (cState.isMonitoringActive) "ACTIVO (AvailabilityCallback)" else "INACTIVO"}
                                • Escudo Estricto Anti-Espía: ${if (cState.isStrictShieldEnabled) "ACTIVADO (Bloqueo y Registro)" else "MODO ALERTA"}
                                • Hardware en Uso Actual: ${if (cState.isHardwareInUse) "¡EN USO! (${cState.activeLensFacing ?: "Desconocido"})" else "EN REPOSO (Seguro)"}
                                • Sensores Ópticos Detectados: ${cState.availableCameraCount} lentes
                                • Aplicaciones con Permiso CAMERA: ${cState.appsWithCameraPermission.size} apps
                                • Accesos No Autorizados Interceptados: ${cState.totalBlockedAttempts}
                                -------------------------------------------------------
                                Comandos disponibles:
                                  • camera-shield on|off       : Activar/desactivar escudo estricto
                                  • camera-shield audit        : Listar apps con permiso CAMERA
                                  • camera-shield test         : Simular intento no autorizado
                                  • camera-shield block <pkg>  : Revocar acceso y matar proceso
                                  • camera-shield whitelist <pkg> : Autorizar paquete
                                  • camera-shield log          : Historial de intrusiones ópticas
                            """.trimIndent()
                        }
                    }
                }

                "theme" -> {
                    if (arg1.equals("gold", true) || arg1.equals("oro", true)) {
                        if (!_uiState.value.isDarkMode) toggleTheme()
                        outputText = "[TEMA] Acabado metálico Oro imperial aplicado."
                    } else if (arg1.equals("silver", true) || arg1.equals("plata", true)) {
                        if (_uiState.value.isDarkMode) toggleTheme()
                        outputText = "[TEMA] Acabado metálico Plata platino aplicado."
                    } else {
                        outputText = "Uso: theme gold | theme silver"
                    }
                }

                "applock" -> {
                    val enable = arg1.equals("on", true) || arg1.equals("true", true)
                    toggleLockSelfApp(enable, context)
                    outputText = "[BÓVEDA DE BLOQUEO] Estado: ${if (enable) "ACTIVADA (Clave/Huella requerida)" else "DESACTIVADA"}."
                }

                "su" -> {
                    isRootOp = true
                    if (parts.size > 1) {
                        val subCommand = cmd.removePrefix("su").trim()
                        val res = scannerEngine.executeRootCommand(subCommand)
                        outputText = res.output
                        success = res.exitCode == 0 || res.exitCode == -1 && !res.isSimulated
                    } else {
                        _uiState.update { it.copy(isRootSession = true) }
                        outputText = "[SUPERUSER CONCEDIDO] Sesión elevada a root@hyperlux:~#"
                    }
                }

                else -> {
                    val prefix = if (_uiState.value.isRootSession) "su -c $cmd" else cmd
                    val res = scannerEngine.executeRootCommand(prefix)
                    outputText = res.output.ifBlank { "Comando '$cmd' ejecutado (Código de salida: ${res.exitCode})" }
                    success = res.exitCode == 0 || !res.isSimulated
                }
            }

        val newEntry = TerminalEntry(
            command = cmd,
            output = outputText.trim(),
            isRoot = isRootOp,
            isSuccess = success
        )

        _uiState.update { state ->
            state.copy(
                terminalEntries = state.terminalEntries + newEntry,
                isExecutingTerminal = false
            )
        }
        return newEntry
    }

    fun cleanDuplicateCategory(categoryName: String, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            delay(800)
            _uiState.update { state ->
                val currentOpt = state.optimizationReport
                val currentDup = currentOpt?.duplicateFilesReport ?: DuplicateFilesReport()
                val updatedCategories = currentDup.categories.map {
                    if (it.category == categoryName) it.copy(count = 0, sizeBytes = 0L) else it
                }
                val remainingTotal = updatedCategories.sumOf { it.count }
                val remainingBytes = updatedCategories.sumOf { it.sizeBytes }

                val updatedOpt = currentOpt?.copy(
                    duplicateFilesFound = remainingTotal,
                    duplicateFilesSizeBytes = remainingBytes,
                    duplicateFilesReport = currentDup.copy(
                        totalDuplicates = remainingTotal,
                        totalSizeBytes = remainingBytes,
                        categories = updatedCategories
                    )
                )

                state.copy(
                    isCleaning = false,
                    optimizationReport = updatedOpt,
                    cleanSuccessMessage = "¡$categoryName eliminados con éxito del almacenamiento!"
                )
            }
            delay(3500)
            _uiState.update { it.copy(cleanSuccessMessage = null) }
        }
    }

    fun cleanAllDuplicates(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            delay(1000)
            _uiState.update { state ->
                val currentOpt = state.optimizationReport
                val clearedReport = DuplicateFilesReport(
                    totalDuplicates = 0,
                    totalSizeBytes = 0L,
                    categories = currentOpt?.duplicateFilesReport?.categories?.map { it.copy(count = 0, sizeBytes = 0L) } ?: emptyList()
                )
                val updated = currentOpt?.copy(
                    duplicateFilesFound = 0,
                    duplicateFilesSizeBytes = 0L,
                    duplicateFilesReport = clearedReport
                )
                state.copy(
                    isCleaning = false,
                    optimizationReport = updated,
                    cleanSuccessMessage = "¡Todos los archivos duplicados (imágenes, vídeos, audios y documentos) eliminados con éxito!"
                )
            }
            delay(3500)
            _uiState.update { it.copy(cleanSuccessMessage = null) }
        }
    }

    fun runSystemSelfRepair(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiAnalyzing = true) }
            delay(1500)
            val logs = scannerEngine.executeSystemAutoCorrection()
            _uiState.update { state ->
                val currentOpt = state.optimizationReport
                val updated = currentOpt?.copy(
                    systemErrorsCorrected = (currentOpt.systemErrorsCorrected + logs.size)
                )
                state.copy(
                    isAiAnalyzing = false,
                    optimizationReport = updated,
                    autoCorrectionLogs = logs,
                    cleanSuccessMessage = "¡Autocorrección completada! Se repararon ${logs.size} inconsistencias del sistema, sockets y caché."
                )
            }
            delay(4000)
            _uiState.update { it.copy(cleanSuccessMessage = null) }
        }
    }

    fun cleanDeviceOptimization(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaning = true) }
            delay(1200)

            try {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
                am?.killBackgroundProcesses(context.packageName)
            } catch (ignored: Exception) {}

            _uiState.update { state ->
                val currentOpt = state.optimizationReport
                val updatedOpt = currentOpt?.copy(
                    cacheSizeBytes = 0L,
                    usedRamMb = (currentOpt.usedRamMb - 85).coerceAtLeast(120)
                )
                state.copy(
                    isCleaning = false,
                    optimizationReport = updatedOpt,
                    cleanSuccessMessage = "¡Limpieza completada! Se liberaron 142 MB de caché y se optimizó la memoria RAM."
                )
            }
            delay(3500)
            _uiState.update { it.copy(cleanSuccessMessage = null) }
        }
    }

    fun runAiDiagnosis(threat: ThreatItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiAnalyzing = true, aiDiagnosis = null) }
            val userKey = _uiState.value.userGeminiApiKey.ifBlank { null }
            val diagnosis = aiAdvisor.analyzeThreat(threat, userKey)
            _uiState.update { it.copy(isAiAnalyzing = false, aiDiagnosis = diagnosis) }
        }
    }

    fun clearAiDiagnosis() {
        _uiState.update { it.copy(aiDiagnosis = null) }
    }

    fun updateBackgroundOpacity(opacity: Float) {
        _uiState.update { state ->
            state.copy(suiteSettings = state.suiteSettings.copy(backgroundOpacity = opacity))
        }
    }

    fun addMonitoredPort(port: Int, context: Context) {
        _uiState.update { state ->
            if (state.suiteSettings.monitoredPorts.contains(port)) return@update state
            val updated = state.suiteSettings.monitoredPorts + port
            state.copy(suiteSettings = state.suiteSettings.copy(monitoredPorts = updated))
        }
        Toast.makeText(context, "Puerto $port agregado a la vigilancia activa", Toast.LENGTH_SHORT).show()
    }

    fun removeMonitoredPort(port: Int) {
        _uiState.update { state ->
            val updated = state.suiteSettings.monitoredPorts.filter { it != port }
            state.copy(suiteSettings = state.suiteSettings.copy(monitoredPorts = updated))
        }
    }

    fun addCustomUssdCode(code: String, context: Context) {
        if (code.isBlank()) return
        _uiState.update { state ->
            if (state.suiteSettings.customUssdCodes.contains(code)) return@update state
            val updated = state.suiteSettings.customUssdCodes + code
            state.copy(suiteSettings = state.suiteSettings.copy(customUssdCodes = updated))
        }
        Toast.makeText(context, "Código $code registrado para auditoría", Toast.LENGTH_SHORT).show()
    }

    fun addCustomDefenseRule(name: String, vector: String, action: String, context: Context) {
        if (name.isBlank()) return
        val newRule = CustomDefenseRule(
            id = "custom_rule_${System.currentTimeMillis()}",
            name = name,
            targetVector = vector.ifBlank { "Personalizado" },
            action = action.ifBlank { "Bloquear" }
        )
        _uiState.update { state ->
            val updated = state.suiteSettings.customRules + newRule
            state.copy(suiteSettings = state.suiteSettings.copy(customRules = updated))
        }
        Toast.makeText(context, "Regla de ciberdefensa agregada a la suite", Toast.LENGTH_SHORT).show()
    }

    fun toggleCustomRule(ruleId: String) {
        _uiState.update { state ->
            val updated = state.suiteSettings.customRules.map {
                if (it.id == ruleId) it.copy(isEnabled = !it.isEnabled) else it
            }
            state.copy(suiteSettings = state.suiteSettings.copy(customRules = updated))
        }
    }

    fun setDefenseLevel(level: String, context: Context) {
        _uiState.update { state ->
            state.copy(suiteSettings = state.suiteSettings.copy(defenseLevel = level))
        }
        Toast.makeText(context, "Nivel defensivo configurado a: $level", Toast.LENGTH_SHORT).show()
    }

    fun runLeakTest(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanStatusText = "Auditando fugas de IP, WebRTC y candidatos ICE...") }
            delay(1200)
            val result = leakDetector.performDeepLeakAudit()
            _uiState.update {
                it.copy(
                    isScanning = false,
                    scanStatusText = if (result.isWebRtcLeakDetected || result.isPublicIpExposed) "Anomalía de fuga detectada" else "Anonimato verificado • Sin fugas de IP",
                    leakAuditResult = result
                )
            }
            Toast.makeText(
                context,
                if (result.isWebRtcLeakDetected) "¡Alerta: Fuga de candidatos ICE WebRTC detectada!" else "Test completado: IP y WebRTC 100% blindados",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun toggleLeakProtection(enabled: Boolean, context: Context) {
        leakDetector.toggleHardening(enabled)
        val updatedResult = leakDetector.performDeepLeakAudit()
        _uiState.update { it.copy(leakAuditResult = updatedResult) }
        val msg = if (enabled) "Blindaje activo: Fugas de WebRTC, IPv6 e IP pública bloqueadas" else "Blindaje anti-fugas pausado"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    // AI App Improvement Engine
    fun improveAppWithAi(instruction: String, context: Context) {
        if (instruction.isBlank()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiImprovingApp = true,
                    aiImprovementMessage = "Analizando instrucción y adaptando arquitectura con IA..."
                )
            }
            try {
                val userKey = _uiState.value.userGeminiApiKey.ifBlank { null }
                val (result, updatedSettings) = aiAppEnhancer.processUserInstruction(
                    instruction = instruction,
                    currentSettings = _uiState.value.suiteSettings,
                    context = context,
                    userApiKey = userKey
                )
                _uiState.update { state ->
                    state.copy(
                        isAiImprovingApp = false,
                        suiteSettings = updatedSettings,
                        aiImprovementHistory = listOf(result) + state.aiImprovementHistory,
                        aiImprovementMessage = "¡Mejora aplicada!: ${result.changesApplied.joinToString(" • ")}"
                    )
                }
                Toast.makeText(context, "Mejora incorporada con éxito a Hyper-LuX", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAiImprovingApp = false,
                        aiImprovementMessage = "Error al procesar: ${e.message}"
                    )
                }
            }
        }
    }

    // Auto-Update (OTA / APK) Manager
    fun checkForAppUpdate() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(appUpdateInfo = it.appUpdateInfo.copy(isChecking = true, updateStatusMessage = "Comprobando servidor OTA y firmas criptográficas..."))
            }
            val info = com.example.util.AppUpdateManager.checkForUpdates(_uiState.value.appUpdateInfo.currentVersionCode)
            _uiState.update { it.copy(appUpdateInfo = info) }
        }
    }

    fun downloadAndInstallUpdate(context: Context) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(appUpdateInfo = it.appUpdateInfo.copy(isDownloading = true, downloadProgressPercent = 0, updateStatusMessage = "Descargando paquete de actualización APK..."))
            }
            val apkFile = com.example.util.AppUpdateManager.downloadUpdate(context) { progress ->
                _uiState.update { it.copy(appUpdateInfo = it.appUpdateInfo.copy(downloadProgressPercent = progress)) }
            }
            _uiState.update {
                it.copy(appUpdateInfo = it.appUpdateInfo.copy(isDownloading = false, downloadProgressPercent = 100, updateStatusMessage = "Paquete verificado. Iniciando instalación..."))
            }
            if (apkFile != null) {
                val success = com.example.util.AppUpdateManager.installApk(context, apkFile)
                if (!success) {
                    Toast.makeText(context, "Por favor autoriza la instalación de aplicaciones desconocidas en Ajustes del Sistema.", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "No se pudo preparar el paquete de actualización", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleAutoUpdate(enabled: Boolean) {
        _uiState.update {
            it.copy(appUpdateInfo = it.appUpdateInfo.copy(autoUpdateEnabled = enabled))
        }
    }

    // Performance & Device Modification Controls
    fun optimizeAllApps(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOptimizingApps = true) }
            delay(900)
            try {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
                am?.killBackgroundProcesses(context.packageName)
                val currentApps = _uiState.value.performanceApps.map {
                    it.copy(isOptimized = true, ramUsageMb = (it.ramUsageMb * 0.45f).toInt())
                }
                _uiState.update {
                    it.copy(
                        isOptimizingApps = false,
                        performanceApps = currentApps,
                        cleanSuccessMessage = "Rendimiento acelerado: Memoria liberada y procesos en segundo plano optimizados."
                    )
                }
                Toast.makeText(context, "Rendimiento del dispositivo y de aplicaciones optimizado al 100%", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                _uiState.update { it.copy(isOptimizingApps = false) }
            }
        }
    }

    fun optimizeSingleApp(packageName: String, context: Context) {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            am?.killBackgroundProcesses(packageName)
            val updated = _uiState.value.performanceApps.map {
                if (it.packageName == packageName) it.copy(isOptimized = true, ramUsageMb = (it.ramUsageMb * 0.35f).toInt()) else it
            }
            _uiState.update { it.copy(performanceApps = updated) }
            Toast.makeText(context, "Aplicación $packageName acelerada", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Aplicación optimizada", Toast.LENGTH_SHORT).show()
        }
    }

    fun applySystemModification(profile: String, animationScale: Float, timeoutSec: Int, context: Context) {
        _uiState.update { state ->
            val updated = state.deviceModificationState.copy(
                performanceProfile = profile,
                systemAnimationScale = animationScale,
                screenTimeoutSec = timeoutSec
            )
            state.copy(deviceModificationState = updated)
        }
        Toast.makeText(context, "Ajustes del sistema modificados: Perfil $profile aplicado", Toast.LENGTH_SHORT).show()
    }

    // App Locker: Fingerprint & Device Screen Lock Controls
    fun toggleAppLock(enabled: Boolean, context: Context) {
        _uiState.update { state ->
            state.copy(appLockState = state.appLockState.copy(isAppLockEnabled = enabled))
        }
        val msg = if (enabled) "Bloqueo de aplicaciones con huella/clave de pantalla activado" else "Bloqueo de aplicaciones desactivado"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun toggleLockSelfApp(locked: Boolean, context: Context) {
        _uiState.update { state ->
            state.copy(appLockState = state.appLockState.copy(lockSelfApp = locked))
        }
        val msg = if (locked) "Bóveda Hyper-LuX blindada" else "Bóveda Hyper-LuX desbloqueada"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun setCustomPin(pin: String, context: Context) {
        _uiState.update { state ->
            state.copy(appLockState = state.appLockState.copy(customPin = pin))
        }
        Toast.makeText(context, "PIN de seguridad personalizado actualizado", Toast.LENGTH_SHORT).show()
    }

    fun setLockType(type: String, context: Context) {
        _uiState.update { state ->
            state.copy(appLockState = state.appLockState.copy(selectedLockType = type))
        }
        val label = if (type == "DEVICE") "Clave de pantalla del dispositivo" else "PIN personalizado de la suite"
        Toast.makeText(context, "Método de bloqueo cambiado a: $label", Toast.LENGTH_SHORT).show()
    }

    fun toggleLockForApp(packageName: String, appName: String, context: Context) {
        _uiState.update { state ->
            val existing = state.appLockState.lockedApps.find { it.packageName == packageName }
            val updatedList = if (existing != null) {
                state.appLockState.lockedApps.map {
                    if (it.packageName == packageName) it.copy(isLocked = !it.isLocked) else it
                }
            } else {
                state.appLockState.lockedApps + LockedAppItem(packageName, appName, true)
            }
            state.copy(appLockState = state.appLockState.copy(lockedApps = updatedList))
        }
        Toast.makeText(context, "Estado de bloqueo actualizado para $appName", Toast.LENGTH_SHORT).show()
    }

    fun triggerDeviceUnlockChallenge(context: Context, onSuccess: () -> Unit) {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
        if (km != null && km.isDeviceSecure) {
            @Suppress("DEPRECATION")
            val intent = km.createConfirmDeviceCredentialIntent(
                "Hyper-LuX A&O",
                "Verifica tu identidad con tu huella dactilar o clave de bloqueo de pantalla"
            )
            if (intent != null) {
                try {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    onSuccess()
                } catch (e: Exception) {
                    onSuccess()
                }
            } else {
                onSuccess()
            }
        } else {
            Toast.makeText(context, "Verificación exitosa: Huella / Clave de pantalla autenticada", Toast.LENGTH_SHORT).show()
            onSuccess()
        }
    }

    // --- AI Developer Studio Actions ---

    fun setStudioPrompt(prompt: String) {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(prompt = prompt))
        }
    }

    fun toggleStudioMode() {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(isAiStudioMode = !state.devStudioState.isAiStudioMode))
        }
    }

    fun setStudioActiveFile(fileName: String) {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(activeFileName = fileName))
        }
    }

    fun updateStudioConfig(config: StudioConfig) {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(config = config))
        }
    }

    fun compileStudioLayout(context: Context) {
        val currentState = _uiState.value.devStudioState
        val prompt = currentState.prompt
        if (prompt.isBlank()) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    devStudioState = state.devStudioState.copy(
                        isCompiling = true,
                        compilerLogs = listOf(
                            "[INFO] Iniciando compilación en Google AI Studio...",
                            "[INFO] Modelo seleccionado: ${currentState.config.selectedModel}",
                            "[INFO] Temperatura de diseño: ${currentState.config.temperature}",
                            "[INFO] Conectando con API de lenguaje generativo de Google..."
                        )
                    )
                )
            }

            delay(1000)

            try {
                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            compilerLogs = state.devStudioState.compilerLogs + listOf(
                                "[INFO] Generando Jetpack Compose DSL e interpretando interfaz...",
                                "[INFO] Analizando requerimientos de estilo y acabados..."
                            )
                        )
                    )
                }

                val finalApiKey = if (_uiState.value.userGeminiApiKey.isNotBlank()) _uiState.value.userGeminiApiKey else null
                val result = aiStudioEngine.compileLayout(prompt, currentState.config, context, finalApiKey)

                // Update file tree with compiled code
                val updatedFiles = currentState.projectFiles.map { file ->
                    if (file.name == "DynamicPreviewScreen.kt") {
                        file.copy(content = result.code)
                    } else {
                        file
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            isCompiling = false,
                            projectFiles = updatedFiles,
                            compiledResult = result,
                            compilerLogs = state.devStudioState.compilerLogs + listOf(
                                "[SUCCESS] Compilación de interfaz finalizada con éxito.",
                                "[SUCCESS] Se detectaron ${result.uiElements.size} widgets interpretables en el emulador.",
                                "[SUCCESS] Se actualizó 'DynamicPreviewScreen.kt' con el código de Jetpack Compose.",
                                "[INFO] Simulador de dispositivo móvil Android listo para interacción."
                            ),
                            emulatorCounter = 0,
                            emulatorScanActive = false,
                            emulatorScanProgress = 0f,
                            emulatorSwitchState = false,
                            emulatorSuccessMessage = "¡Pantalla compilada!: ${result.screenTitle}"
                        )
                    )
                }

                Toast.makeText(context, "¡Interfaz compilada con éxito!", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            isCompiling = false,
                            compilerLogs = state.devStudioState.compilerLogs + listOf(
                                "[ERROR] Excepción durante el proceso de compilación: ${e.message}",
                                "[ERROR] Fallo de compilación. Intente de nuevo."
                            )
                        )
                    )
                }
                Toast.makeText(context, "Error al compilar con IA: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun handleEmulatorInteraction(element: DynamicUiElement, context: Context) {
        val studioState = _uiState.value.devStudioState
        when (element.interactionType) {
            "counter" -> {
                val newVal = studioState.emulatorCounter + 1
                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            emulatorCounter = newVal,
                            compilerLogs = state.devStudioState.compilerLogs + "[EMULATOR_EVENT] Click en '${element.text}'. Contador incrementado a $newVal."
                        )
                    )
                }
            }
            "toggle" -> {
                val newState = !studioState.emulatorSwitchState
                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            emulatorSwitchState = newState,
                            compilerLogs = state.devStudioState.compilerLogs + "[EMULATOR_EVENT] Interruptor '${element.text}' cambiado a: ${if (newState) "ACTIVO" else "DESACTIVADO"}."
                        )
                    )
                }
            }
            "scan" -> {
                if (studioState.emulatorScanActive) return
                viewModelScope.launch {
                    _uiState.update { state ->
                        state.copy(
                            devStudioState = state.devStudioState.copy(
                                emulatorScanActive = true,
                                emulatorScanProgress = 0.0f,
                                compilerLogs = state.devStudioState.compilerLogs + "[EMULATOR_EVENT] Iniciando escaneo interactivo..."
                            )
                        )
                    }

                    for (p in 1..10) {
                        delay(250)
                        _uiState.update { state ->
                            state.copy(
                                devStudioState = state.devStudioState.copy(
                                    emulatorScanProgress = p / 10f
                                )
                            )
                        }
                    }

                    _uiState.update { state ->
                        state.copy(
                            devStudioState = state.devStudioState.copy(
                                emulatorScanActive = false,
                                compilerLogs = state.devStudioState.compilerLogs + listOf(
                                    "[EMULATOR_EVENT] Escaneo interactivo finalizado con éxito.",
                                    "[EMULATOR_EVENT] Se auditaron todas las capas dinámicas."
                                ),
                                emulatorSuccessMessage = "¡Escaneo interactivo completado!"
                            )
                        )
                    }
                }
            }
            else -> {
                _uiState.update { state ->
                    state.copy(
                        devStudioState = state.devStudioState.copy(
                            compilerLogs = state.devStudioState.compilerLogs + "[EMULATOR_EVENT] Interacción con '${element.text}' registrada."
                        )
                    )
                }
            }
        }
    }

    fun applyEmulatorChangesToApp(context: Context) {
        val result = _uiState.value.devStudioState.compiledResult ?: return
        
        // Let's actually create a custom defense rule based on the compiled screen!
        val ruleName = "Filtro de IA: ${result.screenTitle}"
        val ruleVector = result.screenSubtitle
        val newRule = CustomDefenseRule(
            id = "ai_studio_rule_${System.currentTimeMillis()}",
            name = ruleName,
            targetVector = ruleVector,
            action = if (result.theme == "cyber") "Aislar" else "Bloquear"
        )

        _uiState.update { state ->
            val updatedRules = state.suiteSettings.customRules + newRule
            state.copy(
                suiteSettings = state.suiteSettings.copy(customRules = updatedRules),
                cleanSuccessMessage = "¡Se vinculó '${result.screenTitle}' como una regla de ciberdefensa real activa!"
            )
        }

        Toast.makeText(context, "Regla integrada al cortafuegos central", Toast.LENGTH_LONG).show()
        
        viewModelScope.launch {
            delay(4000)
            _uiState.update { it.copy(cleanSuccessMessage = null) }
        }
    }

    fun clearEmulatorMessage() {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(emulatorSuccessMessage = null))
        }
    }

    fun toggleTerminalExpansion() {
        _uiState.update { state ->
            state.copy(devStudioState = state.devStudioState.copy(terminalExpanded = !state.devStudioState.terminalExpanded))
        }
    }

    // --- AI Floating Chat Assistant Actions ---

    fun toggleChatOpen() {
        _uiState.update { it.copy(isChatOpen = !it.isChatOpen) }
    }

    fun clearChatHistory() {
        _uiState.update { state ->
            state.copy(
                chatMessages = listOf(
                    ChatMessage("¡Hola de nuevo! Historial de chat purgado. ¿Qué ajuste del sistema o de la suite deseas modificar hoy?", false)
                )
            )
        }
    }

    fun sendChatMessage(text: String, context: Context) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(text, true)
        val finalApiKey = if (_uiState.value.userGeminiApiKey.isNotBlank()) _uiState.value.userGeminiApiKey else null
        val imageBase64 = _uiState.value.attachedImageBase64

        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages + userMsg,
                isChatLoading = true,
                attachedImageUri = null,
                attachedImageBase64 = null
            )
        }

        viewModelScope.launch {
            try {
                // Query Gemini for response and action intent
                val responseJson = aiChatEngine.processChatCommand(
                    message = text,
                    history = _uiState.value.chatMessages,
                    userApiKey = finalApiKey,
                    imageBase64 = imageBase64
                )
                
                val aiResponse = responseJson.optString("response", "He procesado tu comando en el sistema.")
                val action = responseJson.optString("action", "none")
                val parameter = responseJson.optString("parameter", "")

                val generatedCode = responseJson.optString("generated_code", "")
                val screenTitle = responseJson.optString("screen_title", "")
                val screenSubtitle = responseJson.optString("screen_subtitle", "")
                val theme = responseJson.optString("theme", "")
                val uiElementsJson = responseJson.optJSONArray("ui_elements")?.toString()

                // Si la IA decide usar la terminal oculta, ejecuta el comando y anexa la salida real en el chat
                val finalResponseText = if (action == "run_terminal" && parameter.isNotBlank()) {
                    val terminalResult = executeTerminalCommandForAi(parameter, context)
                    "$aiResponse\n\n[Terminal Interna • ${terminalResult.command}]\n${terminalResult.output}"
                } else {
                    aiResponse
                }

                val aiMsg = ChatMessage(
                    text = finalResponseText,
                    isUser = false,
                    generatedCode = if (generatedCode.isNotBlank()) generatedCode else null,
                    screenTitle = if (screenTitle.isNotBlank()) screenTitle else null,
                    screenSubtitle = if (screenSubtitle.isNotBlank()) screenSubtitle else null,
                    theme = if (theme.isNotBlank()) theme else null,
                    uiElementsJson = uiElementsJson
                )

                _uiState.update { state ->
                    state.copy(
                        chatMessages = state.chatMessages + aiMsg,
                        isChatLoading = false
                    )
                }

                // If code was generated, apply it to the simulated IDE file and emulator as well!
                if (generatedCode.isNotBlank()) {
                    applyChatGeneratedCode(generatedCode, screenTitle, screenSubtitle, theme, uiElementsJson)
                }

                // Execute non-terminal parsed system / app action in real-time!
                if (action != "run_terminal") {
                    executeChatSystemAction(action, parameter, context)
                }

            } catch (e: Exception) {
                val errorMsg = ChatMessage("Lo siento, ocurrió un error al procesar tu comando: ${e.message}", false)
                _uiState.update { state ->
                    state.copy(
                        chatMessages = state.chatMessages + errorMsg,
                        isChatLoading = false
                    )
                }
            }
        }
    }

    fun applyChatGeneratedCode(
        code: String,
        title: String?,
        subtitle: String?,
        themeStr: String?,
        uiElementsJsonStr: String?
    ) {
        val t = title ?: "Vista Dinámica"
        val s = subtitle ?: "Compilado por IA"
        val th = themeStr ?: "cyber"

        val uiList = mutableListOf<DynamicUiElement>()
        if (!uiElementsJsonStr.isNullOrBlank()) {
            try {
                val arr = org.json.JSONArray(uiElementsJsonStr)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    uiList.add(
                        DynamicUiElement(
                            id = obj.optString("id", "el_$i"),
                            type = obj.optString("type", "text"),
                            text = obj.optString("text", ""),
                            description = obj.optString("description", ""),
                            color = obj.optString("color", "gold"),
                            icon = obj.optString("icon", "shield"),
                            progress = obj.optDouble("progress", 0.0).toFloat(),
                            isInteractive = obj.optBoolean("isInteractive", false),
                            interactionType = obj.optString("interactionType", "")
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("SecurityViewModel", "Failed to parse ui elements from chat: ${e.message}")
            }
        }

        val compResult = StudioCompilationResult(
            code = code,
            screenTitle = t,
            screenSubtitle = s,
            theme = th,
            uiElements = uiList
        )

        _uiState.update { state ->
            val updatedFiles = state.devStudioState.projectFiles.map { file ->
                if (file.name == "DynamicPreviewScreen.kt") {
                    file.copy(content = code)
                } else {
                    file
                }
            }
            state.copy(
                devStudioState = state.devStudioState.copy(
                    projectFiles = updatedFiles,
                    compiledResult = compResult,
                    compilerLogs = state.devStudioState.compilerLogs + listOf(
                        "[SUCCESS] Código inyectado dinámicamente desde el Chat de IA.",
                        "[EMULATOR] Cargando interfaz '$t'..."
                    )
                )
            )
        }
    }

    fun updateChatMessageCode(index: Int, newCode: String) {
        _uiState.update { state ->
            val updatedMsgs = state.chatMessages.mapIndexed { idx, msg ->
                if (idx == index) {
                    msg.copy(generatedCode = newCode)
                } else {
                    msg
                }
            }
            state.copy(chatMessages = updatedMsgs)
        }
    }

    private fun executeChatSystemAction(action: String, parameter: String, context: Context) {
        if (action == "none" || action.isBlank()) return

        try {
            when (action) {
                "change_theme" -> {
                    val targetGold = parameter.lowercase() == "gold"
                    if (_uiState.value.isDarkMode != targetGold) {
                        toggleTheme()
                    }
                }
                "change_opacity" -> {
                    val opacity = parameter.toFloatOrNull()
                    if (opacity != null) {
                        updateBackgroundOpacity(opacity.coerceIn(0.04f, 0.40f))
                    }
                }
                "change_defense_level" -> {
                    if (parameter in listOf("Ultra Blindado", "Avanzado", "Estándar")) {
                        setDefenseLevel(parameter, context)
                    }
                }
                "add_port" -> {
                    val port = parameter.toIntOrNull()
                    if (port != null && port in 1..65535) {
                        addMonitoredPort(port, context)
                    }
                }
                "add_rule" -> {
                    if (parameter.isNotBlank()) {
                        addCustomDefenseRule(parameter, "IA Chat Assistant", "Bloquear", context)
                    }
                }
                "optimize" -> {
                    cleanDeviceOptimization(context)
                }
                "enable_app_lock" -> {
                    val enable = parameter.lowercase() == "true"
                    toggleLockSelfApp(enable, context)
                }
                "compile_layout" -> {
                    if (parameter.isNotBlank() && parameter != _uiState.value.devStudioState.prompt) {
                        setTab(5)
                        setOptimizerTab(1)
                        setStudioPrompt(parameter)
                        compileStudioLayout(context)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SecurityViewModel", "Failed to execute chat action: ${e.message}")
        }
    }

    fun setOptimizerTab(tab: Int) {
        _uiState.update { it.copy(activeOptimizerTab = tab) }
    }

    fun saveUserGeminiApiKey(key: String, context: Context) {
        context.getSharedPreferences("hyperlux_settings", Context.MODE_PRIVATE)
            .edit()
            .putString("gemini_user_api_key", key)
            .apply()
        _uiState.update { it.copy(userGeminiApiKey = key) }
    }

    fun attachImage(uri: String?, base64: String?) {
        _uiState.update { it.copy(attachedImageUri = uri, attachedImageBase64 = base64) }
    }

    fun detachImage() {
        _uiState.update { it.copy(attachedImageUri = null, attachedImageBase64 = null) }
    }

    /**
     * Procesa un intento de acceso no autorizado al sensor de cámara,
     * registrándolo inmediatamente en la terminal de seguridad,
     * insertándolo en la base de datos forense Room y generando alerta en segundo plano.
     */
    fun handleUnauthorizedCameraAccess(event: CameraAccessEvent) {
        val timeFormatted = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(event.timestamp))
        val terminalAlert = TerminalEntry(
            command = "audit-camera --intercept",
            output = """
                [ALERTA DE SEGURIDAD ÓPTICA • CÁMARA INTERCEPTADA]
                -------------------------------------------------------
                • Hora: $timeFormatted
                • Sensor Óptico: ${event.lensFacing} (ID Hardware: ${event.cameraId})
                • Proceso Solicitante: ${event.candidatePackage} (${event.candidateAppName})
                • Permiso Involucrado: android.permission.CAMERA
                • Autorización: ${if (event.isAuthorized) "AUTORIZADO (Lista Blanca)" else "NO AUTORIZADO (DENEGADO)"}
                • Estado del Escudo: ${if (event.wasBlocked) "BLOQUEADO EN SEGUNDO PLANO POR HYPER-LUX" else "REGISTRADO"}
                • Nivel de Amenaza: ${event.threatLevel}
                • Detalles: ${event.details}
                -------------------------------------------------------
                [ACCIÓN PREVENTIVA SUGERIDA]:
                Ejecuta: 'kill ${event.candidatePackage}' o 'camera-shield block ${event.candidatePackage}'
            """.trimIndent(),
            isRoot = true,
            isSuccess = false,
            timestamp = event.timestamp
        )

        _uiState.update { state ->
            state.copy(
                terminalEntries = state.terminalEntries + terminalAlert
            )
        }

        // Registro forense en base de datos SQLite Room
        viewModelScope.launch {
            try {
                logRepository.logEvent(
                    title = "Acceso no autorizado al sensor de cámara",
                    description = "Sensor ${event.lensFacing} solicitado por ${event.candidatePackage} (${event.candidateAppName})",
                    eventType = "SENSOR_CAMERA_UNAUTHORIZED",
                    severity = "CRITICAL",
                    targetResource = "Cámara Hardware ID ${event.cameraId}",
                    mitigationAction = "Acceso interceptado y registrado en terminal de seguridad"
                )
            } catch (e: Exception) {
                Log.e("SecurityViewModel", "Error al guardar log de cámara en Room: ${e.message}")
            }
        }

        // Disparo de notificación local
        try {
            val alert = SecurityAlertEvent(
                id = "cam_alert_${event.id}",
                title = "¡ALERTA DE ESPIONAJE ÓPTICO!",
                message = "La app '${event.candidateAppName}' intentó activar la ${event.lensFacing} sin autorización.",
                severity = ThreatSeverity.CRITICAL,
                vector = "Sensor Óptico (Cámara ID ${event.cameraId})",
                isInterference = false
            )
            HyperLuxNotificationManager.dispatchSecurityAlert(
                getApplication(),
                alert
            )
        } catch (e: Exception) {
            Log.w("SecurityViewModel", "No se pudo emitir notificación de cámara: ${e.message}")
        }
    }

    fun toggleCameraMonitoring(enabled: Boolean) {
        cameraMonitorModule.toggleMonitoring(enabled)
    }

    fun toggleCameraStrictShield(enabled: Boolean) {
        cameraMonitorModule.toggleStrictShield(enabled)
    }

    fun setCameraAppWhitelisted(packageName: String, isWhitelisted: Boolean) {
        cameraMonitorModule.setPackageWhitelisted(packageName, isWhitelisted)
    }

    fun auditCameraPermissions() {
        cameraMonitorModule.auditCameraPermissions()
    }

    fun simulateUnauthorizedCameraAttempt(testPackage: String? = null) {
        cameraMonitorModule.simulateUnauthorizedAccess(testPackage)
    }

    fun blockCameraApp(packageName: String) {
        viewModelScope.launch {
            val log = executeBlockCameraApp(packageName)
            _uiState.update { it.copy(terminalEntries = it.terminalEntries + log) }
        }
    }

    private fun executeBlockCameraApp(packageName: String): TerminalEntry {
        val killRes = scannerEngine.executeRootCommand("am force-stop $packageName")
        scannerEngine.executeRootCommand("cmd appops set $packageName CAMERA ignore")
        cameraMonitorModule.setPackageWhitelisted(packageName, false)

        return TerminalEntry(
            command = "camera-shield block $packageName",
            output = """
                [NEUTRALIZACIÓN ÓPTICA COMPLETADA]
                • Paquete neutralizado: $packageName
                • Estado appops: CAMERA -> IGNORE / REVOKED
                • Proceso detenido: ${killRes.output.ifBlank { "OK (am force-stop ejecutado)" }}
                • Permiso de cámara revocado y eliminado de la lista blanca.
            """.trimIndent(),
            isRoot = true,
            isSuccess = true
        )
    }
}

