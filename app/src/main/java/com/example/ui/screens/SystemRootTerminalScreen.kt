package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppAuditItem
import com.example.ui.components.MetallicBadge
import com.example.ui.components.SvgIcon
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

/**
 * Terminal de Control y Modificación del Sistema
 * Permite ejecutar instrucciones directas con privilegios Root/SuperUser,
 * forzar desinstalación o inhabilitación de aplicaciones del sistema/usuario,
 * purgar memoria y controlar funciones de ciberdefensa en tiempo real.
 */
@Composable
fun SystemRootTerminalScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var inputCommand by remember { mutableStateOf("") }
    var showAppSelectorDialog by remember { mutableStateOf(false) }
    var appActionPrefix by remember { mutableStateOf("uninstall") } // "uninstall" or "disable"

    // Auto-scroll al final cuando se añada una nueva salida
    LaunchedEffect(state.terminalEntries.size, state.isExecutingTerminal) {
        if (state.terminalEntries.isNotEmpty()) {
            listState.animateScrollToItem(state.terminalEntries.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("system_root_terminal_screen")
    ) {
        // Cabecera de la Terminal
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.2.dp, GoldSilverDuoBrush), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SvgIcon(
                            resourceId = R.drawable.ic_terminal_root,
                            contentDescription = "Terminal Root",
                            modifier = Modifier.size(24.dp),
                            tint = GoldPure
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "TERMINAL ROOT & SISTEMA",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp,
                                    color = GoldPure
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                MetallicBadge(
                                    text = if (state.isRootSession) "ROOT #0" else "SH ELEVADO",
                                    isGold = state.isRootSession
                                )
                            }
                            Text(
                                text = "Control total de particiones, apps del sistema y kernel",
                                fontSize = 9.5.sp,
                                color = SilverMedium
                            )
                        }
                    }

                    // Limpiar pantalla
                    IconButton(
                        onClick = { viewModel.clearTerminal() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Limpiar Consola",
                            tint = SilverDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Fila de Macros y Acciones Rápidas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TerminalQuickChip(
                        label = "ROOT: SuperUser",
                        isGold = true,
                        onClick = { viewModel.runTerminalInteractiveCommand("root", context) }
                    )
                    TerminalQuickChip(
                        label = "Centinela Cámara",
                        isGold = true,
                        onClick = { viewModel.runTerminalInteractiveCommand("camera-shield", context) }
                    )
                    TerminalQuickChip(
                        label = "Auditar Cámara",
                        isGold = false,
                        onClick = { viewModel.runTerminalInteractiveCommand("camera-shield audit", context) }
                    )
                    TerminalQuickChip(
                        label = "Simular Intrusión",
                        isGold = true,
                        onClick = { viewModel.simulateUnauthorizedCameraAttempt() }
                    )
                    TerminalQuickChip(
                        label = "Desinstalar App",
                        isGold = false,
                        onClick = {
                            appActionPrefix = "uninstall"
                            showAppSelectorDialog = true
                        }
                    )
                    TerminalQuickChip(
                        label = "Inhabilitar App",
                        isGold = false,
                        onClick = {
                            appActionPrefix = "disable"
                            showAppSelectorDialog = true
                        }
                    )
                    TerminalQuickChip(
                        label = "Purgar RAM",
                        isGold = true,
                        onClick = { viewModel.runTerminalInteractiveCommand("opt-mem", context) }
                    )
                    TerminalQuickChip(
                        label = "Vaciar Caché",
                        isGold = false,
                        onClick = { viewModel.runTerminalInteractiveCommand("opt-cache", context) }
                    )
                    TerminalQuickChip(
                        label = "Blindar SS7",
                        isGold = true,
                        onClick = { viewModel.runTerminalInteractiveCommand("ss7 on", context) }
                    )
                    TerminalQuickChip(
                        label = "Aislar WebRTC",
                        isGold = false,
                        onClick = { viewModel.runTerminalInteractiveCommand("webrtc on", context) }
                    )
                    TerminalQuickChip(
                        label = "Listar Apps",
                        isGold = false,
                        onClick = { viewModel.runTerminalInteractiveCommand("apps", context) }
                    )
                    TerminalQuickChip(
                        label = "Ayuda",
                        isGold = true,
                        onClick = { viewModel.runTerminalInteractiveCommand("help", context) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Módulo Interactivo de Monitoreo de Cámara y Anti-Espionaje Óptico
        CameraMonitorTerminalCard(
            state = state,
            viewModel = viewModel,
            onRunCommand = { cmd -> viewModel.runTerminalInteractiveCommand(cmd, context) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Ventana de Consola (Estilo Dark Titanium / Darcula con borde metálico)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(BorderStroke(1.dp, Color(0xFF2E384D)), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1017))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                // Barra superior de la ventana de la terminal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF10B981)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isRootSession) "root@hyperlux-core:~#" else "hyperlux@android:~$",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isRootSession) GoldPure else SilverMedium
                        )
                    }

                    Text(
                        text = "BASH / LINUX SHELL",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp,
                        color = Color(0xFF6B7280)
                    )
                }

                HorizontalDivider(color = Color(0xFF1F2937), thickness = 0.8.dp)

                Spacer(modifier = Modifier.height(6.dp))

                // Buffer de salida de texto de la terminal
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.terminalEntries, key = { it.id }) { entry ->
                        TerminalOutputBlock(
                            entry = entry,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(entry.output))
                                Toast.makeText(context, "Salida copiada al portapapeles", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    if (state.isExecutingTerminal) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.5.dp,
                                    color = GoldPure
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ejecutando instrucción en el núcleo del sistema...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = GoldLight
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Barra de Entrada de Comandos Interactiva
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.6f)), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.isRootSession) "# " else "$ ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = if (state.isRootSession) GoldPure else CyberGreen
                )

                OutlinedTextField(
                    value = inputCommand,
                    onValueChange = { inputCommand = it },
                    placeholder = {
                        Text(
                            text = "Escribe un comando... ('help', 'apps', 'uninstall <pkg>', 'root')",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF6B7280)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("terminal_command_input"),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = PlatinumLight
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                Button(
                    onClick = {
                        if (inputCommand.isNotBlank()) {
                            viewModel.runTerminalInteractiveCommand(inputCommand, context)
                            inputCommand = ""
                        }
                    },
                    enabled = inputCommand.isNotBlank() && !state.isExecutingTerminal,
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("terminal_execute_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Ejecutar",
                            tint = Color(0xFF1E1700),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "EJECUTAR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1700)
                        )
                    }
                }
            }
        }
    }

    // Cuadro de diálogo para seleccionar app a desinstalar o inhabilitar con comando
    if (showAppSelectorDialog) {
        AppSelectionTargetDialog(
            apps = state.apps,
            actionPrefix = appActionPrefix,
            onDismiss = { showAppSelectorDialog = false },
            onSelectApp = { selectedApp ->
                inputCommand = "$appActionPrefix ${selectedApp.packageName}"
                showAppSelectorDialog = false
            }
        )
    }
}

/**
 * Bloque individual de salida formateada en la terminal.
 */
@Composable
private fun TerminalOutputBlock(
    entry: com.example.model.TerminalEntry,
    onCopy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F1522).copy(alpha = 0.6f))
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (entry.isRoot) "[ROOT]# " else "$ ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (entry.isRoot) GoldPure else CyberGreen
                )
                Text(
                    text = entry.command,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PlatinumLight
                )
            }

            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copiar salida",
                    tint = SilverDark,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = entry.output,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            lineHeight = 13.sp,
            color = if (entry.isSuccess) Color(0xFFA9B7C6) else CyberRed
        )
    }
}

/**
 * Chip de acción rápida en la barra de herramientas de la terminal.
 */
@Composable
private fun TerminalQuickChip(
    label: String,
    isGold: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isGold) TranslucentGoldLight else TranslucentSilverLight)
            .border(
                1.dp,
                if (isGold) GoldMetallic.copy(alpha = 0.6f) else SilverBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isGold) GoldLight else PlatinumLight
        )
    }
}

/**
 * Selector interactivo de aplicaciones para generar el comando de desinstalación o inhabilitación.
 */
@Composable
private fun AppSelectionTargetDialog(
    apps: List<AppAuditItem>,
    actionPrefix: String,
    onDismiss: () -> Unit,
    onSelectApp: (AppAuditItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredApps = remember(searchQuery, apps) {
        if (searchQuery.isBlank()) apps else apps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Seleccionar App para $actionPrefix",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar aplicación o paquete...", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredApps) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkTitaniumCard)
                                .clickable { onSelectApp(app) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PlatinumLight
                                )
                                Text(
                                    text = app.packageName,
                                    fontSize = 8.5.sp,
                                    color = SilverMedium,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            if (app.isSystemApp) {
                                Text(
                                    text = "SISTEMA",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberWarning
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CERRAR", color = SilverMedium)
            }
        },
        containerColor = DarkTitaniumSurface,
        shape = RoundedCornerShape(14.dp)
    )
}

/**
 * Módulo de Monitoreo de Hardware de Cámara y Centinela Óptico.
 * Muestra el estado en tiempo real del hardware (Frontal/Trasero),
 * permite simular ataques, auditar permisos y controlar la lista blanca.
 */
@Composable
private fun CameraMonitorTerminalCard(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    onRunCommand: (String) -> Unit
) {
    val camState = state.cameraMonitorState
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                BorderStroke(
                    1.dp,
                    if (camState.isHardwareInUse) CyberRed.copy(alpha = 0.8f) else GoldMetallic.copy(alpha = 0.5f)
                ),
                RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (camState.isHardwareInUse) Color(0xFF1E0A0A) else (if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_eye_privacy,
                        contentDescription = "Monitoreo de Cámara",
                        modifier = Modifier.size(20.dp),
                        tint = if (camState.isHardwareInUse) CyberRed else GoldPure
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MONITOR Y CENTINELA DE CÁMARA",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (camState.isHardwareInUse) CyberRed else GoldPure,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            MetallicBadge(
                                text = if (camState.isHardwareInUse) "EN USO" else "PROTEGIDO",
                                isGold = !camState.isHardwareInUse
                            )
                        }
                        Text(
                            text = if (camState.isHardwareInUse) {
                                "ALERTA: Sensor óptico activo (${camState.activeLensFacing ?: "Hardware"})"
                            } else {
                                "Vigilancia en tiempo real (${camState.availableCameraCount} lentes) • ${camState.totalBlockedAttempts} bloqueos"
                            },
                            fontSize = 9.sp,
                            color = if (camState.isHardwareInUse) CyberWarning else SilverMedium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Desplegar Detalles",
                            tint = GoldMetallic,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Botones de acción rápida del sensor de cámara
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.simulateUnauthorizedCameraAttempt()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TranslucentGoldLight),
                    border = BorderStroke(0.8.dp, GoldMetallic.copy(alpha = 0.8f)),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SIMULAR INTRUSIÓN",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                }

                Button(
                    onClick = {
                        onRunCommand("camera-shield audit")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TranslucentSilverLight),
                    border = BorderStroke(0.8.dp, SilverBorder),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AUDITAR PERMISOS",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PlatinumLight
                    )
                }

                Button(
                    onClick = {
                        viewModel.toggleCameraStrictShield(!camState.isStrictShieldEnabled)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (camState.isStrictShieldEnabled) TranslucentGoldLight else Color(0xFF261010)
                    ),
                    border = BorderStroke(0.8.dp, if (camState.isStrictShieldEnabled) GoldMetallic else CyberRed),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (camState.isStrictShieldEnabled) "ESCUDO: ON" else "ESCUDO: OFF",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (camState.isStrictShieldEnabled) GoldPure else CyberWarning
                    )
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = DarkTitaniumBorder, thickness = 0.6.dp)
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "APLICACIONES CON ACCESO A CÁMARA (${camState.appsWithCameraPermission.size})",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val sampleApps = camState.appsWithCameraPermission.take(4)
                if (sampleApps.isEmpty()) {
                    Text(
                        text = "Ejecuta 'Auditar Permisos' para inspeccionar apps instaladas.",
                        fontSize = 9.sp,
                        color = SilverDark
                    )
                } else {
                    sampleApps.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PlatinumLight
                                )
                                Text(
                                    text = app.packageName,
                                    fontSize = 8.sp,
                                    color = SilverMedium,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MetallicBadge(
                                    text = if (app.isAuthorized) "AUTORIZADA" else "NO AUTORIZADA",
                                    isGold = app.isAuthorized
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        if (app.isAuthorized) {
                                            viewModel.setCameraAppWhitelisted(app.packageName, false)
                                        } else {
                                            viewModel.blockCameraApp(app.packageName)
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (app.isAuthorized) Icons.Default.LockOpen else Icons.Default.Block,
                                        contentDescription = "Cambiar Permiso",
                                        tint = if (app.isAuthorized) GoldLight else CyberRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
