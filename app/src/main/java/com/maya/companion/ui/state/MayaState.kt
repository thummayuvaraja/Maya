package com.maya.companion.ui.state

import android.content.Context
import androidx.compose.runtime.Immutable

enum class MayaTab(val label: String) {
    HOME("Home"),
    CHAT("Chat"),
    BOARD("Board"),
    SETTINGS("Settings")
}

enum class MayaCharacter(val displayName: String, val tagline: String) {
    BOO("Boo", "Playful ghost buddy"),
    CLOUD("Cloud", "Soft sky sprite"),
    MOCHI("Mochi", "Mini cyber friend"),
    STAR("Star", "Golden spark sprite")
}

enum class MayaExpression(val label: String) {
    IDLE("Chill"),
    WAVE("Wave"),
    WINK("Wink"),
    TONGUE("Silly"),
    SPIN("Spin"),
    LISTENING("Listening"),
    SPEAKING("Talking"),
    THINKING("Thinking")
}

enum class FemaleVoice(val id: String, val label: String, val vibe: String) {
    AOEDE("Aoede", "Aoede", "Warm & breezy"),
    KORE("Kore", "Kore", "Bright & friendly"),
    LEDA("Leda", "Leda", "Soft & playful"),
    ZEPHYR("Zephyr", "Zephyr", "Calm & natural")
}

@Immutable
data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String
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
    val expression: MayaExpression = MayaExpression.WAVE,
    val selectedVoice: FemaleVoice = FemaleVoice.AOEDE,
    val apiKey: String = "",
    val githubRepo: String = "",
    val isLiveConnected: Boolean = false,
    val isListening: Boolean = false,
    val liveCaption: String = "Tap my mic or poke me to play!",
    val statusNote: String = "Ready",
    val messages: List<ChatMessage> = defaultMessages(),
    val protectedApps: List<ProtectedApp> = defaultProtectedApps(),
    val updateStatus: String = "v1.0.0 — Ready to check GitHub Releases"
)

fun defaultMessages(): List<ChatMessage> = listOf(
    ChatMessage(
        id = "welcome-1",
        isUser = false,
        text = "Hey! I'm Maya. Tap a character like Boo, Cloud, Mochi, or Star — or tell me \"switch to Mochi\", \"open settings\", or \"open board\" and I'll handle it myself.",
        timestampLabel = "Now"
    )
)

fun defaultProtectedApps(): List<ProtectedApp> = listOf(
    ProtectedApp("com.google.android.apps.nbu.paisa.user", "Google Pay (GPay)", true),
    ProtectedApp("com.phonepe.app", "PhonePe", true),
    ProtectedApp("net.one97.paytm", "Paytm", true),
    ProtectedApp("com.sbi.lotusintouch", "YONO SBI", true),
    ProtectedApp("com.csam.icici.bank.imobile", "iMobile Pay", true),
    ProtectedApp("in.org.npci.upiapp", "BHIM UPI", true)
)

class MayaPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("maya_prefs", Context.MODE_PRIVATE)

    fun loadAssistantName(): String = prefs.getString("assistant_name", "Maya") ?: "Maya"
    fun saveAssistantName(name: String) {
        prefs.edit().putString("assistant_name", name.ifBlank { "Maya" }).apply()
    }

    fun loadCharacter(): MayaCharacter {
        val raw = prefs.getString("character", MayaCharacter.BOO.name) ?: MayaCharacter.BOO.name
        return MayaCharacter.entries.firstOrNull { it.name == raw } ?: MayaCharacter.BOO
    }

    fun saveCharacter(character: MayaCharacter) {
        prefs.edit().putString("character", character.name).apply()
    }

    fun loadVoice(): FemaleVoice {
        val raw = prefs.getString("voice", FemaleVoice.AOEDE.name) ?: FemaleVoice.AOEDE.name
        return FemaleVoice.entries.firstOrNull { it.name == raw } ?: FemaleVoice.AOEDE
    }

    fun saveVoice(voice: FemaleVoice) {
        prefs.edit().putString("voice", voice.name).apply()
    }

    fun loadApiKey(): String = prefs.getString("gemini_api_key", "") ?: ""
    fun saveApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key.trim()).apply()
    }

    fun loadGithubRepo(): String = prefs.getString("github_repo", "") ?: ""
    fun saveGithubRepo(repo: String) {
        prefs.edit().putString("github_repo", repo.trim()).apply()
    }
}
