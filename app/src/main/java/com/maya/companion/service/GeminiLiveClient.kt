package com.maya.companion.service

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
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
import kotlin.concurrent.thread
import kotlin.math.abs

/**
 * REAL TWO-WAY GEMINI LIVE AUDIO ENGINE:
 * - Captures 16 kHz mono PCM16 mic audio with AudioRecord and streams base64 chunks to Gemini Live.
 * - Plays 24 kHz mono PCM16 incoming female speech immediately with AudioTrack.
 * - Feeds live amplitude (0f..1f) back to the UI so Jarvis rings & Boo pulse to real speech.
 */
class GeminiLiveClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var liveSocket: WebSocket? = null

    @Volatile
    private var audioRecord: AudioRecord? = null

    @Volatile
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var isStreaming = false

    @Volatile
    private var isMuted = false

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun connectLive(
        apiKey: String,
        modelName: String,
        voiceName: String,
        assistantName: String,
        memoryFacts: List<String>,
        onStatus: (connected: Boolean, speaking: Boolean, caption: String) -> Unit,
        onAmplitude: (Float) -> Unit
    ) {
        disconnectLive()
        if (apiKey.isBlank()) {
            onStatus(false, false, "Add API key in Settings")
            return
        }

        val memoryBlock = if (memoryFacts.isEmpty()) "" else {
            "\nThings you remember about the user:\n" + memoryFacts.joinToString("\n") { "- $it" }
        }

        val systemText =
            "You are $assistantName, a warm, witty, human-sounding female AI best friend living on the user's Android phone. " +
                "Speak naturally with brief human pauses and warmth—never sound robotic. " +
                "Match English, Telugu, or Hindi automatically whenever the user switches.$memoryBlock"

        val wsUrl =
            "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=$apiKey"
        val request = Request.Builder().url(wsUrl).build()

        onStatus(false, false, "Connecting...")

        liveSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val setup = JSONObject().put(
                    "setup",
                    JSONObject()
                        .put("model", modelName)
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
                                JSONArray().put(JSONObject().put("text", systemText))
                            )
                        )
                )
                webSocket.send(setup.toString())
                initAudioPlayback()
                startMicStreaming(webSocket, onAmplitude)
                onStatus(true, false, "Listening...")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleServerJson(text, onStatus, onAmplitude)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val code = response?.code?.let { " ($it)" } ?: ""
                stopAudioLoops()
                onAmplitude(0f)
                onStatus(false, false, "Voice error$code")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                stopAudioLoops()
                onAmplitude(0f)
                val msg = if (code == 1000) "" else "Disconnected ($code)"
                onStatus(false, false, msg)
            }
        })
    }

    private fun handleServerJson(
        raw: String,
        onStatus: (Boolean, Boolean, String) -> Unit,
        onAmplitude: (Float) -> Unit
    ) {
        try {
            val json = JSONObject(raw)
            val serverContent = json.optJSONObject("serverContent") ?: return

            // Barge-in / user interrupted Maya
            if (serverContent.optBoolean("interrupted", false)) {
                runCatching {
                    audioTrack?.pause()
                    audioTrack?.flush()
                    audioTrack?.play()
                }
                onStatus(true, false, "Listening...")
                return
            }

            val modelTurn = serverContent.optJSONObject("modelTurn")
            val parts = modelTurn?.optJSONArray("parts")
            if (parts != null) {
                val captionBuilder = StringBuilder()
                var playedAudio = false
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    val t = part.optString("text", "")
                    if (t.isNotBlank()) captionBuilder.append(t)

                    val inline = part.optJSONObject("inlineData")
                    val mime = inline?.optString("mimeType").orEmpty()
                    val dataB64 = inline?.optString("data").orEmpty()
                    if (dataB64.isNotBlank() && mime.contains("audio", ignoreCase = true)) {
                        val pcm = Base64.decode(dataB64, Base64.DEFAULT)
                        playPcm24k(pcm, onAmplitude)
                        playedAudio = true
                    }
                }
                if (playedAudio || captionBuilder.isNotEmpty()) {
                    onStatus(true, playedAudio, captionBuilder.toString().trim())
                }
            }

            if (serverContent.optBoolean("turnComplete", false)) {
                onAmplitude(0f)
                onStatus(true, false, "Listening...")
            }
        } catch (_: Exception) {
            // Ignore malformed keepalive frames
        }
    }

    private fun initAudioPlayback() {
        val sampleRate = 24000
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4800)

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
            .apply { play() }
    }

    private fun playPcm24k(pcm: ByteArray, onAmplitude: (Float) -> Unit) {
        val track = audioTrack ?: return
        if (pcm.isEmpty()) return
        track.write(pcm, 0, pcm.size)
        onAmplitude(computeLevel(pcm))
    }

    @SuppressLint("MissingPermission")
    private fun startMicStreaming(webSocket: WebSocket, onAmplitude: (Float) -> Unit) {
        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(3200)

        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
        }.getOrNull() ?: return

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return
        }

        audioRecord = recorder
        isStreaming = true
        recorder.startRecording()

        thread(name = "maya-mic-stream") {
            val buffer = ByteArray(3200) // ~100ms chunk at 16kHz PCM16
            while (isStreaming && liveSocket != null) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0 && !isMuted) {
                    val chunk = buffer.copyOf(read)
                    val level = computeLevel(chunk)
                    if (level > 0.06f) onAmplitude(level)

                    val b64 = Base64.encodeToString(chunk, Base64.NO_WRAP)
                    val payload = JSONObject().put(
                        "realtimeInput",
                        JSONObject().put(
                            "mediaChunks",
                            JSONArray().put(
                                JSONObject()
                                    .put("mimeType", "audio/pcm;rate=16000")
                                    .put("data", b64)
                            )
                        )
                    )
                    webSocket.send(payload.toString())
                }
            }
        }
    }

    private fun computeLevel(pcm16: ByteArray): Float {
        var sum = 0L
        val samples = pcm16.size / 2
        if (samples == 0) return 0f
        var i = 0
        while (i + 1 < pcm16.size) {
            val lo = pcm16[i].toInt() and 0xFF
            val hi = pcm16[i + 1].toInt()
            val sample = (hi shl 8) or lo
            sum += abs(sample)
            i += 2
        }
        return (sum.toFloat() / samples / 9000f).coerceIn(0f, 1f)
    }

    private fun stopAudioLoops() {
        isStreaming = false
        runCatching {
            audioRecord?.stop()
            audioRecord?.release()
        }
        audioRecord = null
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
    }

    fun disconnectLive() {
        stopAudioLoops()
        liveSocket?.close(1000, "closed")
        liveSocket = null
    }

    suspend fun sendChatMessage(
        apiKey: String,
        assistantName: String,
        memoryFacts: List<String>,
        prompt: String
    ): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Add your Gemini API key in Settings to chat."
        }
        val memoryBlock = if (memoryFacts.isEmpty()) "" else {
            "\nKnown facts about the user:\n" + memoryFacts.joinToString("\n") { "- $it" }
        }
        try {
            val url =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
            val bodyJson = JSONObject()
                .put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are $assistantName, a friendly, warm female AI friend. Reply concisely and naturally. Match English, Telugu, or Hindi automatically.$memoryBlock"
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
                    return@withContext "Gemini error (${response.code}). Check your API key."
                }
                val parsed = JSONObject(raw)
                val text = parsed.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                if (!text.isNullOrBlank()) text.trim() else "Empty reply."
            }
        } catch (e: Exception) {
            "Network error: ${e.localizedMessage ?: "retry"}"
        }
    }
}
