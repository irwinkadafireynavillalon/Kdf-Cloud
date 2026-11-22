package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun DashboardScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Royal Shield Crest with Animated Radar
        MetallicShieldCrest(
            isScanning = state.isScanning,
            score = state.securityScore,
            onClick = { viewModel.startDeepScan() }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Scanning Status Bar
        AnimatedVisibility(visible = state.isScanning) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { state.scanProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldMetallic,
                    trackColor = DarkTitaniumBorder,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.scanProgress}% • ${state.scanStatusText}",
                    color = GoldGlow,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (!state.isScanning) {
            Text(
                text = state.scanStatusText,
                color = if (state.threats.isEmpty()) CyberGreen else CyberWarning,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Action Button: Iniciar Escaneo Completo
        MetallicButton(
            text = if (state.isScanning) "ESCANEANDO SISTEMA..." else "INICIAR ESCANEO PROFUNDO",
            onClick = { viewModel.startDeepScan() },
            iconRes = R.drawable.ic_shield_scan,
            enabled = !state.isScanning,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Action Button: Compartir APK
        Button(
            onClick = { com.example.util.ApkShareHelper.shareSelfApk(context) },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(23.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard),
            border = BorderStroke(1.dp, GoldMetallic)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_share_app,
                    contentDescription = "Compartir APK",
                    modifier = Modifier.size(20.dp),
                    tint = GoldPure
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMPARTIR APLICACIÓN EN FORMATO APK",
                    color = GoldGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Overview Metric Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Threats Card
            MetallicCard(
                modifier = Modifier.weight(1f).clickable { viewModel.setTab(1) },
                isDark = state.isDarkMode,
                borderColor = if (state.threats.isEmpty()) CyberGreen.copy(alpha = 0.5f) else CyberRed.copy(alpha = 0.8f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_bug_hunt,
                        contentDescription = "Amenazas",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Amenazas",
                        fontSize = 12.sp,
                        color = SilverMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.threats.size}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.threats.isEmpty()) CyberGreen else CyberRed
                )
                Text(
                    text = if (state.threats.isEmpty()) "Dispositivo seguro" else "Acción requerida",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }

            // Permissions Audited Card
            MetallicCard(
                modifier = Modifier.weight(1f).clickable { viewModel.setTab(2) },
                isDark = state.isDarkMode,
                borderColor = GoldMetallic.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_permission_gear,
                        contentDescription = "Permisos",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Aplicaciones",
                        fontSize = 12.sp,
                        color = SilverMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.apps.size}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldPure
                )
                Text(
                    text = "Permisos auditados",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Panel de Defensa en Tiempo Real con Animación de Pulso Metálico Oro y Plata
        RealTimeDefensePanel(
            isActive = state.isSentinelActive,
            defenseLevel = state.suiteSettings.defenseLevel,
            securityScore = state.securityScore,
            threatsCount = state.threats.size,
            isDark = state.isDarkMode,
            onToggleActive = { viewModel.toggleSentinelService(context) },
            onScanClick = { viewModel.startDeepScan() }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Security Defense Pillars
        Text(
            text = "MATRIZ DE CIBERDEFENSA HYPER-LUX A&O",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoldMetallic,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp)
        )

        DefensePillarRow(
            title = "Blindaje SIM, Protocolos SS7 & Antenas 2G",
            desc = "Supervisa suplantación SIM Swapping, antenas falsas IMSI Catcher (Stingray) y desvíos MMI",
            iconRes = R.drawable.ic_phone_defense,
            status = "ACTIVO",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(3) }
        )

        DefensePillarRow(
            title = "Aislamiento WebRTC, Localhost & Fuga IP",
            desc = "Bloquea candidatos ICE STUN/TURN, puertos locales abiertos y enmascara IP pública",
            iconRes = R.drawable.ic_webrtc_shield,
            status = "BLINDADO",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(3) }
        )

        DefensePillarRow(
            title = "Base de Datos Room (Auditoría Forense)",
            desc = "Registro persistente de intentos de rastreo, cambios de kernel y anomalías detectadas en segundo plano",
            iconRes = R.drawable.ic_terminal_root,
            status = "${state.roomAuditLogs.size} EVENTOS",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(4) }
        )

        val camState = state.cameraMonitorState
        DefensePillarRow(
            title = "Anti-Espionaje: Centinela Óptico & Micrófono",
            desc = if (camState.isHardwareInUse) "¡Sensor de cámara activo (${camState.activeLensFacing ?: "Hardware"})! Vigilado en tiempo real" else "Vigilancia en tiempo real de lente y sensores contra spyware (${camState.totalBlockedAttempts} bloqueos)",
            iconRes = R.drawable.ic_eye_privacy,
            status = if (camState.isHardwareInUse) "EN USO" else "PROTEGIDO",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(2) }
        )

        DefensePillarRow(
            title = "Protección de Billetera Contactless & NFC",
            desc = "Bloquea ataques de relay en pagos móviles, skimming y visibilidad Bluetooth",
            iconRes = R.drawable.ic_nfc_wallet,
            status = "SEGURO",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(5) }
        )

        DefensePillarRow(
            title = "Defensa Anti-Rastreo Gubernamental & Policía",
            desc = "Filtrado de telemetría invasiva, geolocalización simulada y registros de red",
            iconRes = R.drawable.ic_cyber_agency,
            status = "AISLADO",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(1) }
        )

        DefensePillarRow(
            title = "Optimizador, Duplicados & Autocorrección",
            desc = "Limpieza de imágenes, vídeos, audios duplicados, caché y reparación de errores",
            iconRes = R.drawable.ic_cleaner,
            status = "DISPONIBLE",
            isDark = state.isDarkMode,
            onClick = { viewModel.setTab(5) }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun DefensePillarRow(
    title: String,
    desc: String,
    iconRes: Int,
    status: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    MetallicCard(
        isDark = isDark,
        borderColor = SilverBorder,
        modifier = Modifier.padding(vertical = 4.dp).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SvgIcon(
                resourceId = iconRes,
                contentDescription = title,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) PlatinumLight else Color(0xFF0F172A)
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
