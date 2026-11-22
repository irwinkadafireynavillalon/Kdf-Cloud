package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CyberActorProfile
import com.example.model.ThreatItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun ThreatsScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedThreatView by remember { mutableIntStateOf(0) } // 0: Amenazas Activas, 1: Matriz de Actores & Vectores

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Centro de Amenazas & Ciberdefensa",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "${state.threats.size} anomalías detectadas • Matriz de vectores activa",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }
            MetallicButton(
                text = "Escanear",
                onClick = { viewModel.startDeepScan() },
                iconRes = R.drawable.ic_shield_scan,
                modifier = Modifier.height(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // View Selector Switch: Amenazas vs Matriz de Actores
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedThreatView = 0 },
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedThreatView == 0) GoldMetallic else DarkTitaniumCard
                ),
                border = if (selectedThreatView == 0) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Detectadas (${state.threats.size})",
                    color = if (selectedThreatView == 0) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = { selectedThreatView = 1 },
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedThreatView == 1) GoldMetallic else DarkTitaniumCard
                ),
                border = if (selectedThreatView == 1) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Vectores & Actores",
                    color = if (selectedThreatView == 1) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AI Diagnosis Banner if active
        state.aiDiagnosis?.let { diag ->
            MetallicCard(
                isDark = state.isDarkMode,
                borderColor = GoldPure,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Diagnóstico IA: ${diag.threatTitle}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                    TextButton(onClick = { viewModel.clearAiDiagnosis() }) {
                        Text("Cerrar", color = SilverMedium, fontSize = 11.sp)
                    }
                }
                Text(text = "Vector: ${diag.attackVector}", fontSize = 11.sp, color = CyberCyan, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = diag.analysisText, fontSize = 11.sp, color = if (state.isDarkMode) PlatinumLight else Color.Black, lineHeight = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberGreen.copy(alpha = 0.15f))
                        .padding(6.dp)
                ) {
                    Text(text = "Acción: ${diag.recommendedFix}", fontSize = 10.sp, color = CyberGreen)
                }
            }
        }

        if (selectedThreatView == 0) {
            // View 0: Detected Threats
            if (state.threats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MetallicCard(
                        isDark = state.isDarkMode,
                        borderColor = CyberGreen.copy(alpha = 0.6f),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            SvgIcon(
                                resourceId = R.drawable.ic_shield_check,
                                contentDescription = "Sin amenazas",
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "¡Dispositivo 100% Blindado!",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberGreen
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No se detectaron malware, troyanos, rastreadores estatales, fugas WebRTC ni interferencias de SIM en el sistema.",
                                fontSize = 12.sp,
                                color = SilverMedium,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(state.threats, key = { it.id }) { threat ->
                        ThreatCardItem(
                            threat = threat,
                            isDark = state.isDarkMode,
                            onNeutralize = { viewModel.neutralizeThreat(threat, context) },
                            onQuarantine = { viewModel.toggleQuarantine(threat, context) },
                            onAiDiagnose = { viewModel.runAiDiagnosis(threat) }
                        )
                    }
                }
            }
        } else {
            // View 1: Cyber Actors and Defense Taxonomy Matrix
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "VECTORES DE AMENAZA & ACTORES SUPERVISADOS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldMetallic,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(state.cyberActors, key = { it.name }) { actor ->
                    CyberActorCard(actor = actor, isDark = state.isDarkMode)
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "DEFENSAS ESPECÍFICAS DE INGENIERÍA SOCIAL & RED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldMetallic,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "Phishing, Smishing (SMS) & Vishing (Voz)",
                        desc = "Filtro activo contra suplantación bancaria, mensajes fraudulentos y llamadas de ingeniería social.",
                        status = "BLOQUEADO",
                        isDark = state.isDarkMode
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "DDoS, DoS & Botnets",
                        desc = "Mitigación de inundación de paquetes y restricción de conexiones zombi entrantes.",
                        status = "BLINDADO",
                        isDark = state.isDarkMode
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "Man-in-the-Middle (MitM) & Envenenamiento ARP",
                        desc = "Inspección de certificados SSL/TLS y validación de puerta de enlace en redes Wi-Fi.",
                        status = "MONITOREADO",
                        isDark = state.isDarkMode
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "Inyecciones de Código (SQLi, XSS) & Fuerza Bruta",
                        desc = "Aislamiento de WebViews y limitación de intentos de credenciales en aplicaciones auditadas.",
                        status = "PROTEGIDO",
                        isDark = state.isDarkMode
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "SIM Swapping, Protocolos SS7 & Antenas Stingray",
                        desc = "Detección de degradación a 2G no cifrado y monitoreo de identificadores IMSI.",
                        status = "VIGILADO",
                        isDark = state.isDarkMode
                    )
                }

                item {
                    SpecialVectorItem(
                        title = "VoIP PBX Toll Fraud, Phreaking & Wiretapping",
                        desc = "Protección contra fraude telefónico IP, pinchado físico y desvíos de llamada no autorizados.",
                        status = "AISLADO",
                        isDark = state.isDarkMode
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreatCardItem(
    threat: ThreatItem,
    isDark: Boolean,
    onNeutralize: () -> Unit,
    onQuarantine: () -> Unit,
    onAiDiagnose: () -> Unit
) {
    val severityColor = when (threat.severity) {
        ThreatSeverity.CRITICAL -> CyberRed
        ThreatSeverity.HIGH -> CyberWarning
        ThreatSeverity.MEDIUM -> GoldMetallic
        ThreatSeverity.LOW -> CyberCyan
        ThreatSeverity.SAFE -> CyberGreen
    }

    val severityText = when (threat.severity) {
        ThreatSeverity.CRITICAL -> "CRÍTICO"
        ThreatSeverity.HIGH -> "ALTO RIESGO"
        ThreatSeverity.MEDIUM -> "MEDIO"
        ThreatSeverity.LOW -> "LEVE"
        ThreatSeverity.SAFE -> "SEGURO"
    }

    MetallicCard(
        isDark = isDark,
        borderColor = severityColor.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_bug_hunt,
                    contentDescription = "Threat",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = threat.category.name.replace("_", " "),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldMetallic
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(severityColor.copy(alpha = 0.2f))
                    .border(1.dp, severityColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = severityText,
                    color = severityColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = threat.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) PlatinumLight else Color.Black
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = threat.description,
            fontSize = 12.sp,
            color = SilverMedium,
            lineHeight = 16.sp
        )

        if (threat.technicalDetails.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDark) DarkTitaniumBg else LightPlatinumCard)
                    .padding(8.dp)
            ) {
                Text(
                    text = threat.technicalDetails,
                    fontSize = 10.sp,
                    color = SilverDark,
                    lineHeight = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onNeutralize,
                modifier = Modifier.weight(1f).height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
            ) {
                Text(
                    text = if (threat.packageName != null) "Desinstalar" else "Neutralizar",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            OutlinedButton(
                onClick = onQuarantine,
                modifier = Modifier.weight(1f).height(38.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GoldMetallic),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldGlow)
            ) {
                Text(
                    text = if (threat.isQuarantined) "Aislada" else "Cuarentena",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (threat.isQuarantined) CyberGreen else GoldGlow
                )
            }

            IconButton(
                onClick = onAiDiagnose,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GoldMetallic.copy(alpha = 0.2f))
                    .border(1.dp, GoldMetallic, RoundedCornerShape(10.dp))
            ) {
                SvgIcon(
                    resourceId = R.drawable.ic_ai_spark,
                    contentDescription = "Diagnóstico IA",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CyberActorCard(actor: CyberActorProfile, isDark: Boolean) {
    MetallicCard(
        isDark = isDark,
        borderColor = if (actor.isBlocked) CyberGreen.copy(alpha = 0.4f) else GoldMetallic.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = actor.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) PlatinumLight else Color.Black
                )
                Text(
                    text = actor.description,
                    fontSize = 11.sp,
                    color = SilverDark,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            MetallicBadge(text = actor.defenseStatus, isGold = !actor.isBlocked)
        }
    }
}

@Composable
private fun SpecialVectorItem(title: String, desc: String, status: String, isDark: Boolean) {
    MetallicCard(
        isDark = isDark,
        borderColor = SilverBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPure
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = SilverDark,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            MetallicBadge(text = status, isGold = true)
        }
    }
}
