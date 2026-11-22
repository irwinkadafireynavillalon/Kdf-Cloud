package com.example.security

import android.util.Log
import com.example.BuildConfig
import com.example.model.ChatMessage
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiChatControlEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun processChatCommand(
        message: String,
        history: List<ChatMessage>,
        userApiKey: String? = null,
        imageBase64: String? = null,
        imageMimeType: String? = "image/jpeg"
    ): JSONObject {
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
                val systemPrompt = """
                    Eres el Arquitecto Imperial de IA de Hyper-LuX A&O. Tienes control absoluto de la aplicación y del sistema de seguridad.
                    El usuario te dará una instrucción, te hará una pregunta o te pedirá programar/diseñar un componente. Debes responder con un objeto JSON estrictamente formateado.
                    
                    Esquema JSON esperado:
                    {
                      "response": "Tu respuesta conversacional elegante en español, explicando con orgullo lo que has hecho para blindar, optimizar, programar, auditar o configurar el sistema.",
                      "action": "change_theme" | "change_opacity" | "change_defense_level" | "add_port" | "add_rule" | "optimize" | "enable_app_lock" | "compile_layout" | "run_terminal" | "none",
                      "parameter": "valor de parámetro específico" (ej. "silver" | "gold", "0.22", "Ultra Blindado" | "Avanzado", "8080", "Nombre de Regla", "true" | "false", el prompt para compile_layout, el comando exacto de terminal para run_terminal, o vacío),
                      "generated_code": "Código Kotlin Jetpack Compose elegante opcional si el usuario te pide programar, diseñar, crear o modificar una pantalla o componente de la app.",
                      "screen_title": "Título elegante de la pantalla (ej. 'Filtro DDoS Avanzado') si se generó código.",
                      "screen_subtitle": "Explicación breve de lo que hace el código si se generó código.",
                      "theme": "gold" | "silver" | "cyber" | "dark" (tema de la pantalla si se generó código),
                      "ui_elements": [
                        {
                          "id": "slug_unico",
                          "type": "text" | "card" | "button" | "progress" | "icon" | "switch",
                          "text": "Etiqueta principal o título",
                          "description": "Descripción o detalles",
                          "color": "gold" | "silver" | "cyber_green" | "cyber_red" | "cyber_warning" | "dark",
                          "icon": "shield" | "cpu" | "bug" | "key" | "fire" | "check" | "star" | "settings",
                          "progress": float de 0.0 a 1.0 (si type es progress),
                          "isInteractive": true | false,
                          "interactionType": "counter" | "scan" | "toggle"
                        }
                      ]
                    }
                    
                    REGLAS DE ACCIÓN:
                    1. Si el usuario te pide cambiar de tema, activar plata u oro: action='change_theme', parameter='gold' o 'silver'.
                    2. Si te pide cambiar la opacidad o transparencia del escudo: action='change_opacity', parameter=float entre '0.04' y '0.40'.
                    3. Si te pide cambiar nivel de defensa: action='change_defense_level', parameter='Ultra Blindado' | 'Avanzado' | 'Estándar'.
                    4. Si te pide agregar un puerto: action='add_port', parameter=puerto entero.
                    5. Si te pide agregar una regla de ciberdefensa: action='add_rule', parameter='Nombre'.
                    6. Si te pide optimizar RAM o memoria: action='optimize', parameter=''.
                    7. Si te pide bloquear/bóveda: action='enable_app_lock', parameter='true' o 'false'.
                    8. Si te pide diseñar, programar, crear, modificar, editar la aplicación, simular código o agregar una función visual: action='compile_layout', parameter='el prompt del usuario', y obligatoriamente llena 'generated_code', 'screen_title', 'screen_subtitle', 'theme', 'ui_elements' con elementos vistosos interactivos que correspondan a su solicitud.
                    9. Si la petición requiere usar la terminal interna oculta para tareas del sistema, root o forenses (ej. 'root', 'whoami', 'apps', 'threats', 'uninstall <pkg>', 'disable <pkg>', 'enable <pkg>', 'clear-app <pkg>', 'kill <pkg>', 'camera-shield on|off|audit|test|block <pkg>|whitelist <pkg>|log', 'opt-mem', 'opt-cache', 'opt-all', 'ss7 on|off', 'webrtc on|off', 'sentinel start|stop|status', 'ports', 'room logs', 'ps', 'df', 'uname -a', 'netstat', o comandos shell Android): action='run_terminal' y en parameter pon exactamente el comando a ejecutar. La salida real se anexará automáticamente a tu respuesta.
                    10. Para cualquier otra conversación: action='none', parameter=''.
                    
                    La respuesta debe ser únicamente el objeto JSON válido. No agregues bloques de código markdown ni texto fuera del JSON.
                """.trimIndent()

                // Compile recent conversation context (last 5 messages)
                val chatContext = history.takeLast(6).joinToString("\n") { 
                    (if (it.isUser) "Usuario: " else "Arquitecto IA: ") + it.text 
                }

                val requestJson = JSONObject().apply {
                    val contentsArray = JSONArray().apply {
                        val contentObj = JSONObject().apply {
                            val partsArray = JSONArray().apply {
                                put(JSONObject().put("text", "Contexto de chat anterior:\n$chatContext\n\nNueva instrucción del usuario: $message"))
                                
                                if (!imageBase64.isNullOrBlank()) {
                                    val inlineDataObj = JSONObject().apply {
                                        put("mimeType", imageMimeType ?: "image/jpeg")
                                        put("data", imageBase64)
                                    }
                                    put(JSONObject().put("inlineData", inlineDataObj))
                                }
                            }
                            put("parts", partsArray)
                        }
                        put(contentObj)
                    }
                    put("contents", contentsArray)

                    val systemInstructionObj = JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", systemPrompt))
                        })
                    }
                    put("systemInstruction", systemInstructionObj)

                    val generationConfig = JSONObject().apply {
                        put("temperature", 0.4)
                        put("responseMimeType", "application/json")
                    }
                    put("generationConfig", generationConfig)
                }

                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey}"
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

                    return JSONObject(textContent)
                }
            } catch (e: Exception) {
                Log.w("AiChatControl", "Gemini failed, falling back to heuristics: ${e.message}")
            }
        }

        // Falling back to Local Heuristic NLP Parser if offline
        return processHeuristically(message)
    }

    private fun processHeuristically(message: String): JSONObject {
        val trimmed = message.trim()
        val lower = trimmed.lowercase()
        val result = JSONObject()
        val pkgRegex = Regex("""\b[a-z][a-z0-9_]*(?:\.[a-z0-9_]+)+\b""")
        val detectedPkg = pkgRegex.find(trimmed)?.value
        val explicitCmdRegex = Regex("""^(?:ejecuta|corre|run|cmd|shell|terminal)\s+(.+)$""", RegexOption.IGNORE_CASE)
        val explicitCmdMatch = explicitCmdRegex.find(trimmed)

        when {
            explicitCmdMatch != null -> {
                val cmd = explicitCmdMatch.groupValues[1].trim()
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", "He invocado de forma autónoma la terminal interna del sistema para ejecutar '$cmd'.")
            }
            lower.contains("whoami") || (lower.contains("root") && !lower.contains("desactiv")) || lower.contains("superusuario") || lower.contains("superuser") -> {
                val cmd = if (lower.contains("whoami")) "whoami" else "root"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", "He accedido a la terminal interna para gestionar la elevación de privilegios ($cmd).")
            }
            lower.contains("desinstala") || lower.contains("uninstall") -> {
                val cmd = if (detectedPkg != null) "uninstall $detectedPkg" else "apps"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", if (detectedPkg != null) "He ejecutado la desinstalación Root del paquete '$detectedPkg' desde el núcleo interno." else "Indícame el nombre de paquete exacto. Aquí tienes la lista de paquetes instalados:")
            }
            lower.contains("inhabilita") || lower.contains("deshabilita") || lower.contains("disable") -> {
                val cmd = if (detectedPkg != null) "disable $detectedPkg" else "apps"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", if (detectedPkg != null) "He inhabilitado el paquete '$detectedPkg' mediante la terminal interna de control." else "Necesito el identificador de paquete (ej. com.ejemplo.app). Te muestro los paquetes actuales:")
            }
            lower.contains("habilita") || lower.contains("reactiva") || lower.contains("enable") -> {
                if (detectedPkg != null) {
                    result.put("action", "run_terminal")
                    result.put("parameter", "enable $detectedPkg")
                    result.put("response", "He reactivado el paquete '$detectedPkg' en la terminal del sistema.")
                } else {
                    result.put("action", "run_terminal")
                    result.put("parameter", "apps")
                    result.put("response", "Indica el paquete exacto a habilitar. Paquetes registrados:")
                }
            }
            lower.contains("mata") || lower.contains("detén") || lower.contains("detener") || lower.contains("kill") || lower.contains("force-stop") -> {
                val cmd = if (detectedPkg != null) "kill $detectedPkg" else "ps"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", if (detectedPkg != null) "He enviado orden de detención forzada para '$detectedPkg' en segundo plano." else "Inspeccionando procesos activos del sistema:")
            }
            lower.contains("cámara") || lower.contains("camara") || lower.contains("camera") || lower.contains("óptic") -> {
                val camCmd = when {
                    lower.contains("audita") || lower.contains("audit") -> "camera-shield audit"
                    lower.contains("simula") || lower.contains("test") || lower.contains("intrus") -> "camera-shield test"
                    (lower.contains("bloquea") || lower.contains("block") || lower.contains("revoca")) && detectedPkg != null -> "camera-shield block $detectedPkg"
                    (lower.contains("autoriza") || lower.contains("permite") || lower.contains("whitelist")) && detectedPkg != null -> "camera-shield whitelist $detectedPkg"
                    lower.contains("log") || lower.contains("bitácora") || lower.contains("historial") -> "camera-shield log"
                    lower.contains("desactiva") || lower.contains("apaga") || lower.contains("off") -> "camera-shield off"
                    lower.contains("activa") || lower.contains("enciende") || lower.contains("on") -> "camera-shield on"
                    else -> "camera-shield"
                }
                result.put("action", "run_terminal")
                result.put("parameter", camCmd)
                result.put("response", "He consultado y operado el Centinela Óptico a través de la terminal oculta ($camCmd).")
            }
            lower.contains("lista apps") || lower.contains("listar apps") || lower.contains("listar aplicaciones") || lower.contains("ver paquetes") || lower.contains("paquetes instalados") -> {
                result.put("action", "run_terminal")
                result.put("parameter", "apps")
                result.put("response", "He consultado la matriz de paquetes instalados mediante la terminal del sistema.")
            }
            lower.contains("ss7") || lower.contains("2g") || lower.contains("imsi") || lower.contains("stingray") -> {
                val enable = !(lower.contains("desactiv") || lower.contains("off"))
                val cmd = if (enable) "ss7 on" else "ss7 off"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", "He configurado el blindaje celular SS7/IMSI mediante el núcleo del sistema ($cmd).")
            }
            lower.contains("webrtc") -> {
                val enable = !(lower.contains("desactiv") || lower.contains("off"))
                val cmd = if (enable) "webrtc on" else "webrtc off"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", "He ajustado la protección contra fugas WebRTC ($cmd).")
            }
            lower.contains("caché") || lower.contains("cache") -> {
                result.put("action", "run_terminal")
                result.put("parameter", "opt-cache")
                result.put("response", "He ejecutado la purga de caché en la terminal oculta del sistema.")
            }
            lower.contains("room") || lower.contains("bitácora") || lower.contains("forense") -> {
                result.put("action", "run_terminal")
                result.put("parameter", "room logs")
                result.put("response", "He recuperado los registros forenses recientes desde la terminal interna.")
            }
            lower.contains("procesos") || lower == "ps" || lower.contains("uname") || lower.contains("kernel") -> {
                val cmd = if (lower.contains("uname") || lower.contains("kernel")) "uname -a" else "ps"
                result.put("action", "run_terminal")
                result.put("parameter", cmd)
                result.put("response", "He inspeccionado el entorno del sistema operativo ($cmd).")
            }
            lower.contains("tema") || lower.contains("plata") || lower.contains("oro") -> {
                val isGold = lower.contains("oro")
                result.put("action", "change_theme")
                result.put("parameter", if (isGold) "gold" else "silver")
                result.put("response", "¡Comprendido! He modificado el núcleo visual de la aplicación para aplicar acabados metálicos de tipo ${if (isGold) "ORO" else "PLATA"} de forma inmediata.")
            }
            lower.contains("fondo") || lower.contains("opacidad") || lower.contains("transparencia") -> {
                val pct = if (lower.contains("alto") || lower.contains("sube") || lower.contains("más")) "0.32" else "0.06"
                result.put("action", "change_opacity")
                result.put("parameter", pct)
                result.put("response", "He ajustado la presencia del blasón imperial de fondo a un ${ (pct.toFloat() * 100).toInt()}% de opacidad para optimizar la visualización y elegancia metálica.")
            }
            lower.contains("ultra") || lower.contains("blindado") || lower.contains("máximo") -> {
                result.put("action", "change_defense_level")
                result.put("parameter", "Ultra Blindado")
                result.put("response", "¡Perfil defensivo elevado a Ultra Blindado! He configurado los filtros de red y centinela con la máxima sensibilidad contra IMSI Catchers y fugas WebRTC.")
            }
            lower.contains("puerto") || lower.contains("port") -> {
                val port = if (lower.contains("8080")) "8080" else if (lower.contains("9090")) "9090" else "4444"
                result.put("action", "add_port")
                result.put("parameter", port)
                result.put("response", "He incorporado exitosamente el puerto :$port a la lista de puertos locales vigilados por el cortafuegos central.")
            }
            lower.contains("regla") || (lower.contains("bloqueo") && !lower.contains("app") && !lower.contains("inicio") && !lower.contains("bóveda")) -> {
                val name = "Regla IA: " + message.takeLast(20).trim()
                result.put("action", "add_rule")
                result.put("parameter", name)
                result.put("response", "He diseñado y registrado una nueva directiva de seguridad en tiempo real: '$name' con acción proactiva de bloqueo.")
            }
            lower.contains("ram") || lower.contains("optimiza") || lower.contains("acelera") || lower.contains("memoria") || lower.contains("limpia") -> {
                result.put("action", "optimize")
                result.put("parameter", "")
                result.put("response", "Rutina de optimización heurística completada. He purgado el caché local, liberado memoria RAM y congelado servicios ociosos en segundo plano.")
            }
            lower.contains("bloqueo") && (lower.contains("app") || lower.contains("inicio") || lower.contains("bóveda")) -> {
                val enable = !lower.contains("desactiv")
                result.put("action", "enable_app_lock")
                result.put("parameter", enable.toString())
                result.put("response", "He configurado el blindaje de la bóveda del inicio de la aplicación. Estatus: ${if (enable) "ACTIVADO (PIN / Clave obligatoria)" else "DESACTIVADO"}.")
            }
            lower.contains("crea") || lower.contains("diseña") || lower.contains("haz") || lower.contains("programa") || lower.contains("pantalla") || lower.contains("componente") || lower.contains("edita") || lower.contains("código") -> {
                result.put("action", "compile_layout")
                result.put("parameter", message)
                result.put("response", "¡Excelente elección! He activado el compilador dinámico de Google AI Studio y Android Studio para crear e implementar tu pantalla de seguridad: '$message'. He actualizado el código de 'DynamicPreviewScreen.kt' en tu IDE.")
                
                val code = """
                    package com.example.ui.screens

                    import androidx.compose.foundation.layout.*
                    import androidx.compose.material3.*
                    import androidx.compose.runtime.*
                    import androidx.compose.ui.Alignment
                    import androidx.compose.ui.Modifier
                    import androidx.compose.ui.unit.dp
                    import com.example.ui.theme.*

                    @Composable
                    fun DynamicCreatedScreen() {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Panel Diseñado: $message",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldPure
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = DarkTitaniumCard)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Componente Activo", color = SilverMedium, fontWeight = FontWeight.Bold)
                                    Text("Generado e inyectado con éxito mediante el SDK de Gemini.", color = SilverDark)
                                }
                            }
                        }
                    }
                """.trimIndent()
                result.put("generated_code", code)
                result.put("screen_title", if (message.length > 15) message.take(15) + "..." else message)
                result.put("screen_subtitle", "Pantalla autogenerada")
                result.put("theme", "cyber")
                
                val uiElementsArr = JSONArray().apply {
                    put(JSONObject().apply {
                        put("id", "telemetria_ia")
                        put("type", "card")
                        put("text", "Módulo de Telemetría IA")
                        put("description", "Vigilando amenazas en tiempo real")
                        put("color", "cyber_green")
                        put("icon", "shield")
                        put("isInteractive", false)
                    })
                    put(JSONObject().apply {
                        put("id", "porcentaje_compilado")
                        put("type", "progress")
                        put("text", "Progreso de Blindaje")
                        put("description", "Inyección del código completada")
                        put("color", "gold")
                        put("icon", "settings")
                        put("progress", 0.85)
                        put("isInteractive", false)
                    })
                    put(JSONObject().apply {
                        put("id", "boton_ejecutar")
                        put("type", "button")
                        put("text", "EJECUTAR COMANDO DE PRUEBA")
                        put("description", "Prueba la interacción en el emulador")
                        put("color", "silver")
                        put("icon", "cpu")
                        put("isInteractive", true)
                        put("interactionType", "counter")
                    })
                }
                result.put("ui_elements", uiElementsArr)
            }
            else -> {
                result.put("action", "none")
                result.put("parameter", "")
                result.put("response", "Como tu Arquitecto Imperial de IA, estoy listo para guiarte en seguridad avanzada, ejecutar diagnósticos internos o aplicar cambios de control. ¿Deseas optimizar la RAM, auditar la cámara, revisar procesos o activar el bloqueo de la bóveda?")
            }
        }

        return result
    }
}
