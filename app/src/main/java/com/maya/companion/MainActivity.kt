package com.maya.companion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.maya.companion.service.AppSelfController
import com.maya.companion.service.GeminiLiveClient
import com.maya.companion.service.SelfActionResult
import com.maya.companion.ui.components.WhiteboardOverlay
import com.maya.companion.ui.screens.ChatScreen
import com.maya.companion.ui.screens.HomeScreen
import com.maya.companion.ui.screens.MemoryScreen
import com.maya.companion.ui.screens.SettingsScreen
import com.maya.companion.ui.state.ChatMessage
import com.maya.companion.ui.state.ChatThread
import com.maya.companion.ui.state.MayaExpression
import com.maya.companion.ui.state.MayaStore
import com.maya.companion.ui.state.MayaTab
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.state.MemoryItem
import com.maya.companion.ui.state.WhiteboardState
import com.maya.companion.ui.theme.MayaColors
import com.maya.companion.ui.theme.MayaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    private val geminiClient = GeminiLiveClient()
    private var onMicGranted: (() -> Unit)? = null

    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onMicGranted?.invoke()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestHighestRefreshRate()

        val store = MayaStore(this)

        setContent {
            MayaTheme {
                MayaAppRoot(
                    store = store,
                    geminiClient = geminiClient,
                    requestMic = { callback ->
                        val granted = ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            callback()
                        } else {
                            onMicGranted = callback
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
            }
        }
    }

    private fun requestHighestRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val mode = display?.supportedModes?.maxByOrNull { it.refreshRate } ?: return
            val lp = window.attributes
            lp.preferredDisplayModeId = mode.modeId
            window.attributes = lp
        }
    }

    override fun onDestroy() {
        geminiClient.disconnectLive()
        super.onDestroy()
    }
}

@Composable
private fun MayaAppRoot(
    store: MayaStore,
    geminiClient: GeminiLiveClient,
    requestMic: (() -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val initialThreads = remember { store.loadThreads() }

    var state by remember {
        mutableStateOf(
            MayaUiState(
                assistantName = store.loadName(),
                selectedCharacter = store.loadCharacter(),
                selectedVoice = store.loadVoice(),
                liveModel = store.loadLiveModel(),
                apiKey = store.loadApiKey(),
                githubRepo = store.loadRepo(),
                threads = initialThreads,
                activeThreadId = initialThreads.first().id,
                memories = store.loadMemories()
            )
        )
    }

    fun startLiveSession() {
        if (state.apiKey.isBlank()) {
            state = state.copy(isLiveConnected = false, liveCaption = "Add API key in Settings")
            return
        }
        requestMic {
            geminiClient.setMuted(state.isMicMuted)
            geminiClient.connectLive(
                apiKey = state.apiKey,
                modelName = state.liveModel,
                voiceName = state.selectedVoice.id,
                assistantName = state.assistantName,
                memoryFacts = state.memories.map { it.fact },
                onStatus = { connected, speaking, caption ->
                    scope.launch(Dispatchers.Main) {
                        state = state.copy(
                            isLiveConnected = connected,
                            expression = when {
                                speaking -> MayaExpression.SPEAKING
                                connected -> MayaExpression.LISTENING
                                else -> MayaExpression.IDLE
                            },
                            liveCaption = caption
                        )
                    }
                },
                onAmplitude = { level ->
                    scope.launch(Dispatchers.Main) {
                        state = state.copy(voiceLevel = level)
                    }
                }
            )
        }
    }

    // Auto-start live voice as soon as Maya opens (no manual tap needed)
    LaunchedEffect(Unit) {
        if (state.apiKey.isNotBlank()) {
            startLiveSession()
        }
    }

    fun appendMessageToActive(msg: ChatMessage, newTitleIfFirst: String? = null) {
        val updated = state.threads.map { t ->
            if (t.id == state.activeThread.id) {
                val title = if (t.messages.isEmpty() && !newTitleIfFirst.isNullOrBlank()) {
                    newTitleIfFirst.take(28)
                } else t.title
                t.copy(title = title, updatedAt = System.currentTimeMillis(), messages = t.messages + msg)
            } else t
        }
        store.saveThreads(updated)
        state = state.copy(threads = updated)
    }

    fun handleChat(raw: String) {
        appendMessageToActive(ChatMessage(isUser = true, text = raw), newTitleIfFirst = raw)

        when (val action = AppSelfController.tryHandle(raw)) {
            is SelfActionResult.Handled -> {
                action.switchCharacter?.let { store.saveCharacter(it) }
                action.switchVoice?.let { store.saveVoice(it) }
                val updatedMemories = if (action.saveMemoryFact != null) {
                    val m = state.memories + MemoryItem(fact = action.saveMemoryFact)
                    store.saveMemories(m)
                    m
                } else state.memories

                appendMessageToActive(ChatMessage(isUser = false, text = action.reply))
                state = state.copy(
                    activeTab = action.navigateTo ?: state.activeTab,
                    selectedCharacter = action.switchCharacter ?: state.selectedCharacter,
                    selectedVoice = action.switchVoice ?: state.selectedVoice,
                    expression = action.triggerExpression ?: state.expression,
                    memories = updatedMemories
                )
            }
            SelfActionResult.NotAnAction -> {
                scope.launch {
                    val reply = geminiClient.sendChatMessage(
                        apiKey = state.apiKey,
                        assistantName = state.assistantName,
                        memoryFacts = state.memories.map { it.fact },
                        prompt = raw
                    )
                    appendMessageToActive(ChatMessage(isUser = false, text = reply))
                }
            }
        }
    }

    fun explainOnWhiteboard(topic: String) {
        state = state.copy(
            whiteboard = WhiteboardState(visible = true, title = topic, steps = emptyList())
        )
        scope.launch {
            val prompt = "Explain \"$topic\" in 4 to 6 super short, beginner-friendly sequential steps. Output ONLY one step per line with no markdown bullets."
            val reply = geminiClient.sendChatMessage(
                apiKey = state.apiKey,
                assistantName = state.assistantName,
                memoryFacts = state.memories.map { it.fact },
                prompt = prompt
            )
            val lines = reply.lines().map { it.trim().trimStart('-', '*', '•', ' ') }.filter { it.isNotBlank() }
            state = state.copy(
                whiteboard = WhiteboardState(visible = true, title = topic, steps = lines)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MayaColors.Void, MayaColors.DeepNavy)))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                FloatingGlassBar(
                    activeTab = state.activeTab,
                    onSelect = { tab -> state = state.copy(activeTab = tab) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.activeTab) {
                    MayaTab.HOME -> HomeScreen(
                        state = state,
                        onTriggerExpression = { expr ->
                            state = state.copy(expression = expr)
                        },
                        onToggleMute = {
                            val next = !state.isMicMuted
                            geminiClient.setMuted(next)
                            state = state.copy(
                                isMicMuted = next,
                                liveCaption = if (next) "Muted" else if (state.isLiveConnected) "Listening..." else ""
                            )
                        },
                        onRetryConnect = { startLiveSession() }
                    )

                    MayaTab.CHAT -> ChatScreen(
                        state = state,
                        onSendMessage = { handleChat(it) },
                        onNewChat = {
                            val fresh = ChatThread()
                            val next = listOf(fresh) + state.threads
                            store.saveThreads(next)
                            state = state.copy(threads = next, activeThreadId = fresh.id)
                        },
                        onSelectThread = { id -> state = state.copy(activeThreadId = id) },
                        onDeleteThread = { id ->
                            val filtered = state.threads.filterNot { it.id == id }
                            val safe = if (filtered.isEmpty()) listOf(ChatThread()) else filtered
                            store.saveThreads(safe)
                            state = state.copy(threads = safe, activeThreadId = safe.first().id)
                        },
                        onJumpToLiveMic = {
                            state = state.copy(activeTab = MayaTab.HOME)
                            if (!state.isLiveConnected) startLiveSession()
                        },
                        onOpenWhiteboard = {
                            state = state.copy(whiteboard = state.whiteboard.copy(visible = true))
                        }
                    )

                    MayaTab.MEMORY -> MemoryScreen(
                        memories = state.memories,
                        onAddMemory = { fact ->
                            val next = state.memories + MemoryItem(fact = fact)
                            store.saveMemories(next)
                            state = state.copy(memories = next)
                        },
                        onDeleteMemory = { id ->
                            val next = state.memories.filterNot { it.id == id }
                            store.saveMemories(next)
                            state = state.copy(memories = next)
                        }
                    )

                    MayaTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onSaveName = { n ->
                            val clean = n.ifBlank { "Maya" }
                            store.saveName(clean)
                            state = state.copy(assistantName = clean)
                        },
                        onSelectCharacter = { ch ->
                            store.saveCharacter(ch)
                            state = state.copy(selectedCharacter = ch)
                        },
                        onSelectVoice = { v ->
                            store.saveVoice(v)
                            state = state.copy(selectedVoice = v)
                        },
                        onSaveApiKey = { k ->
                            store.saveApiKey(k)
                            state = state.copy(apiKey = k)
                            if (k.isNotBlank()) startLiveSession()
                        },
                        onSaveLiveModel = { m ->
                            val clean = m.ifBlank { "models/gemini-2.5-flash-native-audio-preview-09-2025" }
                            store.saveLiveModel(clean)
                            state = state.copy(liveModel = clean)
                        },
                        onSaveRepo = { r ->
                            store.saveRepo(r)
                            state = state.copy(githubRepo = r)
                        },
                        onToggleProtectedApp = { pkg ->
                            state = state.copy(
                                protectedApps = state.protectedApps.map {
                                    if (it.packageName == pkg) it.copy(blocked = !it.blocked) else it
                                }
                            )
                        },
                        onCheckUpdates = {
                            val repo = state.githubRepo
                            if (repo.isBlank() || !repo.contains("/")) {
                                state = state.copy(updateStatus = "Enter username/repo")
                            } else {
                                scope.launch {
                                    state = state.copy(updateStatus = "Checking...")
                                    state = state.copy(updateStatus = checkRelease(repo))
                                }
                            }
                        }
                    )
                }
            }
        }

        // On-demand floating Whiteboard modal
        WhiteboardOverlay(
            state = state.whiteboard,
            onAskTopic = { explainOnWhiteboard(it) },
            onClose = { state = state.copy(whiteboard = state.whiteboard.copy(visible = false)) }
        )
    }
}

@Composable
private fun FloatingGlassBar(
    activeTab: MayaTab,
    onSelect: (MayaTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xEE0B1022))
                .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarItem(MayaTab.HOME, Icons.Rounded.AutoAwesome, activeTab == MayaTab.HOME) { onSelect(MayaTab.HOME) }
            BarItem(MayaTab.CHAT, Icons.Rounded.ChatBubbleOutline, activeTab == MayaTab.CHAT) { onSelect(MayaTab.CHAT) }
            BarItem(MayaTab.MEMORY, Icons.Rounded.Psychology, activeTab == MayaTab.MEMORY) { onSelect(MayaTab.MEMORY) }
            BarItem(MayaTab.SETTINGS, Icons.Rounded.Settings, activeTab == MayaTab.SETTINGS) { onSelect(MayaTab.SETTINGS) }
        }
    }
}

@Composable
private fun BarItem(tab: MayaTab, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) MayaColors.Cyan.copy(alpha = 0.16f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.label,
            tint = if (selected) MayaColors.Cyan else MayaColors.TextMuted,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = tab.label,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MayaColors.Cyan else MayaColors.TextMuted
        )
    }
}

private suspend fun checkRelease(repo: String): String = withContext(Dispatchers.IO) {
    try {
        val client = OkHttpClient()
        val req = Request.Builder()
            .url("https://api.github.com/repos/$repo/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@withContext "No release yet (${res.code})"
            val tag = JSONObject(res.body?.string().orEmpty()).optString("tag_name", "unknown")
            "Latest: $tag (current: v1.1.0)"
        }
    } catch (e: Exception) {
        "Check failed"
    }
}
