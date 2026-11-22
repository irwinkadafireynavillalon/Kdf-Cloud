package com.example.security

import android.util.Log
import com.example.BuildConfig
import com.example.model.AiSecurityDiagnosis
import com.example.model.ThreatItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiSecurityAdvisor {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeThreat(
        threat: ThreatItem,
        userApiKey: String? = null
    ): AiSecurityDiagnosis = withContext(Dispatchers.IO) {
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
                val prompt = """
                    Eres el motor de inteligencia de Hyper-LuX A&O, una suite de ciberseguridad avanzada de grado militar.
                    Analiza la siguiente amenaza o anomalía detectada en el dispositivo:
                    - Título: ${threat.title}
                    - Categoría: ${threat.category}
                    - Severidad: ${threat.severity}
                    - Paquete afectado: ${threat.packageName ?: "Sistema/Red"}
                    - Detalles técnicos: ${threat.technicalDetails}

                    Proporciona un diagnóstico técnico y conciso en español estructurado exactamente en formato JSON:
                    {
                      "analysis": "Explicación del riesgo real",
                      "attackVector": "Vector de ataque (ej. Man-in-the-Middle, SS7, Phishing, Zero-Day, Malware)",
                      "recommendation": "Acción inmediata de neutralización y protección del usuario"
                    }
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    val contentsArray = JSONArray().apply {
                        val contentObj = JSONObject().apply {
                            val partsArray = JSONArray().apply {
                                val partObj = JSONObject().apply {
                                    put("text", prompt)
                                }
                                put(partObj)
                            }
                            put("parts", partsArray)
                        }
                        put(contentObj)
                    }
                    put("contents", contentsArray)

                    val generationConfig = JSONObject().apply {
                        put("temperature", 0.2)
                        put("responseMimeType", "application/json")
                    }
                    put("generationConfig", generationConfig)
                }

                val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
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
                    return@withContext AiSecurityDiagnosis(
                        threatTitle = threat.title,
                        analysisText = parsed.optString("analysis", "Análisis completado por Hyper-LuX AI."),
                        attackVector = parsed.optString("attackVector", "Vector heurístico de ciberseguridad"),
                        recommendedFix = parsed.optString("recommendation", "Aislar paquete y revocar permisos críticos."),
                        isAiPowered = true
                    )
                }
            } catch (e: Exception) {
                Log.w("AiSecurityAdvisor", "Gemini API unavailable, falling back to neural heuristic: ${e.message}")
            }
        }

        // Offline Heuristic Expert Engine
        generateOfflineDiagnosis(threat)
    }

    private fun generateOfflineDiagnosis(threat: ThreatItem): AiSecurityDiagnosis {
        val (analysis, vector, fix) = when (threat.category) {
            com.example.model.ThreatCategory.SIM_EXPLOIT -> Triple(
                "Detección de anomalías en torre celular GSM o señal degradada. Posible IMSI Catcher (Stingray) forzando conexión 2G no cifrada o intento de desvío MMI/USSD.",
                "SS7 / IMSI Catcher / SIM Swapping",
                "Forzar modo solo 4G/5G en ajustes de red móvil. Verificar desvíos con código MMI ##002# y contactar a operadora para bloqueo de SIM."
            )
            com.example.model.ThreatCategory.NETWORK -> Triple(
                "Rastreo o fuga detectada en interfaz de red. Puertos de depuración abiertos (ej. 5555 ADB o proxies) o fuga de IP por WebRTC/DNS no seguro.",
                "Man-in-the-Middle (MitM) / WebRTC Leak",
                "Activar DNS privado DoH cifrado, cerrar túneles de depuración localhost y activar escudo VPN."
            )
            com.example.model.ThreatCategory.PERMISSION_ABUSE -> Triple(
                "Aplicación con acumulación de permisos de alto riesgo (Cámara, Micrófono, Accesibilidad, Superposición de pantalla) característica de troyanos bancarios.",
                "Privilege Escalation / Banking Trojan",
                "Revocar permiso de Accesibilidad y Superposición inmediatamente en el Centro de Permisos de Hyper-LuX."
            )
            com.example.model.ThreatCategory.SPYWARE -> Triple(
                "Servicio en segundo plano accediendo de forma silenciosa a geolocalización o sensores de audio/vídeo sin interacción activa del usuario.",
                "Stalkerware / Spyware acústico",
                "Neutralizar aplicación, forzar detención y proceder a su desinstalación inmediata."
            )
            com.example.model.ThreatCategory.PHISHING -> Triple(
                "Patrón de enlace o intento de intercepción de credenciales mediante Smishing/SMS o certificados SSL sospechosos.",
                "Ingeniería Social (Phishing / Smishing)",
                "No abrir vínculos no verificados. Limpiar datos temporales de navegación y verificar billeteras."
            )
            else -> Triple(
                "Paquete sospechoso identificado con firmas no alineadas con la tienda oficial o empaquetado modificado.",
                "Malware / Exploit Heurístico",
                "Desinstalar aplicación y realizar limpieza profunda de archivos temporales."
            )
        }

        return AiSecurityDiagnosis(
            threatTitle = threat.title,
            analysisText = analysis,
            attackVector = vector,
            recommendedFix = fix,
            isAiPowered = false
        )
    }
}
