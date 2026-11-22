package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CustomDefenseRule
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun SuiteEditorScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val settings = state.suiteSettings
    val updateInfo = state.appUpdateInfo

    var aiInstructionText by remember { mutableStateOf("") }
    var newPortText by remember { mutableStateOf("") }
    var newRuleName by remember { mutableStateOf("") }
    var newRuleVector by remember { mutableStateOf("") }
    var selectedAction by remember { mutableStateOf("Bloquear") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header with royal crest icon and theme switchers
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HyperLuxCrestBadge(
                    size = 42.dp,
                    borderWidth = 1.5.dp,
                    isGold = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Ajustes de la Aplicación",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Mejora por IA, Auto-Actualizaciones y Sistema",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            // Quick Theme Switcher Buttons (Modo Oscuro / Modo Claro)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { if (!state.isDarkMode) viewModel.toggleTheme() },
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isDarkMode) GoldMetallic else DarkTitaniumCard
                    ),
                    border = BorderStroke(1.dp, GoldMetallic)
                ) {
                    Text(
                        text = "OSCURO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) Color(0xFF1E1700) else GoldPure
                    )
                }

                Button(
                    onClick = { if (state.isDarkMode) viewModel.toggleTheme() },
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!state.isDarkMode) SilverMedium else DarkTitaniumCard
                    ),
                    border = BorderStroke(1.dp, SilverMedium)
                ) {
                    Text(
                        text = "CLARO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!state.isDarkMode) Color(0xFF1E1700) else SilverMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multiple Interfaces Selector Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Text(
                text = "Selector de Interfaces de la Suite",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
            Text(
                text = "Navega directamente a cualquiera de las interfaces disponibles:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            val interfacesList = listOf(
                Pair(0, "1. Escudo Centinela"),
                Pair(1, "2. Amenazas & Ciberdefensa"),
                Pair(2, "3. Control Permisos & Root"),
                Pair(3, "4. Redes, Telecom & Privacidad"),
                Pair(4, "5. Registro Forense Room DB"),
                Pair(5, "6. Rendimiento & Optimizador"),
                Pair(6, "7. Ajustes, IA & Actualizaciones")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                interfacesList.forEach { (index, title) ->
                    val isSelected = state.currentTab == index
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) GoldMetallic.copy(alpha = 0.25f) else TranslucentSilverVeryLight)
                            .border(1.dp, if (isSelected) GoldMetallic else SilverBorder, RoundedCornerShape(8.dp))
                            .clickable { viewModel.setTab(index) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) GoldGlow else (if (state.isDarkMode) PlatinumLight else Color.Black)
                            )
                            if (isSelected) {
                                MetallicBadge(text = "ACTIVA", isGold = true)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Module: Improve the App by Instructing the AI
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_ai_spark,
                    contentDescription = "IA",
                    modifier = Modifier.size(24.dp),
                    tint = GoldPure
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mejorar la Aplicación con IA",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPure
                )
            }

            Text(
                text = "Indícale a la IA cómo deseas mejorar Hyper-LuX. El motor procesará tu orden y adaptará las reglas, perfil de defensa, puertos o comportamiento de la suite en tiempo real:",
                fontSize = 11.sp,
                color = SilverDark,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Suggestion chips
            Text(
                text = "Sugerencias rápidas:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverMedium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Activa Ultra Blindado",
                    "Monitorea puerto 8080",
                    "Acelera RAM agresivo"
                ).forEach { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TranslucentGoldLight)
                            .border(1.dp, GoldMetallic, RoundedCornerShape(6.dp))
                            .clickable { aiInstructionText = suggestion }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = suggestion, fontSize = 10.sp, color = GoldLight)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = aiInstructionText,
                onValueChange = { aiInstructionText = it },
                placeholder = { Text("Ej. Aumenta la agresividad del bloqueador de spam y llamadas desconocidas...", fontSize = 11.sp, color = SilverDark) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = SilverBorder
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            MetallicButton(
                text = if (state.isAiImprovingApp) "PROCESANDO MEJORA CON IA..." else "APLICAR MEJORA A LA APLICACIÓN",
                onClick = {
                    if (aiInstructionText.isNotBlank()) {
                        viewModel.improveAppWithAi(aiInstructionText, context)
                        aiInstructionText = ""
                    }
                },
                enabled = !state.isAiImprovingApp && aiInstructionText.isNotBlank(),
                iconRes = R.drawable.ic_ai_spark,
                isGold = true,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )

            if (state.aiImprovementMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TranslucentGoldLight)
                        .border(1.dp, GoldMetallic, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = state.aiImprovementMessage ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoldGlow
                    )
                }
            }

            if (state.aiImprovementHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Historial de Mejoras Aplicadas:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SilverMedium
                )
                state.aiImprovementHistory.take(3).forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TranslucentSilverVeryLight)
                            .border(1.dp, SilverBorder, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(text = "Orden: \"${item.prompt}\"", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                        Text(text = item.responseAnalysis, fontSize = 10.sp, color = SilverDark)
                        item.changesApplied.forEach { ch ->
                            Text(text = "✓ $ch", fontSize = 10.sp, color = CyberGreen)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Module: App Locker & Vault Manager
        val lockState = state.appLockState
        var localPinText by remember { mutableStateOf(lockState.customPin) }

        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Bóveda",
                    tint = GoldPure,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bóveda Real & Bloqueo de Aplicaciones",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPure
                )
            }

            Text(
                text = "Blinda el acceso físico a esta aplicación y a otros componentes críticos del sistema usando la clave del dispositivo o una clave personalizada:",
                fontSize = 11.sp,
                color = SilverDark,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 1. Lock self app toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bloquear esta Aplicación (Bóveda)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PlatinumLight)
                    Text("Pide autenticación de seguridad en cada inicio de la suite", fontSize = 10.sp, color = SilverMedium)
                }
                Switch(
                    checked = lockState.lockSelfApp,
                    onCheckedChange = { viewModel.toggleLockSelfApp(it, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            HorizontalDivider(color = DarkTitaniumBorder, modifier = Modifier.padding(vertical = 8.dp))

            // 2. Lock other apps toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bloqueo de Aplicaciones de Terceros", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PlatinumLight)
                    Text("Servicio de centinela activo ante accesos no autorizados", fontSize = 10.sp, color = SilverMedium)
                }
                Switch(
                    checked = lockState.isAppLockEnabled,
                    onCheckedChange = { viewModel.toggleAppLock(it, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            HorizontalDivider(color = DarkTitaniumBorder, modifier = Modifier.padding(vertical = 8.dp))

            // 3. Lock Type Selector
            Text(
                text = "Método de Seguridad para Desbloquear:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SilverMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.setLockType("DEVICE", context) },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (lockState.selectedLockType == "DEVICE") GoldMetallic else DarkTitaniumCard
                    ),
                    border = BorderStroke(1.dp, if (lockState.selectedLockType == "DEVICE") GoldMetallic else SilverBorder)
                ) {
                    Text("CLAVE DISPOSITIVO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (lockState.selectedLockType == "DEVICE") Color(0xFF1E1700) else SilverMedium)
                }

                Button(
                    onClick = { viewModel.setLockType("PIN", context) },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (lockState.selectedLockType == "PIN") GoldMetallic else DarkTitaniumCard
                    ),
                    border = BorderStroke(1.dp, if (lockState.selectedLockType == "PIN") GoldMetallic else SilverBorder)
                ) {
                    Text("PIN PERSONALIZADO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (lockState.selectedLockType == "PIN") Color(0xFF1E1700) else SilverMedium)
                }
            }

            // 4. Custom PIN configuration input
            if (lockState.selectedLockType == "PIN") {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TranslucentGoldLight)
                        .border(1.dp, GoldMetallic, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = "Configura tu PIN de Seguridad (4 dígitos numéricos):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldGlow
                        )
                        Text(
                            text = "PIN maestro actual: ${lockState.customPin}",
                            fontSize = 10.sp,
                            color = GoldLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = localPinText,
                                onValueChange = {
                                    if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                        localPinText = it
                                    }
                                },
                                placeholder = { Text("PIN (Ej. 2580)", fontSize = 11.sp, color = SilverDark) },
                                modifier = Modifier.weight(1f).height(44.dp),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldMetallic,
                                    unfocusedBorderColor = SilverBorder
                                )
                            )

                            Button(
                                onClick = {
                                    if (localPinText.length == 4) {
                                        viewModel.setCustomPin(localPinText, context)
                                    } else {
                                        Toast.makeText(context, "El PIN debe tener exactamente 4 dígitos", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.height(44.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                            ) {
                                Text("Guardar", fontSize = 10.sp, color = Color(0xFF1E1700), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Popular Locked apps list
            if (lockState.isAppLockEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aplicaciones Protegidas en el Dispositivo:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SilverMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    lockState.lockedApps.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(TranslucentSilverVeryLight)
                                .border(1.dp, if (app.isLocked) GoldMetallic else DarkTitaniumBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(app.appName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PlatinumLight)
                                Text(app.packageName, fontSize = 8.5.sp, color = SilverMedium)
                            }
                            Switch(
                                checked = app.isLocked,
                                onCheckedChange = { viewModel.toggleLockForApp(app.packageName, app.appName, context) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF1E1700),
                                    checkedTrackColor = GoldMetallic
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Module: Auto-Update (OTA / APK) Manager
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_auto_update,
                        contentDescription = "Auto Actualización",
                        modifier = Modifier.size(24.dp),
                        tint = GoldPure
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Auto-Actualización (OTA / APK)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                }

                Switch(
                    checked = updateInfo.autoUpdateEnabled,
                    onCheckedChange = { viewModel.toggleAutoUpdate(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            Text(
                text = "Versión instalada: v${updateInfo.currentVersion} • Última versión disponible: v${updateInfo.latestVersion}",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = updateInfo.updateStatusMessage,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (updateInfo.isUpdateAvailable) GoldGlow else CyberGreen
            )

            if (updateInfo.isDownloading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { updateInfo.downloadProgressPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = GoldMetallic,
                    trackColor = DarkTitaniumBorder
                )
                Text(
                    text = "Descargando actualización: ${updateInfo.downloadProgressPercent}%",
                    fontSize = 10.sp,
                    color = GoldLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.checkForAppUpdate() },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SilverBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SilverMedium)
                ) {
                    Text("Buscar Ahora", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.downloadAndInstallUpdate(context) },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                    enabled = !updateInfo.isDownloading
                ) {
                    Text("Instalar Actualización", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Module: Modify System & Device Settings
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Text(
                text = "Modificar Sistema & Dispositivo",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
            Text(
                text = "Configura parámetros de rendimiento a nivel de sistema operativo:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Perfil de Rendimiento del Dispositivo:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SilverMedium)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Ultra Rendimiento", "Equilibrado", "Ahorro Máximo").forEach { profile ->
                    val isSelected = state.deviceModificationState.performanceProfile == profile
                    Button(
                        onClick = {
                            viewModel.applySystemModification(
                                profile = profile,
                                animationScale = if (profile == "Ultra Rendimiento") 0.5f else 1.0f,
                                timeoutSec = if (profile == "Ahorro Máximo") 30 else 120,
                                context = context
                            )
                        },
                        modifier = Modifier.weight(1f).height(36.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) GoldMetallic else DarkTitaniumCard
                        ),
                        border = BorderStroke(1.dp, if (isSelected) GoldMetallic else SilverBorder)
                    ) {
                        Text(
                            text = profile,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF1E1700) else SilverMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Permiso Modificar Ajustes:", fontSize = 11.sp, color = PlatinumLight)
                    Text(
                        text = if (state.canWriteSettings) "Otorgado (Modificación activa)" else "Pendiente de conceder",
                        fontSize = 10.sp,
                        color = if (state.canWriteSettings) CyberGreen else CyberWarning
                    )
                }

                if (!state.canWriteSettings) {
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                                    data = android.net.Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_SETTINGS))
                            }
                        },
                        modifier = Modifier.height(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, GoldMetallic)
                    ) {
                        Text("Autorizar", fontSize = 10.sp, color = GoldPure)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Background Image Overlay Intensity Slider
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HyperLuxCrestBadge(size = 28.dp, isGold = true)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Fondo de la Interfaz (Blasón Imperial)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPure
                )
            }
            Text(
                text = "Ajusta la visibilidad y presencia del escudo real en el fondo de la pantalla:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = settings.backgroundOpacity,
                onValueChange = { viewModel.updateBackgroundOpacity(it) },
                valueRange = 0.04f..0.40f,
                colors = SliderDefaults.colors(
                    thumbColor = GoldPure,
                    activeTrackColor = GoldMetallic,
                    inactiveTrackColor = DarkTitaniumBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sutil (4%)", fontSize = 10.sp, color = SilverDark)
                Text("${(settings.backgroundOpacity * 100).toInt()}% Opacidad", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldGlow)
                Text("Destacado (40%)", fontSize = 10.sp, color = SilverDark)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Custom Monitored Ports Editor
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Text(
                text = "Puertos de Red Vigilados (Localhost / MitM)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
            Text(
                text = "Agrega puertos TCP/UDP específicos a supervisar continuamente:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                settings.monitoredPorts.forEach { port ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TranslucentGoldLight)
                            .border(1.dp, GoldMetallic, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ":$port",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newPortText,
                    onValueChange = { newPortText = it.filter { ch -> ch.isDigit() } },
                    placeholder = { Text("Ej. 2222", fontSize = 11.sp, color = SilverDark) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldMetallic,
                        unfocusedBorderColor = SilverBorder
                    )
                )

                Button(
                    onClick = {
                        val portNum = newPortText.toIntOrNull()
                        if (portNum != null && portNum in 1..65535) {
                            viewModel.addMonitoredPort(portNum, context)
                            newPortText = ""
                        }
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text("+ Agregar", fontSize = 11.sp, color = Color(0xFF1E1700), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Custom Defense Rules
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Text(
                text = "Reglas de Ciberdefensa Personalizadas (${settings.customRules.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            settings.customRules.forEach { rule ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TranslucentSilverVeryLight)
                        .border(1.dp, if (rule.isEnabled) GoldMetallic else DarkTitaniumBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isDarkMode) PlatinumLight else Color.Black
                            )
                            Text(
                                text = "Vector: ${rule.targetVector} • Acción: ${rule.action}",
                                fontSize = 10.sp,
                                color = SilverMedium
                            )
                        }
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { viewModel.toggleCustomRule(rule.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF1E1700),
                                checkedTrackColor = GoldMetallic
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = newRuleName,
                onValueChange = { newRuleName = it },
                placeholder = { Text("Nombre de regla (ej. Bloquear Spoofing GPS)", fontSize = 11.sp, color = SilverDark) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = SilverBorder
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newRuleVector,
                    onValueChange = { newRuleVector = it },
                    placeholder = { Text("Vector (ej. Phishing, SS7)", fontSize = 11.sp, color = SilverDark) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldMetallic,
                        unfocusedBorderColor = SilverBorder
                    )
                )

                Button(
                    onClick = {
                        if (newRuleName.isNotBlank()) {
                            viewModel.addCustomDefenseRule(newRuleName, newRuleVector, selectedAction, context)
                            newRuleName = ""
                            newRuleVector = ""
                        }
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldDeep)
                ) {
                    Text("+ Crear Regla", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
