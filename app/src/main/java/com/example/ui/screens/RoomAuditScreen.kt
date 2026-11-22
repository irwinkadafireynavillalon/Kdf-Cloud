package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SystemAuditLogEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RoomAuditScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val filter = state.selectedRoomFilter

    val displayedLogs = remember(state.roomAuditLogs, filter) {
        if (filter == "ALL") {
            state.roomAuditLogs
        } else {
            state.roomAuditLogs.filter { it.eventType == filter }
        }
    }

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
                    text = "Base de Datos Room (Auditoría)",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isDarkMode) PlatinumLight else Color.Black
                )
                Text(
                    text = "${state.roomAuditLogs.size} eventos persistidos • Registro forense local",
                    fontSize = 11.sp,
                    color = SilverDark
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.runManualRoomAudit(context) },
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                ) {
                    Text(
                        text = "Auditar a Room",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1700)
                    )
                }

                if (state.roomAuditLogs.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { viewModel.clearRoomLogs() },
                        modifier = Modifier.height(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SilverBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SilverDark)
                    ) {
                        Text(
                            text = "Limpiar DB",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SilverMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Architecture Summary Card
        MetallicCard(
            isDark = state.isDarkMode,
            borderColor = GoldMetallic
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SvgIcon(
                    resourceId = R.drawable.ic_terminal_root,
                    contentDescription = "Room Architecture",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Arquitectura de Servicio & Persistencia Room",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPure
                    )
                    Text(
                        text = "El servicio Centinela audita periódicamente en segundo plano y persiste intentos de rastreo y modificaciones del sistema en SQLite local cifrado.",
                        fontSize = 11.sp,
                        color = SilverMedium,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val filterOptions = listOf(
                "ALL" to "Todos (${state.roomAuditLogs.size})",
                "TRACKING_ATTEMPT" to "Rastreos",
                "SYSTEM_CHANGE" to "Sistema",
                "NETWORK_TAMPERING" to "Red & Fugas",
                "UNAUTHORIZED_PORT" to "Puertos",
                "SIM_ANOMALY" to "SIM & Celular"
            )

            items(filterOptions) { (key, label) ->
                val isSelected = filter == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) GoldMetallic else if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard)
                        .border(1.dp, if (isSelected) GoldPure else SilverBorder, RoundedCornerShape(8.dp))
                        .clickable { viewModel.setRoomFilter(key) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color(0xFF1E1700) else SilverMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Logs List
        if (displayedLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                MetallicCard(
                    isDark = state.isDarkMode,
                    borderColor = SilverBorder,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        SvgIcon(
                            resourceId = R.drawable.ic_shield_check,
                            contentDescription = "Sin registros",
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Sin registros para este filtro",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SilverMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Presiona 'Auditar a Room' para ejecutar una inspección exhaustiva inmediata.",
                            fontSize = 11.sp,
                            color = SilverDark,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(displayedLogs, key = { it.id }) { logItem ->
                    RoomLogItemCard(
                        log = logItem,
                        isDark = state.isDarkMode,
                        onDelete = { viewModel.deleteRoomLog(logItem.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomLogItemCard(
    log: SystemAuditLogEntity,
    isDark: Boolean,
    onDelete: () -> Unit
) {
    val severityColor = when (log.severity) {
        "CRITICAL" -> CyberRed
        "HIGH" -> CyberWarning
        "MEDIUM" -> GoldMetallic
        "LOW" -> CyberCyan
        else -> SilverMedium
    }

    val typeLabel = when (log.eventType) {
        "TRACKING_ATTEMPT" -> "INTENTO DE RASTREO"
        "SYSTEM_CHANGE" -> "MODIFICACIÓN DEL SISTEMA"
        "NETWORK_TAMPERING" -> "INTERFERENCIA DE RED"
        "UNAUTHORIZED_PORT" -> "PUERTO NO AUTORIZADO"
        "SIM_ANOMALY" -> "ANOMALÍA SIM / 2G"
        else -> log.eventType
    }

    val formattedTime = remember(log.timestamp) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    MetallicCard(
        isDark = isDark,
        borderColor = severityColor.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(severityColor.copy(alpha = 0.2f))
                        .border(1.dp, severityColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = log.severity,
                        color = severityColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = typeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldMetallic
                )
            }

            Text(
                text = formattedTime,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = SilverDark
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = log.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) PlatinumLight else Color.Black
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = log.description,
            fontSize = 11.sp,
            color = SilverMedium,
            lineHeight = 15.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Target Resource & Mitigation Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isDark) DarkTitaniumBg else LightPlatinumCard)
                .padding(8.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Recurso: ${log.targetResource}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) PlatinumLight else Color.Black
                    )
                    Text(
                        text = "ID: #${log.id}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SilverDark
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Mitigación: ${log.mitigationActionTaken}",
                    fontSize = 10.sp,
                    color = CyberGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onDelete,
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = "Eliminar de Room",
                    fontSize = 10.sp,
                    color = SilverDark
                )
            }
        }
    }
}
