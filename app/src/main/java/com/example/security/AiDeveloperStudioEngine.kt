package com.example.security

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.model.DynamicUiElement
import com.example.model.StudioCompilationResult
import com.example.model.StudioConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiDeveloperStudioEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    suspend fun compileLayout(
        prompt: String,
        config: StudioConfig,
        context: Context,
        userApiKey: String? = null
    ): StudioCompilationResult = withContext(Dispatchers.IO) {
        val apiKey = if (!userApiKey.isNullOrBlank()) {
            userApiKey
        } else {
            try {
                BuildConfig.GEMINI_API_KEY
            } catch (e: Exception) {
                ""
            }
        }

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val fullSystemPrompt = """
                    ${config.systemInstruction}
                    
                    Tu objetivo es diseñar una pantalla o componente de ciberseguridad, privacidad u optimización para Android según las instrucciones del usuario.
                    
                    Debes retornar un objeto JSON estrictamente formateado con el siguiente esquema:
                    {
                      "code": "Código Kotlin Jetpack Compose completo y real, con importaciones simuladas, con diseño elegante y colores oro, plata, gris titanio oscuro y CyberGreen. Utiliza variables del sistema.",
                      "screenTitle": "Título de la Pantalla Diseñada (Ej. Bóveda Biométrica)",
                      "screenSubtitle": "Explicación breve de la pantalla diseñada por IA",
                      "theme": "gold" | "silver" | "dark" | "cyber",
                      "uiElements": [
                        {
                          "id": "identificador_unico_slug",
                          "type": "text" | "card" | "button" | "progress" | "icon" | "switch",
                          "text": "Texto principal del elemento o título del card",
                          "description": "Descripción secundaria o detalles (usado en cards y textos)",
                          "color": "gold" | "silver" | "cyber_green" | "cyber_red" | "cyber_warning" | "dark",
                          "icon": "shield" | "cpu" | "bug" | "key" | "fire" | "check" | "star" | "settings",
                          "progress": número float de 0.0 a 1.0 (solo si type es progress),
                          "isInteractive": true | false,
                          "interactionType": "counter" | "scan" | "toggle"
                        }
                      ]
                    }
                    
                    REGLAS CRÍTICAS:
                    1. NO agregues explicaciones fuera del JSON. La respuesta debe ser puramente JSON.
                    2. Los elementos de uiElements representan widgets visuales que el emulador renderizará interactivamente. Agrega al menos 3 o 4 elementos vistosos para que la pantalla parezca un panel completo.
                    3. Al menos un elemento interactivo de tipo button con interactionType 'scan' o 'counter' es muy recomendado.
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    val contentsArray = JSONArray().apply {
                        val contentObj = JSONObject().apply {
                            val partsArray = JSONArray().apply {
                                put(JSONObject().put("text", "El usuario solicita diseñar: $prompt"))
                            }
                            put("parts", partsArray)
                        }
                        put(contentObj)
                    }
                    put("contents", contentsArray)

                    val systemInstructionObj = JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", fullSystemPrompt))
                        })
                    }
                    put("systemInstruction", systemInstructionObj)

                    val generationConfig = JSONObject().apply {
                        put("temperature", config.temperature.toDouble())
                        put("responseMimeType", "application/json")
                    }
                    put("generationConfig", generationConfig)
                }

                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/${config.selectedModel}:generateContent?key=$apiKey"
                val body = requestJson.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(endpoint)
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: ""

                if (response.isSuccessful && responseString.isNotBlank()) {
                    val root = JSONObject(responseString)
                    val textContent = root.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")

                    val parsed = JSONObject(textContent)
                    val code = parsed.optString("code", "/* Error al compilar código de interfaz */")
                    val screenTitle = parsed.optString("screenTitle", "Compilación de IA")
                    val screenSubtitle = parsed.optString("screenSubtitle", "Generación interactiva")
                    val theme = parsed.optString("theme", "gold")

                    val uiElementsList = mutableListOf<DynamicUiElement>()
                    if (parsed.has("uiElements")) {
                        val elementsArr = parsed.getJSONArray("uiElements")
                        for (i in 0 until elementsArr.length()) {
                            val elObj = elementsArr.getJSONObject(i)
                            uiElementsList.add(
                                DynamicUiElement(
                                    id = elObj.optString("id", "el_$i"),
                                    type = elObj.optString("type", "text"),
                                    text = elObj.optString("text", elObj.optString("title", "")),
                                    description = elObj.optString("description", ""),
                                    color = elObj.optString("color", "gold"),
                                    icon = elObj.optString("icon", "shield"),
                                    progress = elObj.optDouble("progress", 0.0).toFloat(),
                                    isInteractive = elObj.optBoolean("isInteractive", false),
                                    interactionType = elObj.optString("interactionType", "")
                                )
                            )
                        }
                    }

                    return@withContext StudioCompilationResult(
                        code = code,
                        screenTitle = screenTitle,
                        screenSubtitle = screenSubtitle,
                        theme = theme,
                        uiElements = uiElementsList
                    )
                } else {
                    Log.w("AiDeveloperStudio", "API failed with code ${response.code}, falling back to heuristics")
                }
            } catch (e: Exception) {
                Log.e("AiDeveloperStudio", "Error in compileLayout: ${e.message}")
            }
        }

        // Falling back to Local Intelligent Heuristics if API offline or placeholder
        compileHeuristically(prompt)
    }

    private fun compileHeuristically(prompt: String): StudioCompilationResult {
        val lower = prompt.lowercase()
        return when {
            lower.contains("biometr") || lower.contains("huella") || lower.contains("facial") || lower.contains("fingerprint") -> {
                StudioCompilationResult(
                    code = """
                        package com.example.ui.screens
                        
                        import androidx.compose.foundation.layout.*
                        import androidx.compose.foundation.shape.RoundedCornerShape
                        import androidx.compose.material3.*
                        import androidx.compose.runtime.*
                        import androidx.compose.ui.Alignment
                        import androidx.compose.ui.Modifier
                        import androidx.compose.ui.unit.dp
                        import com.example.ui.theme.*
                        
                        @Composable
                        fun BiometricVaultScreen() {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Bóveda de Seguridad Biométrica", style = MaterialTheme.typography.titleMedium, color = GoldPure)
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "Sensor",
                                    tint = GoldMetallic,
                                    modifier = Modifier.size(80.dp)
                                )
                                
                                Text("Coloque su huella dactilar para desbloquear la partición encriptada de la suite.", color = SilverMedium)
                                
                                Button(
                                    onClick = { /* Escaneo Heurístico */ },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldMetallic)
                                ) {
                                    Text("Iniciar Reconocimiento")
                                }
                            }
                        }
                    """.trimIndent(),
                    screenTitle = "Bóveda Biométrica Imperial",
                    screenSubtitle = "Seguridad dactilar de grado militar",
                    theme = "gold",
                    uiElements = listOf(
                        DynamicUiElement("bio_title", "text", "Control Acceso Biométrico", "Autenticación activa de firmas de huellas dactilares.", "gold"),
                        DynamicUiElement("bio_icon", "icon", "Estatus del Lector", "Esperando detección de dedo...", "silver", "key"),
                        DynamicUiElement("bio_progress", "progress", "Calibrando Sensor Óptico", "", "cyber_green", progress = 0.45f),
                        DynamicUiElement("bio_btn", "button", "Escanear Huella Dactilar", "Presiona para simular lectura biométrica", "gold", "shield", isInteractive = true, interactionType = "scan")
                    )
                )
            }
            lower.contains("wifi") || lower.contains("red") || lower.contains("port") || lower.contains("puerto") || lower.contains("tráfic") -> {
                StudioCompilationResult(
                    code = """
                        package com.example.ui.screens
                        
                        import androidx.compose.foundation.layout.*
                        import androidx.compose.material3.*
                        import androidx.compose.runtime.*
                        import androidx.compose.ui.Modifier
                        import androidx.compose.ui.unit.dp
                        import com.example.ui.theme.*
                        
                        @Composable
                        fun NetworkSnoopDetector() {
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Text("Monitor de Tráfico de Red & Puertos", color = PlatinumLight)
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(colors = CardDefaults.cardColors(containerColor = DarkTitaniumCard)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Puerto 8080 local en escucha proactiva", color = CyberGreen)
                                        Text("Puerto 5555 bloqueado remotamente", color = CyberRed)
                                    }
                                }
                            }
                        }
                    """.trimIndent(),
                    screenTitle = "Detector de Tráfico local",
                    screenSubtitle = "Monitoreo e intercepción activa de sockets",
                    theme = "cyber",
                    uiElements = listOf(
                        DynamicUiElement("net_title", "text", "Estado de Puertos de Red", "Monitoreando el tráfico localhost y mDNS.", "cyber_green"),
                        DynamicUiElement("net_port_8080", "card", "Puerto :8080 (Vigilado)", "Servidor local seguro. Sin fugas de cookies.", "cyber_green", "shield"),
                        DynamicUiElement("net_port_5555", "card", "Puerto :5555 (Alerta ADB)", "Se aisló solicitud de terminal entrante.", "cyber_red", "bug"),
                        DynamicUiElement("net_switch", "switch", "Filtro DDoS Anti-Sondeos", "Tasa de solicitudes limitada", "cyber_green", "settings", isInteractive = true, interactionType = "toggle")
                    )
                )
            }
            lower.contains("bater") || lower.contains("energ") || lower.contains("consumo") || lower.contains("saving") -> {
                StudioCompilationResult(
                    code = """
                        package com.example.ui.screens
                        
                        import androidx.compose.foundation.layout.*
                        import androidx.compose.material3.*
                        import androidx.compose.runtime.Composable
                        import androidx.compose.ui.unit.dp
                        
                        @Composable
                        fun SmartBatterySaver() {
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Text("Batería de la Suite: 94%", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(progress = 0.94f)
                            }
                        }
                    """.trimIndent(),
                    screenTitle = "Ahorrador de Batería Inteligente",
                    screenSubtitle = "Optimización de ciclos y limitación de hilos",
                    theme = "silver",
                    uiElements = listOf(
                        DynamicUiElement("bat_text", "text", "Estatus del Acumulador", "Temperatura: 34°C • Salud: Excelente", "silver"),
                        DynamicUiElement("bat_progress", "progress", "Ciclo de Carga Restante", "94% de capacidad optimizada", "silver", progress = 0.94f),
                        DynamicUiElement("bat_card", "card", "Servicios en Reposo Silencioso", "Se congelaron 8 procesos de sincronización.", "cyber_green", "check"),
                        DynamicUiElement("bat_btn", "button", "Congelar Procesos en Segundo Plano", "Acción inmediata de ahorro extremo", "silver", "cpu", isInteractive = true, interactionType = "counter")
                    )
                )
            }
            else -> {
                // Default custom cybersecurity layout creator
                StudioCompilationResult(
                    code = """
                        package com.example.ui.screens
                        
                        import androidx.compose.foundation.layout.*
                        import androidx.compose.material3.*
                        import androidx.compose.runtime.Composable
                        import androidx.compose.ui.unit.dp
                        import com.example.ui.theme.*
                        
                        @Composable
                        fun CustomAiComponent() {
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Text("Componente de Ciberdefensa Diseñado", color = GoldPure)
                                Text("Ajustado heurísticamente según tus indicaciones.", color = SilverMedium)
                            }
                        }
                    """.trimIndent(),
                    screenTitle = "Modulo Heurístico de IA",
                    screenSubtitle = "Generación dinámica personalizada exitosa",
                    theme = "gold",
                    uiElements = listOf(
                        DynamicUiElement("gen_title", "text", "Arquitectura Diseñada por IA", "Analizamos tu instrucción: '$prompt'.", "gold"),
                        DynamicUiElement("gen_card", "card", "Defensa Inteligente Reactiva", "Se creó una plantilla con acabados metálicos y controles integrados.", "silver", "star"),
                        DynamicUiElement("gen_progress", "progress", "Sincronización con el Núcleo", "", "gold", progress = 0.82f),
                        DynamicUiElement("gen_btn", "button", "Probar Interacción", "Simula eventos de clic", "gold", "shield", isInteractive = true, interactionType = "counter")
                    )
                )
            }
        }
    }
}
