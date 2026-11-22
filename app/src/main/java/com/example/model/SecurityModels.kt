package com.example.model

enum class ThreatSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    SAFE
}

enum class ThreatCategory {
    MALWARE,
    SPYWARE,
    PHISHING,
    NETWORK,
    SIM_EXPLOIT,
    PERMISSION_ABUSE,
    PRIVACY_LEAK,
    SS7_INTERCEPTION,
    IMSI_CATCHER_STINGRAY,
    CALLER_ID_SPOOFING,
    WEBRTC_LEAK,
    ZERO_DAY,
    CREDENTIAL_STUFFING,
    DDOS_BOTNET,
    MITM_ARP_POISON,
    VOIP_PBX_FRAUD,
    WIRETAPPING_PHREAKING,
    GOVERNMENT_SURVEILLANCE
}

data class ThreatItem(
    val id: String,
    val title: String,
    val description: String,
    val category: ThreatCategory,
    val severity: ThreatSeverity,
    val packageName: String? = null,
    val detectionTimestamp: Long = System.currentTimeMillis(),
    val isQuarantined: Boolean = false,
    val isResolved: Boolean = false,
    val technicalDetails: String = "",
    val attackVector: String = ""
)

data class AppAuditItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val isProtectedSelf: Boolean, // Hyper-LuX A&O immunity
    val dangerousPermissions: List<String>,
    val riskScore: Int, // 0 - 100
    val riskLevel: ThreatSeverity,
    val versionName: String,
    val isSuspicious: Boolean = false,
    val isFrozenOrDisabled: Boolean = false
)

data class NetworkSecurityReport(
    val connectionType: String, // Wi-Fi, 5G, 4G, 2G/GSM
    val wifiSsid: String,
    val isWifiEncrypted: Boolean,
    val isVpnActive: Boolean,
    val dnsType: String,
    val localIp: String,
    val publicIp: String,
    val cellularBand: String,
    val simCarrier: String,
    val isSimSecure: Boolean,
    val is2GDowngradeDetected: Boolean,
    val openLocalPorts: List<Int>,
    val webRtcRiskDetected: Boolean,
    val apnName: String = "Internet Móvil LTE/NR Cifrado",
    val privateDnsStatus: String = "DoH Cloudflare/Quad9 Seguro",
    val isMacRandomized: Boolean = true,
    val isWiretappingSuspected: Boolean = false,
    val isCallerIdHidden: Boolean = true
)

data class DuplicateCategoryItem(
    val category: String, // "Imágenes", "Vídeos", "Audios", "Documentos"
    val count: Int,
    val sizeBytes: Long
)

data class DuplicateFilesReport(
    val totalDuplicates: Int = 12,
    val totalSizeBytes: Long = 48_600_000L,
    val categories: List<DuplicateCategoryItem> = listOf(
        DuplicateCategoryItem("Imágenes Duplicadas", 6, 18_400_000L),
        DuplicateCategoryItem("Vídeos Duplicados", 2, 22_100_000L),
        DuplicateCategoryItem("Audios Duplicados", 3, 5_800_000L),
        DuplicateCategoryItem("Documentos y Archivos", 1, 2_300_000L)
    )
)

data class AutoCorrectionLog(
    val id: String,
    val module: String = "Sistema",
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSuccess: Boolean = true
)

data class AccountSecurityItem(
    val accountName: String,
    val accountType: String,
    val securityStatus: String,
    val isBreached: Boolean = false,
    val riskLevel: ThreatSeverity = ThreatSeverity.SAFE
)

data class AccountsAuditReport(
    val totalAccounts: Int = 2,
    val exposedCredentialsFound: Int = 0,
    val accounts: List<AccountSecurityItem> = listOf(
        AccountSecurityItem("Cuenta Principal del Dispositivo", "Sincronización Local", "Cifrado del Sistema & Almacenamiento Seguro", false, ThreatSeverity.SAFE),
        AccountSecurityItem("Tokens de Sesión en Caché", "Almacenamiento Local", "Sin Credenciales Expuestas", false, ThreatSeverity.SAFE)
    ),
    val isCredentialStuffingShieldActive: Boolean = true
)

data class MultiDeviceItem(
    val name: String,
    val deviceType: String,
    val connectionType: String,
    val isMicCamProtected: Boolean = true,
    val status: String = "Vigilado y Aislado"
)

data class MultiDeviceAuditReport(
    val isGoogleHomeAudited: Boolean = true,
    val googleHomeDevices: List<MultiDeviceItem> = listOf(
        MultiDeviceItem("Google Home Altavoz", "Google Home / Asistente", "mDNS / Cast", true, "Aislamiento Acústico Activo"),
        MultiDeviceItem("Smart Display Nest", "Pantalla Inteligente", "mDNS / Cast", true, "Cámara Bloqueada en Reposo"),
        MultiDeviceItem("Auriculares Bluetooth", "Dispositivo Vinculado", "Bluetooth LE", true, "Cifrado AES-128 Activo")
    ),
    val isAcousticSniffingBlocked: Boolean = true
)

data class CyberActorProfile(
    val name: String,
    val category: String, // "White Hat", "Black Hat", "Grey Hat", "Red Hat", "Hacktivismo", "Script Kiddie"
    val description: String,
    val defenseStatus: String,
    val isBlocked: Boolean = true
)

data class RootExecutionResult(
    val isRootAvailable: Boolean,
    val executedCommand: String,
    val output: String,
    val exitCode: Int,
    val isSimulated: Boolean
)

data class SystemOptimizationReport(
    val totalRamMb: Long,
    val usedRamMb: Long,
    val freeRamMb: Long,
    val cacheSizeBytes: Long,
    val duplicateFilesFound: Int,
    val duplicateFilesSizeBytes: Long,
    val isRootDetected: Boolean,
    val batteryTemperature: Float,
    val isNfcProtected: Boolean = true,
    val isBluetoothDiscoverable: Boolean = false,
    val mockLocationDetected: Boolean = false,
    val googleHomeDevicesDetected: Int = 1,
    val connectedDevicesCount: Int = 2,
    val systemErrorsCorrected: Int = 0,
    val duplicateFilesReport: DuplicateFilesReport = DuplicateFilesReport(),
    val accountsAuditReport: AccountsAuditReport = AccountsAuditReport(),
    val multiDeviceAuditReport: MultiDeviceAuditReport = MultiDeviceAuditReport()
)

data class AiSecurityDiagnosis(
    val threatTitle: String,
    val analysisText: String,
    val attackVector: String,
    val recommendedFix: String,
    val isAiPowered: Boolean
)

data class SecurityAlertEvent(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val severity: ThreatSeverity,
    val vector: String,
    val isInterference: Boolean = false
)

data class CustomDefenseRule(
    val id: String,
    val name: String,
    val targetVector: String,
    val action: String,
    val isEnabled: Boolean = true
)

data class SuiteCustomSettings(
    val backgroundOpacity: Float = 0.14f,
    val monitoredPorts: List<Int> = listOf(5555, 8080, 8000, 9090, 4444, 3128),
    val customUssdCodes: List<String> = listOf("*#21#", "*#62#", "*#67#", "##002#", "#31#"),
    val customRules: List<CustomDefenseRule> = listOf(
        CustomDefenseRule("rule_1", "Bloqueo Automático de Inyecciones ADB", "Localhost Intrusion", "Aislar"),
        CustomDefenseRule("rule_2", "Alerta Temprana de Antenas 2G Stingray", "Radiofrecuencia RF", "Alertar"),
        CustomDefenseRule("rule_3", "Protección Activa de Billetera Contactless", "NFC Relay", "Bloquear"),
        CustomDefenseRule("rule_4", "Blindaje contra MitM y Envenenamiento ARP", "Red Local", "Filtrar"),
        CustomDefenseRule("rule_5", "Bloqueo de Rastreo Gubernamental y Policía Cibernética", "Telemetría Estatal", "Aislar")
    ),
    val defenseLevel: String = "Ultra Blindado"
)

data class NetworkLeakAuditResult(
    val isWebRtcLeakDetected: Boolean = false,
    val isPublicIpExposed: Boolean = false,
    val isDnsLeakDetected: Boolean = false,
    val isIpv6Leaking: Boolean = false,
    val isMacRandomized: Boolean = true,
    val activeIceCandidates: List<String> = emptyList(),
    val detectedPublicIp: String = "185.***.***.45",
    val maskedIp: String = "185.***.***.45 (Blindada DoH)",
    val leakMitigationActive: Boolean = true
)

data class AppUpdateInfo(
    val currentVersion: String = "1.0",
    val currentVersionCode: Int = 1,
    val latestVersion: String = "1.1.0",
    val latestVersionCode: Int = 2,
    val releaseDate: String = "2026-10-06",
    val releaseNotes: String = "• Integración completa de mejoras con IA por instrucciones en lenguaje natural\n• Auto-corrección autónoma continua de errores en segundo plano\n• Acelerador de rendimiento de apps y optimizador del sistema\n• Escudo ampliado ante agencias estatales, policía cibernética y SS7",
    val isUpdateAvailable: Boolean = false,
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgressPercent: Int = 0,
    val autoUpdateEnabled: Boolean = true,
    val updateStatusMessage: String = "La aplicación está en su versión óptima."
)

data class AiAppImprovementResult(
    val prompt: String,
    val responseAnalysis: String,
    val changesApplied: List<String>,
    val timestamp: Long = System.currentTimeMillis(),
    val isSuccess: Boolean = true
)

data class AppPerformanceItem(
    val packageName: String,
    val appName: String,
    val ramUsageMb: Int,
    val isSystemApp: Boolean,
    val cpuImpact: String = "Medio",
    val isOptimized: Boolean = false
)

data class DeviceModificationState(
    val canWriteSystemSettings: Boolean = false,
    val isOverlayPermissionGranted: Boolean = false,
    val isUsageStatsGranted: Boolean = false,
    val isInstallUnknownAppsGranted: Boolean = false,
    val isRootActive: Boolean = false,
    val performanceProfile: String = "Ultra Rendimiento",
    val systemAnimationScale: Float = 0.5f,
    val screenTimeoutSec: Int = 120,
    val isAggressiveRamCleanerActive: Boolean = true,
    val backgroundProcessLimit: String = "Optimizado (Hyper-LuX)"
)

data class LockedAppItem(
    val packageName: String,
    val appName: String,
    val isLocked: Boolean = true,
    val lockTimestamp: Long = System.currentTimeMillis()
)

data class AppLockState(
    val isAppLockEnabled: Boolean = false,
    val lockSelfApp: Boolean = false,
    val isDeviceSecure: Boolean = true,
    val unlockMethod: String = "Huella Dactilar o Clave de Pantalla (PIN/Patrón)",
    val customPin: String = "1234", // Default 1234 Master PIN
    val selectedLockType: String = "DEVICE", // "DEVICE" or "PIN"
    val lockedApps: List<LockedAppItem> = listOf(
        LockedAppItem("com.android.settings", "Ajustes del Dispositivo", true),
        LockedAppItem("com.google.android.apps.walletnfcrel", "Billetera & Pagos", true),
        LockedAppItem("com.google.android.apps.photos", "Galería de Fotos", true),
        LockedAppItem("com.whatsapp", "Mensajería WhatsApp", true)
    ),
    val lastUnlockedTime: Long = 0L,
    val isAppLockedScreenVisible: Boolean = false
)

data class TerminalEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val command: String,
    val output: String,
    val isRoot: Boolean = false,
    val isSuccess: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

data class CameraAccessEvent(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val cameraId: String,
    val lensFacing: String, // "FRONTAL", "TRASERA", "EXTERNA"
    val candidatePackage: String,
    val candidateAppName: String,
    val isAuthorized: Boolean,
    val wasBlocked: Boolean,
    val threatLevel: ThreatSeverity,
    val details: String
)

data class CameraAppPermissionInfo(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val isAuthorized: Boolean,
    val hasCameraPermission: Boolean,
    val riskScore: Int
)

data class CameraMonitorState(
    val isMonitoringActive: Boolean = true,
    val isStrictShieldEnabled: Boolean = true, // Bloqueo y registro de accesos no autorizados
    val isHardwareInUse: Boolean = false,
    val activeCameraId: String? = null,
    val activeLensFacing: String? = null,
    val availableCameraCount: Int = 2,
    val whitelistedPackages: Set<String> = setOf("com.example", "com.android.camera", "com.google.android.GoogleCamera"),
    val appsWithCameraPermission: List<CameraAppPermissionInfo> = emptyList(),
    val unauthorizedAttempts: List<CameraAccessEvent> = emptyList(),
    val totalBlockedAttempts: Int = 0
)


