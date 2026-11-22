package com.example.security

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.model.CameraAccessEvent
import com.example.model.CameraAppPermissionInfo
import com.example.model.CameraMonitorState
import com.example.model.ThreatSeverity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Módulo de Monitoreo y Centinela Óptico basado en Permisos.
 * Vigila en tiempo real el hardware de cámara mediante CameraManager.AvailabilityCallback,
 * detecta aperturas y accesos no autorizados al sensor óptico (Lente frontal/trasera),
 * y los registra de manera inmediata en la terminal de seguridad y el registro forense.
 */
class CameraMonitorModule(
    private val context: Context,
    var onUnauthorizedAccessDetected: ((CameraAccessEvent) -> Unit)? = null
) {
    companion object {
        private const val TAG = "CameraMonitorModule"
        val DEFAULT_WHITELIST = setOf(
            "com.example",
            "com.android.camera",
            "com.android.camera2",
            "com.google.android.GoogleCamera",
            "com.sec.android.app.camera"
        )
    }

    private val cameraManager: CameraManager? =
        try {
            context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo obtener CameraManager: ${e.message}")
            null
        }

    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(
        CameraMonitorState(
            whitelistedPackages = DEFAULT_WHITELIST
        )
    )
    val state: StateFlow<CameraMonitorState> = _state.asStateFlow()

    private var isCallbackRegistered = false

    private val availabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
            super.onCameraAvailable(cameraId)
            mainHandler.post {
                handleCameraAvailable(cameraId)
            }
        }

        override fun onCameraUnavailable(cameraId: String) {
            super.onCameraUnavailable(cameraId)
            mainHandler.post {
                handleCameraUnavailable(cameraId)
            }
        }
    }

    init {
        updateAvailableCameraCount()
        auditCameraPermissions()
        startMonitoring()
    }

    fun startMonitoring() {
        if (isCallbackRegistered || cameraManager == null) return
        try {
            cameraManager.registerAvailabilityCallback(availabilityCallback, mainHandler)
            isCallbackRegistered = true
            _state.update { it.copy(isMonitoringActive = true) }
            Log.i(TAG, "Centinela óptico de cámara iniciado exitosamente.")
        } catch (e: Exception) {
            Log.e(TAG, "Error al registrar AvailabilityCallback en CameraManager: ${e.message}")
        }
    }

    fun stopMonitoring() {
        if (!isCallbackRegistered || cameraManager == null) return
        try {
            cameraManager.unregisterAvailabilityCallback(availabilityCallback)
            isCallbackRegistered = false
            _state.update { it.copy(isMonitoringActive = false, isHardwareInUse = false) }
            Log.i(TAG, "Centinela óptico de cámara detenido.")
        } catch (e: Exception) {
            Log.e(TAG, "Error al desregistrar AvailabilityCallback: ${e.message}")
        }
    }

    fun toggleMonitoring(enabled: Boolean) {
        if (enabled) startMonitoring() else stopMonitoring()
    }

    fun toggleStrictShield(enabled: Boolean) {
        _state.update { it.copy(isStrictShieldEnabled = enabled) }
    }

    fun setPackageWhitelisted(packageName: String, isWhitelisted: Boolean) {
        _state.update { current ->
            val updated = if (isWhitelisted) {
                current.whitelistedPackages + packageName
            } else {
                current.whitelistedPackages - packageName
            }
            current.copy(whitelistedPackages = updated)
        }
        auditCameraPermissions()
    }

    private fun updateAvailableCameraCount() {
        if (cameraManager == null) return
        try {
            val cameraIds = cameraManager.cameraIdList
            _state.update { it.copy(availableCameraCount = cameraIds.size) }
        } catch (e: Exception) {
            Log.w(TAG, "Error al listar cámaras disponibles: ${e.message}")
        }
    }

    private fun handleCameraAvailable(cameraId: String) {
        _state.update { current ->
            if (current.activeCameraId == cameraId) {
                current.copy(
                    isHardwareInUse = false,
                    activeCameraId = null,
                    activeLensFacing = null
                )
            } else {
                current
            }
        }
    }

    private fun handleCameraUnavailable(cameraId: String) {
        val lensName = getLensFacingName(cameraId)
        val candidate = identifyLikelyCameraUser()
        val isWhitelisted = _state.value.whitelistedPackages.contains(candidate.packageName) ||
                candidate.packageName == context.packageName

        val isAuthorized = isWhitelisted && !_state.value.isStrictShieldEnabled.not()

        val event = CameraAccessEvent(
            cameraId = cameraId,
            lensFacing = lensName,
            candidatePackage = candidate.packageName,
            candidateAppName = candidate.appName,
            isAuthorized = isWhitelisted,
            wasBlocked = !isWhitelisted && _state.value.isStrictShieldEnabled,
            threatLevel = if (isWhitelisted) ThreatSeverity.SAFE else ThreatSeverity.CRITICAL,
            details = if (isWhitelisted) {
                "Acceso autorizado al lente $lensName (ID: $cameraId) por la app '${candidate.appName}'."
            } else {
                "¡ALERTA DE ESPIONAJE ÓPTICO! Proceso '${candidate.packageName}' intentó activar el sensor de cámara ($lensName) sin autorización previa."
            }
        )

        _state.update { current ->
            val newAttempts = if (!isWhitelisted) {
                (listOf(event) + current.unauthorizedAttempts).take(50)
            } else {
                current.unauthorizedAttempts
            }

            current.copy(
                isHardwareInUse = true,
                activeCameraId = cameraId,
                activeLensFacing = lensName,
                unauthorizedAttempts = newAttempts,
                totalBlockedAttempts = if (!isWhitelisted) current.totalBlockedAttempts + 1 else current.totalBlockedAttempts
            )
        }

        if (!isWhitelisted) {
            onUnauthorizedAccessDetected?.invoke(event)
        }
    }

    private fun getLensFacingName(cameraId: String): String {
        if (cameraManager == null) return "Lente Desconocido [$cameraId]"
        return try {
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            when (characteristics.get(CameraCharacteristics.LENS_FACING)) {
                CameraCharacteristics.LENS_FACING_FRONT -> "Lente Frontal (Selfie)"
                CameraCharacteristics.LENS_FACING_BACK -> "Lente Trasero Principal"
                CameraCharacteristics.LENS_FACING_EXTERNAL -> "Lente Externo / USB"
                else -> "Sensor de Cámara [$cameraId]"
            }
        } catch (e: Exception) {
            "Lente [$cameraId]"
        }
    }

    /**
     * Identifica la aplicación más probable que está intentando acceder a la cámara
     * entre las aplicaciones en ejecución que cuentan con el permiso android.permission.CAMERA.
     */
    fun identifyLikelyCameraUser(): CameraAppPermissionInfo {
        val pm = context.packageManager
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

        // 1. Revisar procesos en primer plano
        try {
            val runningProcesses = am?.runningAppProcesses
            if (runningProcesses != null) {
                for (proc in runningProcesses) {
                    if (proc.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                        proc.pkgList != null
                    ) {
                        for (pkg in proc.pkgList) {
                            if (pkg != context.packageName && hasCameraPermission(pkg)) {
                                val appName = getAppLabel(pkg)
                                val isSystem = isSystemApp(pkg)
                                val isWhitelisted = _state.value.whitelistedPackages.contains(pkg)
                                return CameraAppPermissionInfo(
                                    packageName = pkg,
                                    appName = appName,
                                    isSystemApp = isSystem,
                                    isAuthorized = isWhitelisted,
                                    hasCameraPermission = true,
                                    riskScore = if (isWhitelisted) 10 else 85
                                )
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error al auditar procesos en ejecución: ${e.message}")
        }

        // 2. Si no hay proceso en primer plano evidente, seleccionar la app sospechosa con permiso de cámara no listada
        val appsWithPerm = _state.value.appsWithCameraPermission
        val nonWhitelisted = appsWithPerm.filter { !it.isAuthorized && it.packageName != context.packageName }
        if (nonWhitelisted.isNotEmpty()) {
            return nonWhitelisted.maxByOrNull { it.riskScore } ?: nonWhitelisted.first()
        }

        // Fallback genérico para auditoría
        return CameraAppPermissionInfo(
            packageName = "android.hardware.camera.provider",
            appName = "Servicio de Cámara del Subsistema",
            isSystemApp = true,
            isAuthorized = true,
            hasCameraPermission = true,
            riskScore = 20
        )
    }

    /**
     * Audita todas las aplicaciones instaladas que solicitan o poseen el permiso CAMERA.
     */
    fun auditCameraPermissions(): List<CameraAppPermissionInfo> {
        val pm = context.packageManager
        val result = mutableListOf<CameraAppPermissionInfo>()

        try {
            val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }

            for (pkgInfo in packages) {
                val perms = pkgInfo.requestedPermissions ?: continue
                if (perms.contains(Manifest.permission.CAMERA)) {
                    val isGranted = pm.checkPermission(Manifest.permission.CAMERA, pkgInfo.packageName) == PackageManager.PERMISSION_GRANTED
                    val isSystem = (pkgInfo.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0
                    val isWhitelisted = _state.value.whitelistedPackages.contains(pkgInfo.packageName) ||
                            pkgInfo.packageName == context.packageName
                    val appLabel = try {
                        pkgInfo.applicationInfo?.loadLabel(pm)?.toString() ?: pkgInfo.packageName
                    } catch (e: Exception) {
                        pkgInfo.packageName
                    }

                    var risk = 25
                    if (!isSystem) risk += 35
                    if (!isWhitelisted) risk += 25
                    if (isGranted) risk += 10

                    result.add(
                        CameraAppPermissionInfo(
                            packageName = pkgInfo.packageName,
                            appName = appLabel,
                            isSystemApp = isSystem,
                            isAuthorized = isWhitelisted,
                            hasCameraPermission = isGranted,
                            riskScore = risk.coerceIn(0, 100)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al auditar permisos de cámara: ${e.message}")
        }

        val sorted = result.sortedWith(
            compareByDescending<CameraAppPermissionInfo> { !it.isAuthorized }
                .thenByDescending { it.riskScore }
        )

        _state.update { it.copy(appsWithCameraPermission = sorted) }
        return sorted
    }

    /**
     * Simula un intento de acceso no autorizado al sensor de cámara
     * para verificar en tiempo real el registro en la terminal de seguridad.
     */
    fun simulateUnauthorizedAccess(targetPackage: String? = null): CameraAccessEvent {
        val pkg = targetPackage ?: run {
            val nonWhite = _state.value.appsWithCameraPermission.firstOrNull { !it.isAuthorized }
            nonWhite?.packageName ?: "com.spyware.stealthcamera"
        }
        val appName = getAppLabel(pkg).ifBlank { "Proceso Sospechoso Espía" }
        val lens = if (_state.value.unauthorizedAttempts.size % 2 == 0) "Lente Frontal (Selfie)" else "Lente Trasero Principal"
        val cameraId = if (lens.contains("Frontal")) "1" else "0"

        val event = CameraAccessEvent(
            cameraId = cameraId,
            lensFacing = lens,
            candidatePackage = pkg,
            candidateAppName = appName,
            isAuthorized = false,
            wasBlocked = _state.value.isStrictShieldEnabled,
            threatLevel = ThreatSeverity.CRITICAL,
            details = "¡INTRUSIÓN ÓPTICA INTERCEPTADA! Intento no autorizado de activación del sensor de cámara ($lens, ID: $cameraId) por parte de '$pkg' ($appName). Bloqueado por Hyper-LuX."
        )

        _state.update { current ->
            current.copy(
                isHardwareInUse = true,
                activeCameraId = cameraId,
                activeLensFacing = lens,
                unauthorizedAttempts = (listOf(event) + current.unauthorizedAttempts).take(50),
                totalBlockedAttempts = current.totalBlockedAttempts + 1
            )
        }

        onUnauthorizedAccessDetected?.invoke(event)
        return event
    }

    private fun hasCameraPermission(packageName: String): Boolean {
        return context.packageManager.checkPermission(
            Manifest.permission.CAMERA,
            packageName
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun isSystemApp(packageName: String): Boolean {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            false
        }
    }

    private fun getAppLabel(packageName: String): String {
        return try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
    }
}
