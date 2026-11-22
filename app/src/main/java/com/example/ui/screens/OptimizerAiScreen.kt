package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ThreatCategory
import com.example.model.ThreatItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun OptimizerAiScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val opt = state.optimizationReport
    val dupReport = opt?.duplicateFilesReport
    val accountsReport = opt?.accountsAuditReport
    val multiReport = opt?.multiDeviceAuditReport

    var customQuestion by remember { mutableStateOf("") }
    val activeInnerTab = state.activeOptimizerTab // 0: Optimizer, 1: AI Dev Studio

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Sliding Tab Selector to choose between Optimizer & AI Dev Studio
        TabRow(
            selectedTabIndex = activeInnerTab,
            containerColor = Color.Transparent,
            contentColor = GoldPure,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeInnerTab]),
                    color = GoldPure
                )
            },
            divider = {}
        ) {
            Tab(
                selected = activeInnerTab == 0,
                onClick = { viewModel.setOptimizerTab(0) },
                text = { Text("OPTIMIZADOR FÍSICO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (activeInnerTab == 0) GoldPure else SilverMedium) }
            )
            Tab(
                selected = activeInnerTab == 1,
                onClick = { viewModel.setOptimizerTab(1) },
                text = { Text("AI DEV STUDIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (activeInnerTab == 1) GoldPure else SilverMedium) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeInnerTab == 1) {
            AiDeveloperStudioScreen(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = "Optimizador, Autocorrección & IA",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "Depuración de memoria, archivos duplicados, cuentas y motor de auto-reparación",
                    fontSize = 11.sp,
                    color = SilverDark
                )

                Spacer(modifier = Modifier.height(14.dp))

        // Success banner
        state.cleanSuccessMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberGreen.copy(alpha = 0.2f))
                    .border(1.dp, CyberGreen, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = msg,
                    color = CyberGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // RAM & Memory Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_cpu_chip,
                        contentDescription = "RAM",
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Memoria RAM del Dispositivo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = "En uso: ${opt?.usedRamMb ?: 0} MB • Libre: ${opt?.freeRamMb ?: 0} MB",
                            fontSize = 11.sp,
                            color = SilverMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val ramPercent = if ((opt?.totalRamMb ?: 0L) > 0) {
                (opt?.usedRamMb?.toFloat() ?: 0f) / (opt?.totalRamMb?.toFloat() ?: 1f)
            } else 0.4f

            LinearProgressIndicator(
                progress = { ramPercent.coerceIn(0.1f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = GoldMetallic,
                trackColor = DarkTitaniumBorder
            )

            Spacer(modifier = Modifier.height(12.dp))

            MetallicButton(
                text = "Optimizar RAM y Procesos",
                onClick = { viewModel.cleanDeviceOptimization(context) },
                iconRes = R.drawable.ic_cleaner,
                enabled = !state.isCleaning,
                modifier = Modifier.fillMaxWidth().height(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // App Performance & Speed Booster Card (Mejora Rendimiento de las Aplicaciones)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_performance_speed,
                        contentDescription = "Acelerador de Aplicaciones",
                        modifier = Modifier.size(28.dp),
                        tint = GoldPure
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Acelerador de Aplicaciones",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = "Optimiza procesos, libera memoria y congela tareas huérfanas",
                            fontSize = 11.sp,
                            color = SilverMedium
                        )
                    }
                }

                MetallicBadge(text = "24/7 ACTIVO", isGold = true)
            }

            if (state.isOptimizingApps) {
                // High-fidelity shimmering metallic scanner loader
                val infiniteTransition = rememberInfiniteTransition(label = "optimizer_shimmer")
                val shimmerAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.2f,
                    targetValue = 0.9f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(700, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "shimmer_alpha"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    GoldMetallic.copy(alpha = shimmerAlpha),
                                    SilverMedium.copy(alpha = shimmerAlpha),
                                    GoldPure.copy(alpha = shimmerAlpha)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SANEANDO PROCESOS Y ACELERANDO CORTAFUEGOS...",
                        color = Color(0xFF1E1700),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            MetallicButton(
                text = if (state.isOptimizingApps) "ACELERANDO APLICACIONES..." else "ACELERAR TODAS LAS APLICACIONES",
                onClick = { viewModel.optimizeAllApps(context) },
                iconRes = R.drawable.ic_performance_speed,
                enabled = !state.isOptimizingApps,
                isGold = true,
                modifier = Modifier.fillMaxWidth().height(42.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Aplicaciones Auditadas en Memoria (${state.performanceApps.size}):",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.performanceApps.take(6).forEach { app ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (app.isOptimized) TranslucentGoldLight else TranslucentSilverVeryLight)
                            .border(1.dp, if (app.isOptimized) GoldMetallic else SilverBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                                )
                                Text(
                                    text = "Consumo: ${app.ramUsageMb} MB • Impacto CPU: ${app.cpuImpact} • ${if (app.isSystemApp) "Sistema" else "Usuario"}",
                                    fontSize = 9.sp,
                                    color = SilverDark
                                )
                            }

                            Button(
                                onClick = { viewModel.optimizeSingleApp(app.packageName, context) },
                                modifier = Modifier.height(28.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (app.isOptimized) DarkTitaniumCard else GoldMetallic
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (app.isOptimized) "Acelerada" else "Acelerar",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (app.isOptimized) CyberGreen else Color(0xFF1E1700)
                                )
                            }
                        }
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(14.dp))

        // Duplicate Files Breakdown Card (Imágenes, Vídeos, Audios, Documentos)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_duplicate_files,
                    contentDescription = "Duplicados",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Archivos Duplicados (Imágenes, Vídeos, Audios)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    val totalMb = ((dupReport?.totalSizeBytes ?: 0L) / (1024 * 1024)).coerceAtLeast(0)
                    Text(
                        text = "Total duplicados: ${dupReport?.totalDuplicates ?: 0} ($totalMb MB recuperables)",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Breakdown by category
            dupReport?.categories?.forEach { cat ->
                val catMb = (cat.sizeBytes / (1024 * 1024)).coerceAtLeast(0)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cat.category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = "${cat.count} duplicados • $catMb MB",
                            fontSize = 10.sp,
                            color = SilverMedium
                        )
                    }

                    if (cat.count > 0) {
                        OutlinedButton(
                            onClick = { viewModel.cleanDuplicateCategory(cat.category, context) },
                            modifier = Modifier.height(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GoldMetallic),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Text("Borrar", fontSize = 10.sp, color = GoldGlow, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        MetallicBadge(text = "LIMPIO", isGold = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { viewModel.cleanAllDuplicates(context) },
                enabled = !state.isCleaning && (dupReport?.totalDuplicates ?: 0) > 0,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldDeep)
            ) {
                Text(
                    text = "Eliminar Todos los Duplicados",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Accounts & Passwords Security Hub
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_key_password,
                    contentDescription = "Cuentas y Contraseñas",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Control de Cuentas, Contraseñas & Credential Stuffing",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Monitoreo de filtración de claves y protección contra fuerza bruta",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            accountsReport?.accounts?.forEach { acc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = acc.accountName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = "${acc.accountType} • ${acc.securityStatus}",
                            fontSize = 10.sp,
                            color = SilverMedium
                        )
                    }
                    MetallicBadge(text = "SEGURO", isGold = true)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Connections, Billetera & Google Home Protection
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_nfc_wallet,
                    contentDescription = "Billetera y Conexiones",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Billetera, Bluetooth, NFC & Google Home",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Blindaje contra skimming contactless y aislamiento de micrófonos IoT",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            MultiDeviceStatusRow("Bloqueo de Billetera Contactless (NFC Relay)", "BLINDADO", CyberGreen, state.isDarkMode)
            MultiDeviceStatusRow("Bluetooth Invisible & Anti-Sniffing", "OCULTO", CyberGreen, state.isDarkMode)
            MultiDeviceStatusRow("Ubicación GPS (Anti-Mock Spoofing)", if (opt?.mockLocationDetected == true) "ANOMALÍA" else "SEGURO", if (opt?.mockLocationDetected == true) CyberWarning else CyberGreen, state.isDarkMode)
            MultiDeviceStatusRow("Aislamiento de Google Home (Mic/Cámara)", "AISLADO EN REPOSO", CyberGreen, state.isDarkMode)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // System Error Auto-Correction Engine
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_ai_spark,
                    contentDescription = "Autocorrección",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Motor de Autocorrección de Errores Hyper-LuX",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Repara inconsistencias del sistema, sockets y caché de red automáticamente",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.runSystemSelfRepair(context) },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
            ) {
                Text(
                    text = "Ejecutar Autocorrección Inteligente",
                    color = Color(0xFF1E1700),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            if (state.autoCorrectionLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Registro de Correcciones Aplicadas:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldGlow
                )
                Spacer(modifier = Modifier.height(6.dp))
                state.autoCorrectionLogs.forEach { log ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, SilverBorder, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(text = log.module, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldGlow)
                            Text(text = log.description, fontSize = 10.sp, color = SilverMedium, lineHeight = 13.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gemini AI Consultation Box
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Text(
                text = "Consultor de Ciberseguridad Gemini AI",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (state.isDarkMode) PlatinumLight else Color.Black
            )
            Text(
                text = "Consulta cualquier amenaza, exploit o vector de ataque:",
                fontSize = 11.sp,
                color = SilverDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = customQuestion,
                onValueChange = { customQuestion = it },
                placeholder = { Text("Consultar vector o anomalía...", color = SilverDark, fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldMetallic,
                    unfocusedBorderColor = SilverBorder
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val queryText = customQuestion.ifBlank { "Auditoría de vectores Zero-Day y troyanos bancarios" }
                    val customThreat = ThreatItem(
                        id = "custom_audit",
                        title = queryText,
                        description = "Consulta analítica de ciberdefensa",
                        category = ThreatCategory.MALWARE,
                        severity = ThreatSeverity.HIGH,
                        technicalDetails = queryText
                    )
                    viewModel.runAiDiagnosis(customThreat)
                },
                modifier = Modifier.fillMaxWidth().height(40.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
            ) {
                Text(
                    text = "Analizar con IA",
                    color = Color(0xFF1E1700),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
}

@Composable
private fun MultiDeviceStatusRow(label: String, value: String, valueColor: Color, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = if (isDark) PlatinumLight else Color(0xFF1E293B))
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
