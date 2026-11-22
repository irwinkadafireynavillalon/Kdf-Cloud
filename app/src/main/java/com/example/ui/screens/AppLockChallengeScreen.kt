package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HyperLuxCrestBadge
import com.example.ui.components.MetallicBadge
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@Composable
fun AppLockChallengeScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val lockState = state.appLockState

    var enteredPin by remember { mutableStateOf("") }
    var isPinError by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isPinError) {
        if (isPinError) {
            // Animate shake on PIN error
            repeat(3) {
                shakeOffset.animateTo(15f, animationSpec = tween(50, easing = FastOutLinearInEasing))
                shakeOffset.animateTo(-15f, animationSpec = tween(50, easing = FastOutLinearInEasing))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(50, easing = FastOutLinearInEasing))
            isPinError = false
        }
    }

    // Auto-launch device challenge if DEVICE mode is selected
    LaunchedEffect(key1 = Unit) {
        if (lockState.selectedLockType == "DEVICE") {
            viewModel.triggerDeviceUnlockChallenge(context) {
                onUnlocked()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030712)) // Deep space background
    ) {
        // Blason imperial background image
        Image(
            painter = painterResource(id = R.drawable.ic_hyperlux_crest),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.08f),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header / Crest Shield
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                HyperLuxCrestBadge(
                    size = 72.dp,
                    borderWidth = 2.dp,
                    isGold = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "HYPER-LUX A&O",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = GoldPure
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = CyberWarning,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BÓVEDA ULTRA BLINDADA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberWarning,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Authentication Challenge Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (lockState.selectedLockType == "DEVICE") {
                    // System Biometric / Keyguard challenge
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Biometrics",
                        tint = GoldMetallic,
                        modifier = Modifier
                            .size(72.dp)
                            .clickable {
                                viewModel.triggerDeviceUnlockChallenge(context) {
                                    onUnlocked()
                                }
                            }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Utiliza el sensor de huella dactilar o la clave de pantalla de tu dispositivo para desbloquear la suite.",
                        fontSize = 11.sp,
                        color = SilverMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.triggerDeviceUnlockChallenge(context) {
                                onUnlocked()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text("AUTENTICAR CON EL DISPOSITIVO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
                    }
                } else {
                    // Custom PIN Pad verification challenge
                    Text(
                        text = "Ingresa tu PIN de Seguridad:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SilverMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // PIN Dots indicators
                    Row(
                        modifier = Modifier
                            .offset(x = shakeOffset.value.dp)
                            .padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (i in 0..3) {
                            val isActive = enteredPin.length > i
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) GoldPure else Color.Transparent
                                    )
                                    .border(
                                        2.dp,
                                        if (isPinError) CyberRed else GoldMetallic,
                                        CircleShape
                                    )
                            )
                        }
                    }

                    // Keypad
                    val numPad = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("", "0", "back")
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        numPad.forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                row.forEach { item ->
                                    if (item.isEmpty()) {
                                        Spacer(modifier = Modifier.size(54.dp))
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(DarkTitaniumCard)
                                                .border(1.dp, SilverBorder, CircleShape)
                                                .clickable {
                                                    if (item == "back") {
                                                        if (enteredPin.isNotEmpty()) {
                                                            enteredPin = enteredPin.dropLast(1)
                                                        }
                                                    } else {
                                                        if (enteredPin.length < 4) {
                                                            enteredPin += item
                                                            if (enteredPin.length == 4) {
                                                                if (enteredPin == lockState.customPin) {
                                                                    onUnlocked()
                                                                } else {
                                                                    isPinError = true
                                                                    enteredPin = ""
                                                                    Toast.makeText(context, "PIN incorrecto. Intenta de nuevo.", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (item == "back") {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                    contentDescription = "Borrar",
                                                    tint = SilverMedium,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = item,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldPure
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

            // Bottom Selector / Alternate Fallback method
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                if (lockState.selectedLockType == "PIN") {
                    Text(
                        text = "Alternativa: Desbloqueo con Dispositivo",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        modifier = Modifier
                            .clickable {
                                viewModel.triggerDeviceUnlockChallenge(context) {
                                    onUnlocked()
                                }
                            }
                            .padding(8.dp)
                    )
                } else {
                    Text(
                        text = "Alternativa: Desbloqueo por PIN de la Suite",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                        modifier = Modifier
                            .clickable {
                                viewModel.setLockType("PIN", context)
                            }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}
