package com.maya.companion.ui.state

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class MayaTab(val label: String) {
    HOME("Home"),
    CHAT("Chat"),
    MEMORY("Memory"),
    SETTINGS("Settings")
}

enum class MayaCharacter(val displayName: String) {
    BOO("Boo"),
    CLOUD("Cloud"),
    MOCHI("Mochi"),
    STAR("Star")
}

enum class MayaExpression {
    IDLE,
    WAVE,
    WINK,
    TONGUE,
    SPIN,
    LISTENING,
    SPEAKING,
    THINKING
}

enum class FemaleVoice(val id: String, val label: String) {
    AOEDE("Aoede", "Aoede"),
    KORE("Kore", "Kore"),
    LEDA("Leda", "Leda"),
    ZEPHYR("Zephyr", "Zephyr")
}

@Immutable
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String
)

@Immutable
data class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New Chat",
    val updatedAt: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList()
)

@Immutable
data class MemoryItem(
    val id: String = UUID.randomUUID().toString(),
    val fact: String
)

@Immutable
data class WhiteboardState(
    val visible: Boolean = false,
    val title: String = "",
    val steps: List<String> = emptyList()
)

@Immutable
data class ProtectedApp(
    val packageName: String,
    val displayName: String,
    val blocked: Boolean
)

@Immutable
data class MayaUiState(
    val assistantName: String = "Maya",
    val activeTab: MayaTab = MayaTab.HOME,
    val selectedCharacter: MayaCharacter = MayaCharacter.BOO,
    val expression: MayaExpression = MayaExpression.IDLE,
    val selectedVoice: FemaleVoice = FemaleVoice.AOEDE,
    val liveModel: String = "models/gemini-2.5-flash-native-audio-preview-09-2025",
    val apiKey: String = "",
    val githubRepo: String = "thummayuvaraja/Maya",
    val isLiveConnected: Boolean = false,
    val isMicMuted: Boolean = false,
    val voiceLevel: Float = 0f,
    val liveCaption: String = "",
    val threads: List<ChatThread> = listOf(ChatThread()),
    val activeThreadId: String = "",
    val memories: List<MemoryItem> = emptyList(),
    val whiteboard: WhiteboardState = WhiteboardState(),
    val protectedApps: List<ProtectedApp> = defaultProtectedApps(),
    val updateStatus: String = "v1.1.0"
) {
    val activeThread: ChatThread
        get() = threads.firstOrNull { it.id == activeThreadId } ?: threads.first()
}

fun defaultProtectedApps(): List<ProtectedApp> = listOf(
    ProtectedApp("com.google.android.apps.nbu.paisa.user", "Google Pay", true),
    ProtectedApp("com.phonepe.app", "PhonePe", true),
    ProtectedApp("net.one97.paytm", "Paytm", true),
    ProtectedApp("com.sbi.lotusintouch", "YONO SBI", true),
    ProtectedApp("com.csam.icici.bank.imobile", "iMobile Pay", true),
    ProtectedApp("in.org.npci.upiapp", "BHIM UPI", true)
)

class MayaStore(context: Context) {
    private val prefs = context.getSharedPreferences("maya_v11_store", Context.MODE_PRIVATE)

    fun loadName(): String = prefs.getString("name", "Maya") ?: "Maya"
    fun saveName(v: String) = prefs.edit().putString("name", v.ifBlank { "Maya" }).apply()

    fun loadCharacter(): MayaCharacter {
        val raw = prefs.getString("character", MayaCharacter.BOO.name)
        return MayaCharacter.entries.firstOrNull { it.name == raw } ?: MayaCharacter.BOO
    }
    fun saveCharacter(v: MayaCharacter) = prefs.edit().putString("character", v.name).apply()

    fun loadVoice(): FemaleVoice {
        val raw = prefs.getString("voice", FemaleVoice.AOEDE.name)
        return FemaleVoice.entries.firstOrNull { it.name == raw } ?: FemaleVoice.AOEDE
    }
    fun saveVoice(v: FemaleVoice) = prefs.edit().putString("voice", v.name).apply()

    fun loadLiveModel(): String = prefs.getString(
        "live_model",
        "models/gemini-2.5-flash-native-audio-preview-09-2025"
    ) ?: "models/gemini-2.5-flash-native-audio-preview-09-2025"
    fun saveLiveModel(v: String) = prefs.edit().putString("live_model", v.trim()).apply()

    fun loadApiKey(): String = prefs.getString("api_key", "") ?: ""
    fun saveApiKey(v: String) = prefs.edit().putString("api_key", v.trim()).apply()

    fun loadRepo(): String = prefs.getString("repo", "thummayuvaraja/Maya") ?: "thummayuvaraja/Maya"
    fun saveRepo(v: String) = prefs.edit().putString("repo", v.trim()).apply()

    fun loadMemories(): List<MemoryItem> {
        val raw = prefs.getString("memories_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                MemoryItem(obj.getString("id"), obj.getString("fact"))
            }
        }.getOrDefault(emptyList())
    }

    fun saveMemories(items: List<MemoryItem>) {
        val arr = JSONArray()
        items.forEach { m ->
            arr.put(JSONObject().put("id", m.id).put("fact", m.fact))
        }
        prefs.edit().putString("memories_json", arr.toString()).apply()
    }

    fun loadThreads(): List<ChatThread> {
        val raw = prefs.getString("threads_json", null) ?: return listOf(ChatThread())
        return runCatching {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val msgsArr = obj.optJSONArray("messages") ?: JSONArray()
                val msgs = (0 until msgsArr.length()).map { j ->
                    val mo = msgsArr.getJSONObject(j)
                    ChatMessage(mo.getString("id"), mo.getBoolean("isUser"), mo.getString("text"))
                }
                ChatThread(
                    id = obj.getString("id"),
                    title = obj.optString("title", "Chat"),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                    messages = msgs
                )
            }
            if (list.isEmpty()) listOf(ChatThread()) else list
        }.getOrDefault(listOf(ChatThread()))
    }

    fun saveThreads(threads: List<ChatThread>) {
        val arr = JSONArray()
        threads.forEach { t ->
            val msgsArr = JSONArray()
            t.messages.forEach { m ->
                msgsArr.put(
                    JSONObject()
                        .put("id", m.id)
                        .put("isUser", m.isUser)
                        .put("text", m.text)
                )
            }
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("updatedAt", t.updatedAt)
                    .put("messages", msgsArr)
            )
        }
        prefs.edit().putString("threads_json", arr.toString()).apply()
    }
}
