package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DynamicUiElement
import com.example.model.StudioConfig
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityUiState
import com.example.viewmodel.SecurityViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDeveloperStudioScreen(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val studioState = state.devStudioState
    val clipboardManager = LocalClipboardManager.current

    var selectedInnerTab by remember { mutableIntStateOf(0) } // 0: AI Studio, 1: Android Studio

    Column(modifier = modifier.fillMaxSize()) {
        // Mode Selector: AI Studio vs Android Studio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedInnerTab = 0 },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedInnerTab == 0) GoldMetallic else DarkTitaniumCard
                ),
                border = BorderStroke(1.dp, if (selectedInnerTab == 0) GoldPure else SilverBorder)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Studio",
                        tint = if (selectedInnerTab == 0) Color(0xFF1E1700) else GoldPure,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Google AI Studio",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedInnerTab == 0) Color(0xFF1E1700) else GoldLight
                    )
                }
            }

            Button(
                onClick = { selectedInnerTab = 1 },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedInnerTab == 1) SilverMedium else DarkTitaniumCard
                ),
                border = BorderStroke(1.dp, if (selectedInnerTab == 1) SilverMedium else SilverBorder)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Android Studio",
                        tint = if (selectedInnerTab == 1) Color(0xFF1E1700) else SilverMedium,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Android Studio IDE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedInnerTab == 1) Color(0xFF1E1700) else SilverMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Work Area Split: Panel Left (AI / IDE) + Panel Right (Live Smartphone Emulator)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Panel Left depending on selected tab
            if (selectedInnerTab == 0) {
                // GOOGLE AI STUDIO PANEL
                AiStudioConfigPanel(
                    state = state,
                    viewModel = viewModel,
                    context = context
                )
            } else {
                // ANDROID STUDIO IDE PANEL
                AndroidStudioIdePanel(
                    state = state,
                    viewModel = viewModel,
                    clipboardManager = clipboardManager,
                    context = context
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // LIVE SMARTPHONE EMULATOR PREVIEW (Renders compiled layout dynamically)
            SmartphoneEmulatorPreview(
                state = state,
                viewModel = viewModel,
                context = context
            )
        }
    }
}

@Composable
fun AiStudioConfigPanel(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    context: Context
) {
    val studioState = state.devStudioState
    var systemInstruction by remember { mutableStateOf(studioState.config.systemInstruction) }
    var selectedModel by remember { mutableStateOf(studioState.config.selectedModel) }
    var temperature by remember { mutableFloatStateOf(studioState.config.temperature) }
    var expandedModelMenu by remember { mutableStateOf(false) }

    MetallicCard(
        isDark = state.isDarkMode,
        borderColor = GoldMetallic
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "Parámetros",
                tint = GoldPure,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Parámetros de Google AI Studio",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // System Instruction Tuner
        Text(
            text = "System Instruction (Rol del Modelo):",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = SilverMedium
        )
        OutlinedTextField(
            value = systemInstruction,
            onValueChange = {
                systemInstruction = it
                viewModel.updateStudioConfig(StudioConfig(selectedModel, temperature, it))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            textStyle = TextStyle(fontSize = 10.sp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldMetallic,
                unfocusedBorderColor = DarkTitaniumBorder
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Model Selector Dropdown
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Modelo Gemini:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SilverMedium
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkTitaniumCard)
                        .border(1.dp, SilverBorder, RoundedCornerShape(8.dp))
                        .clickable { expandedModelMenu = true }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedModel,
                            fontSize = 10.sp,
                            color = PlatinumLight,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown",
                            tint = SilverMedium,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = expandedModelMenu,
                        onDismissRequest = { expandedModelMenu = false },
                        modifier = Modifier.background(DarkTitaniumCard)
                    ) {
                        listOf(
                            "gemini-3.5-flash",
                            "gemini-3.1-pro-preview"
                        ).forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model, color = PlatinumLight, fontSize = 11.sp) },
                                onClick = {
                                    selectedModel = model
                                    viewModel.updateStudioConfig(StudioConfig(model, temperature, systemInstruction))
                                    expandedModelMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Temperature Slider
            Column(modifier = Modifier.weight(1.2f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Temperatura (Creatividad):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SilverMedium)
                    Text(text = String.format("%.1f", temperature), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldGlow)
                }
                Slider(
                    value = temperature,
                    onValueChange = {
                        temperature = it
                        viewModel.updateStudioConfig(StudioConfig(selectedModel, it, systemInstruction))
                    },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldPure,
                        activeTrackColor = GoldMetallic,
                        inactiveTrackColor = DarkTitaniumBorder
                    ),
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Interactive Prompt Builder & Compiler
    MetallicCard(
        isDark = state.isDarkMode,
        borderColor = GoldMetallic
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Asistente",
                tint = GoldPure,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ingeniería de Prompts & Compilador",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPure
            )
        }

        Text(
            text = "Escribe una instrucción para diseñar o modificar el comportamiento de un componente o pantalla metálica de ciberseguridad en tiempo real:",
            fontSize = 10.sp,
            color = SilverMedium,
            lineHeight = 14.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Quick templates
        Text(
            text = "Plantillas Rápidas:",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = SilverDark
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                "Bóveda dactilar biométrica",
                "Filtro de red DDoS",
                "Ahorro de batería extrema"
            ).forEach { template ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TranslucentGoldLight)
                        .border(1.dp, GoldMetallic, RoundedCornerShape(6.dp))
                        .clickable { viewModel.setStudioPrompt(template) }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(text = template, fontSize = 9.sp, color = GoldLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = studioState.prompt,
            onValueChange = { viewModel.setStudioPrompt(it) },
            placeholder = { Text("Ej. Diseña un panel de telemetría de amenazas con una barra circular de progreso y un botón de blindaje...", fontSize = 11.sp, color = SilverDark) },
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldMetallic,
                unfocusedBorderColor = SilverBorder
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.compileStudioLayout(context) },
            enabled = !studioState.isCompiling && studioState.prompt.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("ai_studio_compile_button"),
            colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (studioState.isCompiling) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF1E1700), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("COMPILANDO LAYOUT CON IA...", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
            } else {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Compile", tint = Color(0xFF1E1700), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("COMPILAR Y PREVISUALIZAR EN EMULADOR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1700))
            }
        }
    }
}

@Composable
fun AndroidStudioIdePanel(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: Context
) {
    val studioState = state.devStudioState

    // Android Studio Layout Mockup
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1E1F22)) // IntelliJ Dark Theme Color
            .border(1.dp, Color(0xFF43454A), RoundedCornerShape(10.dp))
    ) {
        // IDE Header Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2B2D30))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFED6A5E)))
                Spacer(modifier = Modifier.width(4.dp))
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFF4BF4F)))
                Spacer(modifier = Modifier.width(4.dp))
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF61C554)))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Android Studio Iguana | HyperLux - ${studioState.activeFileName}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = Color(0xFF9195A3)
                )
            }

            IconButton(
                onClick = {
                    val activeFile = studioState.projectFiles.find { it.name == studioState.activeFileName }
                    if (activeFile != null) {
                        clipboardManager.setText(AnnotatedString(activeFile.content))
                        Toast.makeText(context, "Código copiado al portapapeles", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = SilverMedium, modifier = Modifier.size(14.dp))
            }
            HorizontalDivider(color = Color(0xFF43454A), thickness = 1.dp)
        }
        }

        // Project File Tree + Code Editor Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            // Project View Left Sidebar
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .background(Color(0xFF1E1F22))
                    .padding(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(2.dp)) {
                    Icon(imageVector = Icons.Default.FolderOpen, contentDescription = "Project", tint = GoldPure, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Project files:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDFE1E5))
                }

                Spacer(modifier = Modifier.height(4.dp))

                studioState.projectFiles.forEach { file ->
                    val isActive = file.name == studioState.activeFileName
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isActive) Color(0xFF2D2F33) else Color.Transparent)
                            .clickable { viewModel.setStudioActiveFile(file.name) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (file.isKotlin) Icons.Default.Code else Icons.Default.Description,
                                contentDescription = "File Type",
                                tint = if (isActive) GoldMetallic else SilverMedium,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = file.name,
                                fontSize = 9.sp,
                                color = if (isActive) GoldPure else Color(0xFF9195A3),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            VerticalDivider(color = Color(0xFF393B40), thickness = 1.dp)

            // Code Editor Middle Block
            val activeFile = studioState.projectFiles.find { it.name == studioState.activeFileName }
            val codeContent = activeFile?.content ?: "/* No file open */"

            Column(
                modifier = Modifier
                    .weight(2.5f)
                    .fillMaxHeight()
                    .background(Color(0xFF1E1F22))
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Text(
                    text = highlightKotlinSyntax(codeContent),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    color = Color(0xFFA9B7C6) // Standard Darcula code font color
                )
            }
        }

        // Collapsible Terminal Console at Bottom of IDE
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E1F22))
        ) {
            HorizontalDivider(color = Color(0xFF393B40), thickness = 1.dp)
            // Console Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2D30))
                    .clickable { viewModel.toggleTerminalExpansion() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Terminal, contentDescription = "Terminal", tint = CyberGreen, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Build Output & Emulator Console Logs", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFFDFE1E5))
                }

                Icon(
                    imageVector = if (studioState.terminalExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = "Expand",
                    tint = SilverMedium,
                    modifier = Modifier.size(14.dp)
                )
            }

            if (studioState.terminalExpanded) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .background(Color(0xFF1E1F22))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(studioState.compilerLogs) { log ->
                        val color = when {
                            log.startsWith("[SUCCESS]") -> CyberGreen
                            log.startsWith("[ERROR]") -> CyberRed
                            log.startsWith("[EMULATOR_EVENT]") -> GoldLight
                            else -> Color(0xFFA9B7C6)
                        }
                        Text(
                            text = log,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            color = color
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartphoneEmulatorPreview(
    state: SecurityUiState,
    viewModel: SecurityViewModel,
    context: Context
) {
    val studioState = state.devStudioState
    val compiled = studioState.compiledResult

    // Dismiss dynamic emulator messages
    LaunchedEffect(studioState.emulatorSuccessMessage) {
        if (studioState.emulatorSuccessMessage != null) {
            delay(3500)
            viewModel.clearEmulatorMessage()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AI Studio Virtual Emulator Preview",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPure,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // SPH CHASSIS - Highly detailed custom smartphone border (metallic oro)
        Box(
            modifier = Modifier
                .width(280.dp)
                .wrapContentHeight()
                .shadow(16.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF0F172A))
                .border(4.dp, GoldMetallic, RoundedCornerShape(32.dp))
                .padding(8.dp)
        ) {
            // INNER SCREEN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF020617)) // AMOLED absolute black
                    .padding(14.dp)
            ) {
                // PHONE TOP STATUS BAR (Clock, Battery, Notch)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("17:30", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    
                    // Simulated camera notch
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                            .background(Color.Black)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Wifi, contentDescription = "WiFi", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("100%", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // SCREEN BODY RENDER
                if (compiled == null) {
                    // Placeholder Screen
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.PhoneAndroid, contentDescription = "Device", tint = SilverDark, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "EMULADOR VACÍO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = SilverMedium,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Presiona compilar para cargar la interfaz simulada aquí.",
                            fontSize = 9.sp,
                            color = SilverDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    // REAL DYNAMIC RENDER OF THE CHOSEN INTERFACE
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Header compiled title
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = compiled.screenTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (compiled.theme == "silver") PlatinumLight else GoldPure
                                )
                                Text(
                                    text = compiled.screenSubtitle,
                                    fontSize = 9.sp,
                                    color = SilverDark
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (compiled.theme == "cyber") CyberGreen.copy(alpha = 0.2f) else GoldMetallic.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "IA",
                                    tint = if (compiled.theme == "cyber") CyberGreen else GoldPure,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Success Floating Notification inside Emulator
                        AnimatedVisibility(
                            visible = studioState.emulatorSuccessMessage != null,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberGreen.copy(alpha = 0.2f))
                                    .border(1.dp, CyberGreen, RoundedCornerShape(6.dp))
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = studioState.emulatorSuccessMessage ?: "",
                                    color = CyberGreen,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Elements Renderer Loop
                        compiled.uiElements.forEach { element ->
                            Spacer(modifier = Modifier.height(6.dp))
                            RenderEmulatorElement(
                                element = element,
                                studioState = studioState,
                                viewModel = viewModel,
                                context = context
                            )
                        }
                    }
                }
            }
        }

        if (compiled != null) {
            Spacer(modifier = Modifier.height(10.dp))

            // Action button to ACTUALLY LINK the compiled screen with the real app state!
            Button(
                onClick = { viewModel.applyEmulatorChangesToApp(context) },
                modifier = Modifier
                    .width(260.dp)
                    .height(36.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldDeep),
                border = BorderStroke(1.dp, GoldMetallic)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Apply", tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("APLICAR CAMBIOS REALES A LA APP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun RenderEmulatorElement(
    element: DynamicUiElement,
    studioState: com.example.model.DevStudioState,
    viewModel: SecurityViewModel,
    context: Context
) {
    val elementColor = when (element.color) {
        "gold" -> GoldMetallic
        "silver" -> SilverMedium
        "cyber_green" -> CyberGreen
        "cyber_red" -> CyberRed
        "cyber_warning" -> CyberWarning
        else -> DarkTitaniumBorder
    }

    val iconVector = when (element.icon) {
        "shield" -> Icons.Default.Security
        "cpu" -> Icons.Default.Memory
        "bug" -> Icons.Default.BugReport
        "key" -> Icons.Default.Key
        "fire" -> Icons.Default.Whatshot
        "check" -> Icons.Default.CheckCircle
        "settings" -> Icons.Default.Settings
        else -> Icons.Default.Star
    }

    when (element.type) {
        "text" -> {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp)) {
                Text(text = element.text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = elementColor)
                if (element.description.isNotBlank()) {
                    Text(text = element.description, fontSize = 8.5.sp, color = SilverMedium, lineHeight = 11.sp)
                }
            }
        }

        "card" -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E293B).copy(alpha = 0.5f))
                    .border(1.dp, elementColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = iconVector, contentDescription = "Icon", tint = elementColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = element.text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        if (element.description.isNotBlank()) {
                            Text(text = element.description, fontSize = 8.sp, color = SilverMedium, lineHeight = 10.sp)
                        }
                    }
                }
            }
        }

        "button" -> {
            val isScanning = element.interactionType == "scan" && studioState.emulatorScanActive
            Button(
                onClick = { viewModel.handleEmulatorInteraction(element, context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isScanning) Color.DarkGray else elementColor
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ESCANEO ACTIVO... ${(studioState.emulatorScanProgress * 100).toInt()}%", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = iconVector, contentDescription = "Icon", tint = if (elementColor == GoldMetallic) Color.Black else Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        val labelText = if (element.interactionType == "counter" && studioState.emulatorCounter > 0) {
                            "${element.text} (${studioState.emulatorCounter})"
                        } else {
                            element.text
                        }
                        Text(text = labelText, fontSize = 9.sp, color = if (elementColor == GoldMetallic) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        "progress" -> {
            val progressVal = if (element.interactionType == "scan" && studioState.emulatorScanActive) {
                studioState.emulatorScanProgress
            } else {
                element.progress
            }

            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = element.text, fontSize = 9.sp, color = Color.White)
                    Text(text = "${(progressVal * 100).toInt()}%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = elementColor)
                }
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { progressVal },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = elementColor,
                    trackColor = Color(0xFF1E293B)
                )
            }
        }

        "icon" -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = iconVector, contentDescription = "Icon", tint = elementColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(text = element.text, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    if (element.description.isNotBlank()) {
                        Text(text = element.description, fontSize = 8.sp, color = SilverMedium)
                    }
                }
            }
        }

        "switch" -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = iconVector, contentDescription = "Icon", tint = elementColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = element.text, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        if (element.description.isNotBlank()) {
                            Text(text = element.description, fontSize = 8.sp, color = SilverMedium)
                        }
                    }
                }

                Switch(
                    checked = studioState.emulatorSwitchState,
                    onCheckedChange = { viewModel.handleEmulatorInteraction(element, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = elementColor
                    )
                )
            }
        }
    }
}

// Simple Kotlin syntax highlighter helper returning an AnnotatedString
fun highlightKotlinSyntax(code: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var index = 0

    val keywords = listOf(
        "package", "import", "class", "fun", "val", "var", "return", "if", "else", "for", "while",
        "private", "public", "internal", "data", "object", "interface", "enum", "modifier", "style", "color"
    )

    val lines = code.split("\n")
    for (i in lines.indices) {
        val line = lines[i]
        val words = line.split(Regex("(?<=\\b)|(?=\\b)|(?<=\\W)|(?=\\W)"))
        for (word in words) {
            when {
                keywords.contains(word.trim()) -> {
                    builder.pushStyle(SpanStyle(color = Color(0xFFCC7832), fontWeight = FontWeight.Bold))
                    builder.append(word)
                    builder.pop()
                }
                word.startsWith("//") || word.startsWith("/*") -> {
                    builder.pushStyle(SpanStyle(color = Color(0xFF808080)))
                    builder.append(word)
                    builder.pop()
                }
                word.startsWith("\"") -> {
                    builder.pushStyle(SpanStyle(color = Color(0xFF6A8759)))
                    builder.append(word)
                    builder.pop()
                }
                word.trim().toLongOrNull() != null || word.trim().toFloatOrNull() != null -> {
                    builder.pushStyle(SpanStyle(color = Color(0xFF6897BB)))
                    builder.append(word)
                    builder.pop()
                }
                word.startsWith("@") -> {
                    builder.pushStyle(SpanStyle(color = Color(0xFFBBB529)))
                    builder.append(word)
                    builder.pop()
                }
                else -> {
                    builder.append(word)
                }
            }
        }
        if (i < lines.size - 1) {
            builder.append("\n")
        }
    }

    return builder.toAnnotatedString()
}
