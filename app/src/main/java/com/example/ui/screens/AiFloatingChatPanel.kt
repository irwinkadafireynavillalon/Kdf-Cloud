package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HyperLuxCrestBadge
import com.example.ui.components.MetallicBadge
import com.example.ui.components.SvgIcon
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiFloatingChatPanel(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var userMessageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Activity launcher for Android Photo Picker (Zero permission media selection)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val base64 = uriToBase64(context, uri)
            if (base64 != null) {
                viewModel.attachImage(uri.toString(), base64)
                Toast.makeText(context, "Imagen adjuntada con éxito", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "No se pudo procesar la imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Scroll to bottom whenever messages list grows or is loading
    LaunchedEffect(state.chatMessages.size, state.isChatLoading) {
        if (state.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.chatMessages.size - 1)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomEnd
    ) {
        // FLOATING ACTION BUTTON (FAB) - Always visible in the bottom-right corner
        Box(
            modifier = Modifier
                .padding(bottom = 76.dp, end = 20.dp) // Sits safely above system nav bars
                .size(56.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(GoldDeep, GoldPure)
                    )
                )
                .border(2.dp, PlatinumLight, CircleShape)
                .clickable { viewModel.toggleChatOpen() }
                .testTag("floating_ai_chat_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Chat IA",
                tint = Color(0xFF1E1700),
                modifier = Modifier.size(24.dp)
            )
        }

        // CONVERSATION MODAL BOTTOM SHEET
        if (state.isChatOpen) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.toggleChatOpen() },
                containerColor = if (state.isDarkMode) DarkTitaniumSurface else LightPlatinumSurface,
                dragHandle = { BottomSheetDefaults.DragHandle(color = GoldMetallic) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    // Chat Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HyperLuxCrestBadge(size = 32.dp, isGold = true)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "ARQUITECTO IA",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = GoldPure,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    MetallicBadge(text = "SISTEMA", isGold = false)
                                }
                                Text(
                                    text = "EDICIÓN Y CONTROL DE LA SUITE",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGreen,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // Clear History / Trash Button
                        IconButton(onClick = { viewModel.clearChatHistory() }) {
                            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Limpiar", tint = SilverMedium, modifier = Modifier.size(20.dp))
                        }
                    }

                    HorizontalDivider(color = DarkTitaniumBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Gemini API Key Configurator Panel (Fulfills the user request to generate or input key)
                    var showApiKeyConfig by remember { mutableStateOf(state.userGeminiApiKey.isBlank()) }
                    var tempApiKey by remember { mutableStateOf(state.userGeminiApiKey) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .border(1.dp, GoldMetallic.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.VpnKey,
                                        contentDescription = "Key",
                                        tint = if (state.userGeminiApiKey.isBlank()) CyberWarning else CyberGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (state.userGeminiApiKey.isBlank()) "API KEY DE GEMINI NO DETECTADA" else "API KEY DE GEMINI ACTIVA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (state.userGeminiApiKey.isBlank()) CyberWarning else CyberGreen
                                    )
                                }

                                TextButton(
                                    onClick = { showApiKeyConfig = !showApiKeyConfig },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = if (showApiKeyConfig) "COLAPSAR" else "AJUSTAR KEY",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldPure
                                    )
                                }
                            }

                            if (showApiKeyConfig) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Introduce tu clave de Gemini para el SDK. Si no la tienes, puedes generarla gratis en Google AI Studio.",
                                    fontSize = 9.sp,
                                    color = SilverMedium,
                                    lineHeight = 12.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = tempApiKey,
                                        onValueChange = { tempApiKey = it },
                                        placeholder = { Text("AIzaSy...", fontSize = 10.sp, color = SilverDark) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true,
                                        textStyle = TextStyle(fontSize = 10.sp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GoldMetallic,
                                            unfocusedBorderColor = SilverBorder
                                        )
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.saveUserGeminiApiKey(tempApiKey, context)
                                            showApiKeyConfig = false
                                            Toast.makeText(context, "API Key guardada con éxito", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.height(44.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text("GUARDAR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151618)),
                                    border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open", tint = GoldGlow, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("GENERAR API KEY GRATIS EN GOOGLE AI STUDIO ↗", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GoldGlow)
                                    }
                                }
                            }
                        }
                    }

                    // Mode Hint (Shows only if API key config is closed)
                    if (!showApiKeyConfig) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(TranslucentGoldLight.copy(alpha = 0.05f))
                                .border(1.dp, GoldMetallic.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = "Tip",
                                    tint = GoldPure,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pídele que diseñe o cree componentes (ej: 'Crea una pantalla de firewall DDoS') para editarlos aquí en tiempo real.",
                                    fontSize = 9.sp,
                                    color = GoldLight,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Message List Block
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(state.chatMessages) { idx, msg ->
                                MessageBubble(
                                    msg = msg,
                                    index = idx,
                                    viewModel = viewModel,
                                    isDark = state.isDarkMode
                                )
                            }

                            if (state.isChatLoading) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 40.dp)
                                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                                            .background(DarkTitaniumCard)
                                            .border(1.dp, GoldMetallic.copy(alpha = 0.4f), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                                            .padding(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(12.dp), color = GoldPure, strokeWidth = 1.5.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Sincronizando controles del sistema...", fontSize = 10.sp, color = GoldLight)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DarkTitaniumBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Attached Image Preview Thumbnail Box (If user selected an image to explain better)
                    if (state.attachedImageUri != null) {
                        val imageBitmap = rememberUriPainterOrBitmap(state.attachedImageUri, context)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, GoldMetallic, RoundedCornerShape(8.dp))
                            ) {
                                if (imageBitmap != null) {
                                    Image(
                                        bitmap = imageBitmap,
                                        contentDescription = "Attached image preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize().background(Color.DarkGray),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("JPG", fontSize = 10.sp, color = PlatinumLight)
                                    }
                                }

                                // Delete/Remove attached image button
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .clickable { viewModel.detachImage() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column {
                                Text("Imagen adjuntada", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldPure)
                                Text("Gemini procesará esta imagen multimodalmente junto con tu texto.", fontSize = 8.sp, color = SilverMedium)
                            }
                        }
                    }

                    // Input Send Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Button to attach images (multimodal!)
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (state.isDarkMode) DarkTitaniumCard else LightPlatinumCard)
                                .border(1.dp, GoldMetallic, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Adjuntar Imagen",
                                tint = GoldPure,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        OutlinedTextField(
                            value = userMessageText,
                            onValueChange = { userMessageText = it },
                            placeholder = { Text("Pregunta algo o diseña componentes con IA...", fontSize = 11.sp, color = SilverDark) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldMetallic,
                                unfocusedBorderColor = SilverBorder
                            )
                        )

                        Button(
                            onClick = {
                                if (userMessageText.isNotBlank()) {
                                    viewModel.sendChatMessage(userMessageText, context)
                                    userMessageText = ""
                                }
                            },
                            enabled = userMessageText.isNotBlank() && !state.isChatLoading,
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color(0xFF1E1700), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    msg: com.example.model.ChatMessage,
    index: Int,
    viewModel: SecurityViewModel,
    isDark: Boolean
) {
    val context = LocalContext.current
    var isEditingCode by remember { mutableStateOf(false) }
    var editedCodeState by remember(msg.generatedCode) { mutableStateOf(msg.generatedCode ?: "") }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .padding(
                    start = if (msg.isUser) 40.dp else 0.dp,
                    end = if (msg.isUser) 0.dp else 40.dp
                ),
            horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
        ) {
            // Text Bubble
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (msg.isUser) 12.dp else 0.dp,
                            bottomEnd = if (msg.isUser) 0.dp else 12.dp
                        )
                    )
                    .background(
                        if (msg.isUser) {
                            if (isDark) DarkTitaniumCard else LightPlatinumCard
                        } else {
                            TranslucentGoldLight
                        }
                    )
                    .border(
                        1.dp,
                        if (msg.isUser) SilverBorder else GoldMetallic,
                        RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (msg.isUser) 12.dp else 0.dp,
                            bottomEnd = if (msg.isUser) 0.dp else 12.dp
                        )
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = msg.text,
                    fontSize = 11.sp,
                    color = if (msg.isUser) {
                        if (isDark) PlatinumLight else Color.Black
                    } else {
                        GoldLight
                    },
                    lineHeight = 15.sp
                )
            }

            // Code Generation / Dynamic Editing Panel
            if (msg.generatedCode != null) {
                Spacer(modifier = Modifier.height(6.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .border(
                            1.dp, 
                            if (msg.theme == "silver") SilverBorder else GoldMetallic, 
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F22)), // IDE Darcula background
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        // Header info
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = msg.screenTitle ?: "CÓDIGO GENERADO",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (msg.theme == "silver") SilverMedium else GoldPure
                                )
                                Text(
                                    text = msg.screenSubtitle ?: "Pantalla dinámica de ciberseguridad",
                                    fontSize = 8.sp,
                                    color = SilverMedium
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (msg.theme == "cyber") CyberGreen.copy(alpha = 0.2f) else GoldMetallic.copy(alpha = 0.1f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "JETPACK COMPOSE",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (msg.theme == "cyber") CyberGreen else GoldGlow
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Code Editor or Code View Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF151618))
                                .border(1.dp, Color(0xFF393B40), RoundedCornerShape(6.dp))
                        ) {
                            if (isEditingCode) {
                                BasicTextField(
                                    value = editedCodeState,
                                    onValueChange = { editedCodeState = it },
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.5.sp,
                                        color = Color(0xFFA9B7C6)
                                    ),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                        .verticalScroll(rememberScrollState())
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = highlightKotlinSyntax(editedCodeState),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.5.sp,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isEditingCode) {
                                Button(
                                    onClick = {
                                        viewModel.updateChatMessageCode(index, editedCodeState)
                                        isEditingCode = false
                                        Toast.makeText(context, "Código actualizado en el historial", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = "Guardar", tint = Color.Black, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("GUARDAR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                }

                                Button(
                                    onClick = {
                                        editedCodeState = msg.generatedCode ?: ""
                                        isEditingCode = false
                                    },
                                    modifier = Modifier.weight(0.8f).height(32.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF393B40)),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("CANCELAR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PlatinumLight)
                                }
                            } else {
                                Button(
                                    onClick = { isEditingCode = true },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2D30)),
                                    border = BorderStroke(1.dp, SilverBorder),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar", tint = SilverMedium, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("EDITAR CÓDIGO", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SilverMedium)
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.applyChatGeneratedCode(
                                            editedCodeState,
                                            msg.screenTitle,
                                            msg.screenSubtitle,
                                            msg.theme,
                                            msg.uiElementsJson
                                        )
                                        viewModel.setTab(5)
                                        viewModel.setOptimizerTab(1)
                                        Toast.makeText(context, "Compilando código dinámico en el emulador...", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1.2f).height(32.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Probar", tint = Color(0xFF1E1700), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("PROBAR EN EMULADOR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper to convert URI to Base64 in standard Android natively without external library
fun uriToBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes()
        inputStream?.close()
        if (bytes != null) {
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }
}

// Zero-dependency native bitmap loader for local Uris
@Composable
fun rememberUriPainterOrBitmap(uriStr: String?, context: Context): ImageBitmap? {
    if (uriStr == null) return null
    return remember(uriStr) {
        try {
            val uri = Uri.parse(uriStr)
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            bitmap?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }
}
