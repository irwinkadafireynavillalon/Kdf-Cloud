package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

/**
 * Panel de Defensa en Tiempo Real
 * Muestra el estado activo de la suite de seguridad con animación de pulso metálico
 * multicapa en transiciones de tonos Oro (Gold) y Plata (Silver/Platinum).
 */
@Composable
fun RealTimeDefensePanel(
    isActive: Boolean,
    defenseLevel: String,
    securityScore: Int,
    threatsCount: Int,
    isDark: Boolean,
    onToggleActive: () -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Transición infinita para el pulso metálico oro y plata
    val infiniteTransition = rememberInfiniteTransition(label = "metallic_defense_pulse")

    // Onda 1: Expansión de pulso dorado
    val goldPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = if (isActive) 1.25f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gold_pulse_scale"
    )

    val goldPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gold_pulse_alpha"
    )

    // Onda 2: Expansión de pulso plateado desfasado
    val silverPulseScale by infiniteTransition.animateFloat(
        initialValue = 1.02f,
        targetValue = if (isActive) 1.40f else 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, delayMillis = 300, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "silver_pulse_scale"
    )

    val silverPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.50f,
        targetValue = 0.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, delayMillis = 300, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "silver_pulse_alpha"
    )

    // Rotación suave del radar orbital de ciberdefensa
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rotation"
    )

    // Brillo oscilante oro-plata para el borde del chasis
    val borderShimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_shimmer"
    )

    // Gradiente dinámico de borde oro-plata
    val chassisBorderBrush = Brush.linearGradient(
        colors = listOf(
            GoldPure.copy(alpha = 0.9f),
            PlatinumLight.copy(alpha = 0.7f),
            GoldMetallic.copy(alpha = 0.95f),
            SilverMedium.copy(alpha = 0.8f),
            GoldDeep.copy(alpha = 0.9f)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("real_time_defense_panel")
            .clip(RoundedCornerShape(20.dp))
            .border(
                BorderStroke(1.5.dp, chassisBorderBrush),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) DarkTitaniumCard.copy(alpha = 0.95f) else LightPlatinumCard.copy(alpha = 0.96f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabecera del Panel con Badge y Estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Baliza emisora de pulso en vivo
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .scale(goldPulseScale)
                                .clip(CircleShape)
                                .background(if (isActive) CyberGreen.copy(alpha = 0.4f) else CyberWarning.copy(alpha = 0.3f))
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isActive) CyberGreen else CyberWarning)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "PANEL DE DEFENSA EN TIEMPO REAL",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = GoldPure
                        )
                        Text(
                            text = if (isActive) "VIGILANCIA CENTINELA 24/7 ACTIVA" else "MODO DEFENSA PAUSADO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) CyberGreen else CyberWarning,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Switch de activación rápida
                Switch(
                    checked = isActive,
                    onCheckedChange = { onToggleActive() },
                    modifier = Modifier.testTag("defense_panel_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF1E1700),
                        checkedTrackColor = GoldMetallic,
                        uncheckedThumbColor = SilverMedium,
                        uncheckedTrackColor = DarkTitaniumBorder
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ============================================================
            // NÚCLEO CENTRAL CON PULSO METÁLICO MULTICAPA (ORO Y PLATA)
            // ============================================================
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clickable { onScanClick() },
                contentAlignment = Alignment.Center
            ) {
                // Anillo 1 Exterior: Pulso Plateado Platino
                Box(
                    modifier = Modifier
                        .size(155.dp)
                        .scale(silverPulseScale)
                        .alpha(silverPulseAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    PlatinumLight.copy(alpha = 0.45f),
                                    SilverMedium.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(
                            BorderStroke(1.5.dp, SilverMetallicBrush),
                            CircleShape
                        )
                )

                // Anillo 2 Medio: Pulso Dorado Imperial
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .scale(goldPulseScale)
                        .alpha(goldPulseAlpha)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GoldPure.copy(alpha = 0.50f),
                                    GoldMetallic.copy(alpha = 0.30f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(
                            BorderStroke(2.dp, GoldMetallicBrush),
                            CircleShape
                        )
                )

                // Anillo 3 Radar Orbital: Trazado giratorio con nodos satélite
                Box(
                    modifier = Modifier
                        .size(118.dp)
                        .rotate(radarRotation)
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.sweepGradient(
                                    listOf(
                                        GoldPure.copy(alpha = 0.8f),
                                        Color.Transparent,
                                        SilverMedium.copy(alpha = 0.6f),
                                        Color.Transparent,
                                        GoldMetallic.copy(alpha = 0.9f)
                                    )
                                )
                            ),
                            CircleShape
                        )
                ) {
                    // Satélite orbital 1 (Oro)
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .align(Alignment.TopCenter)
                            .clip(CircleShape)
                            .background(GoldPure)
                    )
                    // Satélite orbital 2 (Plata)
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .align(Alignment.BottomCenter)
                            .clip(CircleShape)
                            .background(PlatinumLight)
                    )
                }

                // Núcleo Blindado Central: Emblema Escudo Real
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    DarkTitaniumSurface,
                                    Color(0xFF0F1420),
                                    Color(0xFF070A10)
                                )
                            )
                        )
                        .border(
                            BorderStroke(2.dp, GoldSilverDuoBrush),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hyper_lux_shield_1791322822755),
                        contentDescription = "Emblema Centinela Real",
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                    )
                }

                // Indicador de Blindaje Porcentual sobre el núcleo
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldDeep, GoldPure, PlatinumLight, GoldMetallic)
                            )
                        )
                        .border(1.dp, PlatinumLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = "$securityScore% INTEGRIDAD",
                        color = Color(0xFF1E1700),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ============================================================
            // MATRIZ DE TELEMETRÍA EN VIVO (4 PILARES EN ORO Y PLATA)
            // ============================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pilar 1: Centinela
                DefenseStatusPill(
                    title = "Centinela",
                    value = if (isActive) "ACTIVO" else "PAUSADO",
                    isGold = true,
                    isPositive = isActive,
                    modifier = Modifier.weight(1f)
                )

                // Pilar 2: Nivel Defensivo
                DefenseStatusPill(
                    title = "Nivel",
                    value = defenseLevel.ifBlank { "Ultra" },
                    isGold = false,
                    isPositive = true,
                    modifier = Modifier.weight(1f)
                )

                // Pilar 3: Amenazas
                DefenseStatusPill(
                    title = "Amenazas",
                    value = if (threatsCount == 0) "0 AISLADAS" else "$threatsCount ALERTA",
                    isGold = threatsCount == 0,
                    isPositive = threatsCount == 0,
                    modifier = Modifier.weight(1.1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila de Características Protegidas con micro-insignias metálicas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProtectedShieldFeatureChip(label = "SS7/IMSI", isProtected = isActive)
                ProtectedShieldFeatureChip(label = "WebRTC/IP", isProtected = isActive)
                ProtectedShieldFeatureChip(label = "Localhost", isProtected = isActive)
                ProtectedShieldFeatureChip(label = "Anti-Spy", isProtected = isActive)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Botón de Escaneo y Blindaje Inmediato
            Button(
                onClick = onScanClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("defense_panel_scan_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GoldSilverDuoBrush)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shield_scan),
                            contentDescription = "Escanear",
                            tint = Color(0xFF1E1700),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "EMITIR PULSO DE AUDITORÍA Y BLINDAJE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                            color = Color(0xFF1E1700)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Chip indicador de estado en tonos Oro o Plata con borde metálico.
 */
@Composable
private fun DefenseStatusPill(
    title: String,
    value: String,
    isGold: Boolean,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isGold) GoldMetallic.copy(alpha = 0.5f) else SilverBorder
    val valueColor = if (!isPositive) CyberWarning else if (isGold) GoldPure else PlatinumLight

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isGold) TranslucentGoldLight else TranslucentSilverLight)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title.uppercase(),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = SilverMedium,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Micro-etiqueta metálica que resume un vector de ciberdefensa activo.
 */
@Composable
private fun ProtectedShieldFeatureChip(
    label: String,
    isProtected: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isProtected) TranslucentGoldVeryLight else TranslucentSilverVeryLight)
            .border(
                0.8.dp,
                if (isProtected) GoldMetallic.copy(alpha = 0.4f) else SilverBorder,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (isProtected) CyberGreen else SilverDark)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (isProtected) GoldLight else SilverDark
        )
    }
}
