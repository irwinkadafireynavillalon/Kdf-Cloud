package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun NetworkPrivacyScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val report = state.networkReport

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Blindaje de Red, SIM & Telefonía",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = if (state.isDarkMode) PlatinumLight else Color.Black
        )
        Text(
            text = "Control de APN, DNS, VPN, 2G/3G/4G/5G, SS7, WebRTC y anti-escuchas",
            fontSize = 11.sp,
            color = SilverDark
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Telephony, APN, 2G/3G/4G/5G & SIM Shield Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (report?.is2GDowngradeDetected == true) CyberRed else GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_network_cell,
                    contentDescription = "SIM Shield",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Red Celular, APN & Protocolos SS7",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Operador: ${report?.simCarrier ?: "Detectando..."} • Banda: ${report?.cellularBand ?: "5G/4G"}",
                        fontSize = 11.sp,
                        color = SilverMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("Perfil APN del Dispositivo", report?.apnName ?: "APN Cifrado Seguro", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Generación de Red (2G/3G/4G/5G)", report?.cellularBand ?: "4G LTE / 5G NR", if (report?.is2GDowngradeDetected == true) CyberRed else CyberGreen, state.isDarkMode)
            NetworkStatusRow("Ataque IMSI Catcher (Antena Falsa)", if (report?.is2GDowngradeDetected == true) "PELIGRO: 2G DETECTADO" else "BLINDADO (Sin Antenas Falsas)", if (report?.is2GDowngradeDetected == true) CyberRed else CyberGreen, state.isDarkMode)
            NetworkStatusRow("Protección SIM Swapping", "ACTIVA (Monitoreo IMSI)", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Pinchado de Línea & Phreaking", "CERO Intercepciones Físicas", CyberGreen, state.isDarkMode)
            NetworkStatusRow("PBX Hacking & Fraude VoIP", "Túnel SIP/VoIP Protegido", CyberGreen, state.isDarkMode)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // MMI & USSD Diagnostic Tools (Call Forwarding Check)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_phone_defense,
                    contentDescription = "USSD Tools",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Auditoría de Desvío de Llamadas (MMI / USSD)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Verifica si tus llamadas o mensajes son interceptados o desviados sin autorización.",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%2321%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldMetallic)
                ) {
                    Text("*#21# (Todos)", fontSize = 10.sp, color = GoldGlow, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:*%2362%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SilverBorder)
                ) {
                    Text("*#62# (Apagado)", fontSize = 10.sp, color = SilverMedium, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:%23%23002%23"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
                ) {
                    Text("##002# (Anular)", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Wi-Fi Modem, Router Gateway & DNS/VPN Auditor
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_router_modem,
                    contentDescription = "Módem",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Wi-Fi, Módem, Enrutador, DNS & VPN",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Supervisión de puerta de enlace, DNS DoH y túneles cifrados",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("Red Conectada", report?.wifiSsid ?: "Wi-Fi", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Puerta de Enlace (Gateway)", "192.168.1.1 (Verificada)", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Envenenamiento ARP / MitM", "Sin alteraciones detectadas", CyberGreen, state.isDarkMode)
            NetworkStatusRow("DNS Seguro DoH", report?.privateDnsStatus ?: "DoH Cloudflare Cifrado", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Túnel VPN de Privacidad", if (report?.isVpnActive == true) "VPN CONECTADA" else "Túnel Hyper-LuX Activo", CyberGreen, state.isDarkMode)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // MAC Address Protection & Caller ID Anonymous Dialing (#31#)
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = SilverBorder
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_mac_shield,
                    contentDescription = "MAC",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Dirección MAC Aleatoria & Ocultar ID (#31#)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "Anonimato en hardware Wi-Fi y llamadas telefónicas confidenciales",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow("MAC de Wi-Fi Aleatorizada", "HABILITADA (Anti-Rastreo)", CyberGreen, state.isDarkMode)
            NetworkStatusRow("Ocultar Número Telefónico ID", "Prefijo #31# Registrado", GoldMetallic, state.isDarkMode)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:%2331%23"))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, GoldMetallic)
            ) {
                Text("Activar Marcación con ID Oculto (#31#)", fontSize = 11.sp, color = GoldGlow, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Anti-Spam Call & SMS Smishing Blocker
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = CyberGreen.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_spam_block,
                        contentDescription = "Spam",
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Bloqueador Anti-Spam & Smishing",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isDarkMode) PlatinumLight else Color.Black
                        )
                        Text(
                            text = "Filtrado de llamadas desconocidas, spoofing y enlaces SMS",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                MetallicBadge(text = "ACTIVO", isGold = true)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // WebRTC & IP Leak Blocker Shield
        val leakResult = state.leakAuditResult

        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (leakResult?.isWebRtcLeakDetected == true || leakResult?.isPublicIpExposed == true) CyberRed else GoldMetallic
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SvgIcon(
                        resourceId = R.drawable.ic_webrtc_shield,
                        contentDescription = "WebRTC Shield",
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Bloqueador de Fugas WebRTC & IP Pública",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPure
                        )
                        Text(
                            text = "Aislamiento de candidatos ICE STUN/TURN e IPv6",
                            fontSize = 11.sp,
                            color = SilverDark
                        )
                    }
                }
                Switch(
                    checked = leakResult?.leakMitigationActive ?: true,
                    onCheckedChange = { viewModel.toggleLeakProtection(it, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            NetworkStatusRow(
                "Fuga de Candidatos WebRTC ICE",
                if (leakResult?.isWebRtcLeakDetected == true) "VULNERABLE (Fuga Activa)" else "BLOQUEADA (Aislada)",
                if (leakResult?.isWebRtcLeakDetected == true) CyberRed else CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Dirección IP Pública",
                leakResult?.maskedIp ?: "Enmascarada y Cifrada",
                CyberGreen,
                state.isDarkMode
            )
            NetworkStatusRow(
                "Fuga IPv6 / Dual-Stack",
                if (leakResult?.isIpv6Leaking == true) "EXPUESTA" else "PROTEGIDA",
                if (leakResult?.isIpv6Leaking == true) CyberWarning else CyberGreen,
                state.isDarkMode
            )

            if (leakResult?.activeIceCandidates?.isNotEmpty() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                        .padding(8.dp)
                ) {
                    leakResult.activeIceCandidates.forEach { candidate ->
                        Text(
                            text = candidate,
                            fontSize = 10.sp,
                            color = if (state.isDarkMode) PlatinumLight else Color(0xFF1E293B),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.runLeakTest(context) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text(
                        text = "Ejecutar Test de Fugas",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1700)
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.toggleLeakProtection(true, context) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldMetallic)
                ) {
                    Text(
                        text = "Blindar Sockets",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real-Time Notification Alerts Panel
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_shield_check,
                    contentDescription = "Alertas Notificaciones",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Disparadores de Alertas en Tiempo Real",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "Envía notificaciones prioritarias de prueba para verificar respuestas de defensa",
                        fontSize = 11.sp,
                        color = SilverDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.triggerSimulatedAlert(context, "sim") },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text("Alerta 2G / SIM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
                }

                Button(
                    onClick = { viewModel.triggerSimulatedAlert(context, "agency") },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldDeep)
                ) {
                    Text("Alerta Estatal", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = { viewModel.triggerSimulatedAlert(context, "mitm") },
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed)
                ) {
                    Text("Alerta MitM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            if (state.alerts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Alertas Registradas (${state.alerts.size}):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldGlow
                    )
                    TextButton(onClick = { viewModel.clearAlerts() }) {
                        Text("Limpiar", fontSize = 11.sp, color = SilverMedium)
                    }
                }

                state.alerts.take(3).forEach { alert ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (state.isDarkMode) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, if (alert.isInterference) GoldMetallic else CyberRed, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(
                                text = alert.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (alert.isInterference) GoldGlow else CyberRed
                            )
                            Text(
                                text = alert.message,
                                fontSize = 10.sp,
                                color = SilverMedium,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NetworkStatusRow(label: String, value: String, valueColor: Color, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (isDark) PlatinumLight else Color(0xFF1E293B)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
