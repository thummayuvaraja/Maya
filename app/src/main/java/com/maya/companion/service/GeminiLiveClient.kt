package com.maya.companion.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Lightweight Gemini client for both:
 * 1) Real-time Gemini Live WebSocket session (speech-to-speech foundation)
 * 2) Fast text replies for Chat mode using the user's own AI Studio API key
 */
class GeminiLiveClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var liveSocket: WebSocket? = null

    fun connectLive(
        apiKey: String,
        voiceName: String,
        assistantName: String,
        onStatus: (connected: Boolean, caption: String) -> Unit
    ) {
        disconnectLive()
        if (apiKey.isBlank()) {
            onStatus(false, "Add your Gemini API key in Settings to enable live voice.")
            return
        }

        val wsUrl =
            "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=$apiKey"
        val request = Request.Builder().url(wsUrl).build()

        onStatus(false, "Connecting to Gemini Live...")

        liveSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val setup = JSONObject().put(
                    "setup",
                    JSONObject()
                        .put("model", "models/gemini-2.0-flash-exp")
                        .put(
                            "generationConfig",
                            JSONObject()
                                .put("responseModalities", JSONArray().put("AUDIO"))
                                .put(
                                    "speechConfig",
                                    JSONObject().put(
                                        "voiceConfig",
                                        JSONObject().put(
                                            "prebuiltVoiceConfig",
                                            JSONObject().put("voiceName", voiceName)
                                        )
                                    )
                                )
                        )
                        .put(
                            "systemInstruction",
                            JSONObject().put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put(
                                        "text",
                                        "You are $assistantName, a warm, playful, human-sounding female AI friend on the user's Android phone. Use natural contractions, light warmth, and short clear replies. Switch naturally between English, Telugu, and Hindi if the user does."
                                    )
                                )
                            )
                        )
                )
                webSocket.send(setup.toString())
                onStatus(true, "Live connected ($voiceName) — say hello!")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                onStatus(true, "Listening live with $voiceName...")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                onStatus(false, "Connection dropped: ${t.localizedMessage ?: "check internet/key"}")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                onStatus(false, "Live voice paused.")
            }
        })
    }

    fun disconnectLive() {
        liveSocket?.close(1000, "User stopped")
        liveSocket = null
    }

    suspend fun sendChatMessage(
        apiKey: String,
        assistantName: String,
        prompt: String
    ): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Add your free Google AI Studio API key in Settings and I'll reply with full Gemini intelligence!"
        }
        try {
            val url =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
            val bodyJson = JSONObject()
                .put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are $assistantName, a friendly, playful, smart female AI friend on Android. Reply naturally, concisely, and helpfully. Match English, Telugu, or Hindi automatically."
                            )
                        )
                    )
                )
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )

            val requestBody = bodyJson.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(url).post(requestBody).build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext "Couldn't reach Gemini (${response.code}). Check your API key in Settings."
                }
                val parsed = JSONObject(raw)
                val candidates = parsed.optJSONArray("candidates")
                val text = candidates
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                if (!text.isNullOrBlank()) text.trim() else "Got an empty reply — try asking again!"
            }
        } catch (e: Exception) {
            "Network hiccup: ${e.localizedMessage ?: "please try again."}"
        }
    }
}
