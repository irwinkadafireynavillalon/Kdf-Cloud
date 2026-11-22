package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppAuditItem
import com.example.model.ThreatSeverity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun PermissionsScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCameraAuditDetails by remember { mutableStateOf(false) }

    val filteredApps = state.apps
        .filter { app ->
            if (state.filterSystemApps) app.isSystemApp else !app.isSystemApp
        }
        .filter { app ->
            if (state.appSearchQuery.isBlank()) true
            else app.appName.contains(state.appSearchQuery, ignoreCase = true) ||
                    app.packageName.contains(state.appSearchQuery, ignoreCase = true)
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title & Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Control de Permisos & Root",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "Supervisión granular y desinstalación forzosa de sistema",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Immunity Notice Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_shield_check,
                    contentDescription = "Inmunidad",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Aislamiento e Inmunidad Hyper-LuX",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "La revocación forzosa no afecta el núcleo de seguridad de esta aplicación.",
                        fontSize = 10.sp,
                        color = SilverMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Banner de Monitoreo de Cámara en Centro de Permisos
        val camState = state.cameraMonitorState
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = if (camState.isHardwareInUse) CyberRed else GoldMetallic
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
                    SvgIcon(
                        resourceId = R.drawable.ic_eye_privacy,
                        contentDescription = "Centinela Óptico",
                        modifier = Modifier.size(24.dp),
                        tint = if (camState.isHardwareInUse) CyberRed else GoldPure
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Centinela Óptico (Vigilancia de Cámara)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (camState.isHardwareInUse) CyberRed else GoldPure
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            MetallicBadge(
                                text = if (camState.isHardwareInUse) "EN USO" else "ACTIVO",
                                isGold = !camState.isHardwareInUse
                            )
                        }
                        Text(
                            text = if (camState.isHardwareInUse) {
                                "¡Sensor activo! ${camState.activeLensFacing} • Interceptado por el centinela"
                            } else {
                                "${camState.appsWithCameraPermission.size} apps con permiso CAMERA • ${camState.totalBlockedAttempts} bloqueos"
                            },
                            fontSize = 10.sp,
                            color = SilverMedium
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.auditCameraPermissions()
                        showCameraAuditDetails = !showCameraAuditDetails
                    },
                    modifier = Modifier.height(32.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TranslucentGoldLight),
                    border = BorderStroke(1.dp, GoldMetallic),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (showCameraAuditDetails) "Ocultar" else "Auditar",
                        fontSize = 10.sp,
                        color = GoldPure,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = showCameraAuditDetails) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.toggleCameraStrictShield(!camState.isStrictShieldEnabled) },
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (camState.isStrictShieldEnabled) GoldMetallic else DarkTitaniumCard
                            ),
                            border = BorderStroke(1.dp, if (camState.isStrictShieldEnabled) GoldPure else CyberRed),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = if (camState.isStrictShieldEnabled) "Escudo Estricto: ON" else "Escudo Estricto: OFF",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (camState.isStrictShieldEnabled) Color(0xFF1E1700) else CyberWarning
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.simulateUnauthorizedCameraAttempt() },
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GoldMetallic),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "Simular Intrusión",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldPure
                            )
                        }
                    }

                    if (camState.appsWithCameraPermission.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        camState.appsWithCameraPermission.take(4).forEach { camApp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = camApp.appName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (state.isDarkMode) PlatinumLight else Color.Black
                                    )
                                    Text(
                                        text = camApp.packageName,
                                        fontSize = 8.5.sp,
                                        color = SilverMedium
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (camApp.isAuthorized) {
                                            viewModel.setCameraAppWhitelisted(camApp.packageName, false)
                                        } else {
                                            viewModel.blockCameraApp(camApp.packageName)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = if (camApp.isAuthorized) "Autorizada" else "Bloquear",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (camApp.isAuthorized) CyberGreen else CyberRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // System vs User Apps Segmented Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.setFilterSystemApps(false) },
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!state.filterSystemApps) GoldMetallic else DarkTitaniumCard
                ),
                border = if (!state.filterSystemApps) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Apps de Usuario",
                    color = if (!state.filterSystemApps) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = { viewModel.setFilterSystemApps(true) },
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.filterSystemApps) GoldMetallic else DarkTitaniumCard
                ),
                border = if (state.filterSystemApps) null else BorderStroke(1.dp, SilverBorder)
            ) {
                Text(
                    text = "Apps del Sistema",
                    color = if (state.filterSystemApps) Color(0xFF1E1600) else SilverMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = state.appSearchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Buscar aplicación o paquete...", color = SilverDark, fontSize = 12.sp) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldMetallic,
                unfocusedBorderColor = SilverBorder,
                focusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black,
                unfocusedTextColor = if (state.isDarkMode) PlatinumLight else Color.Black
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Apps List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                AppPermissionItemCard(
                    app = app,
                    isDark = state.isDarkMode,
                    onOpenSettings = { viewModel.openAppDetails(app.packageName, context) },
                    onForceDisableRoot = {
                        viewModel.forceDisableWithRoot(app.packageName, context)
                    },
                    onShareApp = {
                        com.example.util.ApkShareHelper.sharePackageApk(context, app.packageName, "${app.appName}.apk")
                    }
                )
            }
        }
    }
}

@Composable
private fun AppPermissionItemCard(
    app: AppAuditItem,
    isDark: Boolean,
    onOpenSettings: () -> Unit,
    onForceDisableRoot: () -> Unit,
    onShareApp: () -> Unit
) {
    val severityColor = when (app.riskLevel) {
        ThreatSeverity.CRITICAL -> CyberRed
        ThreatSeverity.HIGH -> CyberWarning
        ThreatSeverity.MEDIUM -> GoldMetallic
        ThreatSeverity.LOW -> CyberCyan
        ThreatSeverity.SAFE -> CyberGreen
    }

    MetallicCard(
        isDark = isDark,
        borderColor = if (app.isProtectedSelf) GoldPure else SilverBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.appName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (app.isProtectedSelf) GoldPure else if (isDark) PlatinumLight else Color.Black
                    )
                    if (app.isProtectedSelf) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(text = "BLINDADO", isGold = true)
                    }
                }
                Text(
                    text = app.packageName,
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(severityColor.copy(alpha = 0.2f))
                    .border(1.dp, severityColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Riesgo ${app.riskScore}%",
                    color = severityColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (app.dangerousPermissions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Permisos Críticos Detectados:",
                fontSize = 10.sp,
                color = SilverMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                app.dangerousPermissions.take(3).forEach { perm ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDark) DarkTitaniumBg else LightPlatinumCard)
                            .border(1.dp, SilverBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = perm.replace("_", " "),
                            fontSize = 9.sp,
                            color = if (isDark) PlatinumLight else Color.Black
                        )
                    }
                }
                if (app.dangerousPermissions.size > 3) {
                    Text(
                        text = "+${app.dangerousPermissions.size - 3}",
                        fontSize = 10.sp,
                        color = GoldMetallic,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Open Settings & Root Force Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!app.isProtectedSelf) {
                Button(
                    onClick = onForceDisableRoot,
                    modifier = Modifier.weight(1f).height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberRed),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_terminal_root,
                        contentDescription = "Root",
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (app.isSystemApp) "Inhabilitar (Root)" else "Desinstalar",
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).height(34.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, GoldMetallic),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Ajustes",
                    fontSize = 10.sp,
                    color = GoldGlow,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onShareApp,
                modifier = Modifier.size(34.dp)
            ) {
                SvgIcon(
                    resourceId = R.drawable.ic_share_app,
                    contentDescription = "Compartir Aplicación",
                    modifier = Modifier.size(16.dp),
                    tint = GoldMetallic
                )
            }
        }
    }
}
