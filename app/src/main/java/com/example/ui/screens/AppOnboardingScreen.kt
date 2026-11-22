package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun AppOnboardingScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Periodically update permission states
    LaunchedEffect(Unit) {
        viewModel.checkSystemPermissions(context)
    }

    // Permission Launchers
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus("NOTIFICATIONS", isGranted)
    }

    val phoneStateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus("PHONE_STATE", isGranted)
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus("LOCATION", isGranted)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Shield Crest Emblema (The exact royal crest used as background, launcher and UI icon)
        HyperLuxCrestBadge(
            size = 96.dp,
            borderWidth = 2.dp,
            isGold = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "HYPER-LUX A & Ω",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
            color = GoldPure,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Inicio de Aplicación & Asistente de Permisos",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Para activar la ciberdefensa de grado militar, modificar el dispositivo, acelerar aplicaciones y asegurar el servicio continuo en segundo plano, configura los permisos según las instrucciones:",
            fontSize = 11.sp,
            color = SilverMedium,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Step 1: Notifications & Real-Time Alerts
        PermissionSetupCard(
            stepNumber = "1",
            title = "Notificaciones & Alertas del Centinela",
            instruction = "Instrucción: Obligatorio en Android 13+ para mantener el servicio activo en segundo plano 24/7 y despachar alertas inmediatas ante intrusiones, sondeos y ataques en tiempo real.",
            isGranted = state.hasNotificationPermission,
            iconRes = R.drawable.ic_shield_check,
            isDark = state.isDarkMode,
            onRequest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.updatePermissionStatus("NOTIFICATIONS", true)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 2: Telephony & SIM Shield
        PermissionSetupCard(
            stepNumber = "2",
            title = "Red Celular & Estado Telefónico (SIM)",
            instruction = "Instrucción: Requerido para auditar bandas de telecomunicaciones, detectar degradación forzada a 2G GSM, ataques SS7, antenas falsas Stingray y SIM Swapping.",
            isGranted = state.hasPhoneStatePermission,
            iconRes = R.drawable.ic_network_cell,
            isDark = state.isDarkMode,
            onRequest = {
                phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 3: Location for Cell Tower & GPS Spoofing
        PermissionSetupCard(
            stepNumber = "3",
            title = "Ubicación Precisa (Antenas & Anti-Spoofing)",
            instruction = "Instrucción: Permite a Hyper-LuX inspeccionar identificadores de estación base (Cell ID) y detectar ubicaciones simuladas fraudulentas (Mock GPS Spoofing).",
            isGranted = state.hasLocationPermission,
            iconRes = R.drawable.ic_location_shield,
            isDark = state.isDarkMode,
            onRequest = {
                locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 4: Battery Optimization Exemption for 24/7 Shield
        PermissionSetupCard(
            stepNumber = "4",
            title = "Protección Continua en Segundo Plano",
            instruction = "Instrucción: Excluye a la aplicación del ahorro de batería agresivo del sistema para garantizar que la vigilancia, la autocorrección y el registro Room nunca se detengan.",
            isGranted = state.isBatteryOptimizationIgnored,
            iconRes = R.drawable.ic_cpu_chip,
            isDark = state.isDarkMode,
            onRequest = {
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    context.startActivity(intent)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 5: Modify System Settings (WRITE_SETTINGS)
        PermissionSetupCard(
            stepNumber = "5",
            title = "Modificar Ajustes del Dispositivo y Sistema",
            instruction = "Instrucción: Autoriza a Hyper-LuX para modificar ajustes del sistema, acelerar el rendimiento, calibrar el perfil de energía y aplicar optimizaciones de pantalla.",
            isGranted = state.canWriteSettings,
            iconRes = R.drawable.ic_permission_gear,
            isDark = state.isDarkMode,
            onRequest = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                } catch (e: Exception) {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 6: Overlay Over All Applications (SYSTEM_ALERT_WINDOW)
        PermissionSetupCard(
            stepNumber = "6",
            title = "Mostrar Sobre Todas las Aplicaciones (Superposición)",
            instruction = "Instrucción: Permite a Hyper-LuX desplegar alertas críticas y escudos instantáneos por encima de cualquier app maliciosa para bloquear accesos no autorizados.",
            isGranted = state.canDrawOverlays,
            iconRes = R.drawable.ic_eye_privacy,
            isDark = state.isDarkMode,
            onRequest = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                } catch (e: Exception) {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Step 7: Auto-Update & Install Packages (REQUEST_INSTALL_PACKAGES)
        PermissionSetupCard(
            stepNumber = "7",
            title = "Auto-Actualización & Gestión de Paquetes APK",
            instruction = "Instrucción: Permite a Hyper-LuX auto-actualizarse de forma continua descargando e instalando paquetes de parches de ciberseguridad OTA sin depender de tiendas.",
            isGranted = state.canInstallUnknownPackages,
            iconRes = R.drawable.ic_auto_update,
            isDark = state.isDarkMode,
            onRequest = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                } catch (e: Exception) {
                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Start / Finish Onboarding Action Button
        MetallicButton(
            text = "ACTIVAR ESCUDO Y ENTRAR A LA SUITE",
            onClick = {
                if (!state.isSentinelActive) {
                    viewModel.toggleSentinelService(context)
                }
                viewModel.startDeepScan()
                viewModel.runManualRoomAudit(context)
                viewModel.completeOnboarding()
            },
            iconRes = R.drawable.ic_shield_scan,
            isGold = true,
            modifier = Modifier.fillMaxWidth().height(54.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = {
                viewModel.completeOnboarding()
            }
        ) {
            Text(
                text = "Saltar configuración por ahora y acceder directamente",
                fontSize = 11.sp,
                color = SilverDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PermissionSetupCard(
    stepNumber: String,
    title: String,
    instruction: String,
    isGranted: Boolean,
    iconRes: Int,
    isDark: Boolean,
    onRequest: () -> Unit
) {
    MetallicCard(
        isDark = isDark,
        isGoldTint = !isGranted,
        translucent = true,
        borderColor = if (isGranted) CyberGreen.copy(alpha = 0.7f) else GoldMetallic.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isGranted) CyberGreen.copy(alpha = 0.2f) else TranslucentGoldLight)
                        .border(1.dp, if (isGranted) CyberGreen else GoldMetallic, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber,
                        color = if (isGranted) CyberGreen else GoldPure,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                SvgIcon(
                    resourceId = iconRes,
                    contentDescription = title,
                    modifier = Modifier.size(22.dp),
                    tint = if (isGranted) CyberGreen else GoldPure
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) PlatinumLight else Color.Black
                    )
                    Text(
                        text = if (isGranted) "ESTADO: OTORGADO Y ACTIVO" else "PENDIENTE DE CONFIGURACIÓN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGranted) CyberGreen else CyberWarning
                    )
                }
            }

            Button(
                onClick = onRequest,
                modifier = Modifier
                    .height(34.dp)
                    .padding(start = 8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGranted) DarkTitaniumSurface else GoldMetallic
                ),
                border = if (isGranted) BorderStroke(1.dp, CyberGreen) else null
            ) {
                Text(
                    text = if (isGranted) "Configurado" else "Configurar",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isGranted) CyberGreen else Color(0xFF1E1700)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = instruction,
            fontSize = 11.sp,
            color = if (isDark) SilverMedium else Color(0xFF475569),
            lineHeight = 15.sp
        )
    }
}
