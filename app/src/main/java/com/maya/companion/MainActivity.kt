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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.maya.companion.ui.screens.ChatScreen
import com.maya.companion.ui.screens.HomeScreen
import com.maya.companion.ui.screens.SettingsScreen
import com.maya.companion.ui.screens.TeacherBoardScreen
import com.maya.companion.ui.state.ChatMessage
import com.maya.companion.ui.state.MayaExpression
import com.maya.companion.ui.state.MayaPrefs
import com.maya.companion.ui.state.MayaTab
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.theme.MayaColors
import com.maya.companion.ui.theme.MayaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.UUID

class MainActivity : ComponentActivity() {

    private val geminiClient = GeminiLiveClient()
    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Request maximum supported refresh rate (up to 144Hz on OPPO K14 Plus)
        requestHighestRefreshRate()

        val prefs = MayaPrefs(this)

        setContent {
            MayaTheme {
                MayaRoot(
                    prefs = prefs,
                    geminiClient = geminiClient,
                    ensureMicPermission = { ensureMicPermission() }
                )
            }
        }
    }

    private fun requestHighestRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val supportedModes = display?.supportedModes ?: return
            val maxMode = supportedModes.maxByOrNull { it.refreshRate } ?: return
            val params = window.attributes
            params.preferredDisplayModeId = maxMode.modeId
            window.attributes = params
        }
    }

    private fun ensureMicPermission(): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        return granted
    }

    override fun onDestroy() {
        geminiClient.disconnectLive()
        super.onDestroy()
    }
}

@Composable
private fun MayaRoot(
    prefs: MayaPrefs,
    geminiClient: GeminiLiveClient,
    ensureMicPermission: () -> Boolean
) {
    val scope = rememberCoroutineScope()
    var state by remember {
        mutableStateOf(
            MayaUiState(
                assistantName = prefs.loadAssistantName(),
                selectedCharacter = prefs.loadCharacter(),
                selectedVoice = prefs.loadVoice(),
                apiKey = prefs.loadApiKey(),
                githubRepo = prefs.loadGithubRepo()
            )
        )
    }

    fun handleUserMessage(rawText: String) {
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = rawText,
            timestampLabel = "Now"
        )
        state = state.copy(
            messages = state.messages + userMsg,
            expression = MayaExpression.THINKING
        )

        when (val result = AppSelfController.tryHandle(rawText, state.assistantName)) {
            is SelfActionResult.Handled -> {
                result.switchCharacter?.let { prefs.saveCharacter(it) }
                result.switchVoice?.let { prefs.saveVoice(it) }
                val botMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = result.reply,
                    timestampLabel = "Now"
                )
                state = state.copy(
                    activeTab = result.navigateTo ?: state.activeTab,
                    selectedCharacter = result.switchCharacter ?: state.selectedCharacter,
                    selectedVoice = result.switchVoice ?: state.selectedVoice,
                    expression = result.triggerExpression ?: MayaExpression.WAVE,
                    liveCaption = result.reply,
                    messages = state.messages + botMsg
                )
            }
            SelfActionResult.NotAnAction -> {
                scope.launch {
                    val reply = geminiClient.sendChatMessage(
                        apiKey = state.apiKey,
                        assistantName = state.assistantName,
                        prompt = rawText
                    )
                    val botMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = reply,
                        timestampLabel = "Now"
                    )
                    state = state.copy(
                        expression = MayaExpression.SPEAKING,
                        liveCaption = reply.take(110),
                        messages = state.messages + botMsg
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MayaColors.Background, MayaColors.BackgroundBottom)
                )
            )
            .statusBarsPadding()
    ) {
        when (state.activeTab) {
            MayaTab.HOME -> HomeScreen(
                state = state,
                onSelectCharacter = { character ->
                    prefs.saveCharacter(character)
                    state = state.copy(
                        selectedCharacter = character,
                        expression = MayaExpression.WAVE,
                        liveCaption = "Hi! I'm ${character.displayName} — tap, double-tap, or hold me!"
                    )
                },
                onTriggerExpression = { expr ->
                    val caption = when (expr) {
                        MayaExpression.WINK -> "Wink! Feeling playful today."
                        MayaExpression.TONGUE -> "Blehhh! Did that make you smile?"
                        MayaExpression.SPIN -> "Wheee! Full 360 spin!"
                        MayaExpression.WAVE -> "Hey there! Ready whenever you are."
                        else -> state.liveCaption
                    }
                    state = state.copy(expression = expr, liveCaption = caption)
                },
                onToggleMic = {
                    if (state.isListening) {
                        geminiClient.disconnectLive()
                        state = state.copy(
                            isListening = false,
                            isLiveConnected = false,
                            expression = MayaExpression.IDLE,
                            statusNote = "Ready",
                            liveCaption = "Voice paused. Tap mic anytime!"
                        )
                    } else {
                        ensureMicPermission()
                        state = state.copy(
                            isListening = true,
                            expression = MayaExpression.LISTENING,
                            statusNote = "Connecting"
                        )
                        geminiClient.connectLive(
                            apiKey = state.apiKey,
                            voiceName = state.selectedVoice.id,
                            assistantName = state.assistantName
                        ) { connected, caption ->
                            // Always marshal WebSocket callbacks onto the Main thread
                            scope.launch(Dispatchers.Main) {
                                state = state.copy(
                                    isLiveConnected = connected,
                                    isListening = connected,
                                    statusNote = if (connected) "Live" else "Ready",
                                    expression = if (connected) MayaExpression.LISTENING else MayaExpression.IDLE,
                                    liveCaption = caption
                                )
                            }
                        }
                    }
                },
                onNavigate = { tab -> state = state.copy(activeTab = tab) }
            )

            MayaTab.CHAT -> ChatScreen(
                state = state,
                onSendMessage = { handleUserMessage(it) }
            )

            MayaTab.BOARD -> TeacherBoardScreen(
                assistantName = state.assistantName,
                onAskDoubt = { prompt ->
                    state = state.copy(activeTab = MayaTab.CHAT)
                    handleUserMessage(prompt)
                }
            )

            MayaTab.SETTINGS -> SettingsScreen(
                state = state,
                onSaveName = { name ->
                    val clean = name.ifBlank { "Maya" }
                    prefs.saveAssistantName(clean)
                    state = state.copy(assistantName = clean, liveCaption = "Name updated to $clean!")
                },
                onSelectCharacter = { character ->
                    prefs.saveCharacter(character)
                    state = state.copy(selectedCharacter = character)
                },
                onSelectVoice = { voice ->
                    prefs.saveVoice(voice)
                    state = state.copy(selectedVoice = voice)
                },
                onSaveApiKey = { key ->
                    prefs.saveApiKey(key)
                    state = state.copy(
                        apiKey = key,
                        statusNote = if (key.isNotBlank()) "Key Saved" else "Ready"
                    )
                },
                onSaveGithubRepo = { repo ->
                    prefs.saveGithubRepo(repo)
                    state = state.copy(githubRepo = repo)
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
                        state = state.copy(updateStatus = "Enter repo as username/repo-name first.")
                    } else {
                        scope.launch {
                            state = state.copy(updateStatus = "Checking GitHub Releases...")
                            val result = checkGithubLatestRelease(repo)
                            state = state.copy(updateStatus = result)
                        }
                    }
                }
            )
        }

        // Floating Glass Bottom Navigation Bar (safe above OPPO gesture bar)
        FloatingBottomNav(
            activeTab = state.activeTab,
            onSelect = { tab -> state = state.copy(activeTab = tab) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun FloatingBottomNav(
    activeTab: MayaTab,
    onSelect: (MayaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xE610162A))
            .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(28.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(MayaTab.HOME, Icons.Rounded.Home, activeTab == MayaTab.HOME) { onSelect(MayaTab.HOME) }
        NavItem(MayaTab.CHAT, Icons.Rounded.ChatBubbleOutline, activeTab == MayaTab.CHAT) { onSelect(MayaTab.CHAT) }
        NavItem(MayaTab.BOARD, Icons.Rounded.AutoAwesome, activeTab == MayaTab.BOARD) { onSelect(MayaTab.BOARD) }
        NavItem(MayaTab.SETTINGS, Icons.Rounded.Settings, activeTab == MayaTab.SETTINGS) { onSelect(MayaTab.SETTINGS) }
    }
}

@Composable
private fun NavItem(
    tab: MayaTab,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) MayaColors.PrimaryCyan.copy(alpha = 0.2f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.label,
            tint = if (selected) MayaColors.PrimaryCyan else MayaColors.TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = tab.label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MayaColors.PrimaryCyan else MayaColors.TextMuted
        )
    }
}

private suspend fun checkGithubLatestRelease(repo: String): String = withContext(Dispatchers.IO) {
    try {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("https://api.github.com/repos/$repo/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .build()
        client.newCall(request).execute().use { res ->
            if (!res.isSuccessful) return@withContext "No published release found yet (${res.code})."
            val json = JSONObject(res.body?.string().orEmpty())
            val tag = json.optString("tag_name", "unknown")
            "Latest release on GitHub: $tag (current: v1.0.0)"
        }
    } catch (e: Exception) {
        "Update check failed: ${e.localizedMessage ?: "check internet"}"
    }
}
