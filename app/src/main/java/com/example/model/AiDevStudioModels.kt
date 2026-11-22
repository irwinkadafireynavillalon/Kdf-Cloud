package com.example.model

data class StudioConfig(
    val selectedModel: String = "gemini-3.5-flash",
    val temperature: Float = 0.5f,
    val systemInstruction: String = "Eres el Diseñador UI & Programador Android experto de Google AI Studio y Android Studio. Crea layouts elegantes en Jetpack Compose con colores oro, plata y gris oscuro."
)

data class StudioFile(
    val name: String,
    val path: String,
    val content: String,
    val isKotlin: Boolean = true
)

data class DynamicUiElement(
    val id: String,
    val type: String, // "text", "button", "progress", "card", "row", "spacer", "icon", "switch"
    val text: String = "",
    val description: String = "",
    val color: String = "gold", // "gold", "silver", "cyber_green", "cyber_red", "cyber_warning", "dark"
    val icon: String = "shield", // "shield", "cpu", "bug", "key", "fire", "check", "star", "settings"
    val progress: Float = 0f, // 0.0 to 1.0 for progress element
    val isInteractive: Boolean = false,
    val interactionType: String = "" // "counter", "scan", "toggle"
)

data class StudioCompilationResult(
    val code: String,
    val screenTitle: String = "Vista Dinámica",
    val screenSubtitle: String = "Compilado por IA",
    val theme: String = "gold",
    val uiElements: List<DynamicUiElement> = emptyList()
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val generatedCode: String? = null,
    val screenTitle: String? = null,
    val screenSubtitle: String? = null,
    val theme: String? = null,
    val uiElementsJson: String? = null
)

data class DevStudioState(
    val config: StudioConfig = StudioConfig(),
    val prompt: String = "",
    val isCompiling: Boolean = false,
    val compilerLogs: List<String> = listOf("Android Studio ready. Click Compile in AI Studio to design components!"),
    val projectFiles: List<StudioFile> = listOf(
        StudioFile(
            name = "DynamicPreviewScreen.kt",
            path = "app/src/main/java/com/example/ui/screens/DynamicPreviewScreen.kt",
            content = """
                package com.example.ui.screens

                import androidx.compose.foundation.layout.*
                import androidx.compose.material3.*
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Alignment
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.unit.dp
                import com.example.ui.theme.*

                @Composable
                fun DynamicPreviewScreen() {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "¡Bienvenido a AI Dev Studio!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPure
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Escribe una instrucción en AI Studio y compílala para ver el diseño interactivo en el emulador y el código fuente en Android Studio.",
                            color = SilverMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            """.trimIndent()
        ),
        StudioFile(
            name = "colors.xml",
            path = "app/src/main/res/values/colors.xml",
            content = """
                <?xml version="1.0" encoding="utf-8"?>
                <resources>
                    <color name="gold_pure">#FFD700</color>
                    <color name="gold_metallic">#D4AF37</color>
                    <color name="silver_medium">#8A95A5</color>
                    <color name="titanium_dark">#1A1D20</color>
                </resources>
            """.trimIndent(),
            isKotlin = false
        ),
        StudioFile(
            name = "build.gradle.kts",
            path = "app/build.gradle.kts",
            content = """
                plugins {
                    alias(libs.plugins.android.application)
                    alias(libs.plugins.kotlin.compose)
                }

                android {
                    namespace = "com.example"
                    compileSdk = 36
                    
                    defaultConfig {
                        applicationId = "com.aistudio.hyperlux"
                        minSdk = 24
                        targetSdk = 36
                    }
                }
            """.trimIndent(),
            isKotlin = false
        )
    ),
    val activeFileName: String = "DynamicPreviewScreen.kt",
    val compiledResult: StudioCompilationResult? = null,
    val isAiStudioMode: Boolean = true, // true: AI Studio Mode, false: Android Studio Mode
    val terminalExpanded: Boolean = true,
    // Emulator state
    val emulatorCounter: Int = 0,
    val emulatorScanActive: Boolean = false,
    val emulatorScanProgress: Float = 0f,
    val emulatorSwitchState: Boolean = false,
    val emulatorSuccessMessage: String? = null
)
