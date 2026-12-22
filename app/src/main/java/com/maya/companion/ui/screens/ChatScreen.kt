package com.maya.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.theme.MayaColors

@Composable
fun ChatScreen(
    state: MayaUiState,
    onSendMessage: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectThread: (String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onJumpToLiveMic: () -> Unit,
    onOpenWhiteboard: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val messages = state.activeThread.messages

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            // Ultra-clean top bar (no noisy helper text)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.assistantName,
                    fontSize = 21.sp,
                    color = MayaColors.TextPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopIconPill(Icons.Rounded.Draw, "Whiteboard") { onOpenWhiteboard() }
                    TopIconPill(Icons.Rounded.History, "History") { showHistory = true }
                    TopIconPill(Icons.Rounded.Add, "New Chat") { onNewChat() }
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                        bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                    )
                                )
                                .background(
                                    if (msg.isUser) Brush.linearGradient(listOf(MayaColors.Cyan, MayaColors.Violet))
                                    else Brush.linearGradient(listOf(MayaColors.SurfaceElevated, MayaColors.SurfaceElevated))
                                )
                                .border(
                                    1.dp,
                                    if (msg.isUser) Color.Transparent else MayaColors.GlassBorder,
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                        bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (msg.isUser) MayaColors.Void else MayaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Clean floating composer with INLINE Mic icon + Send icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MayaColors.SurfaceElevated)
                    .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(28.dp))
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (draft.isEmpty()) {
                        Text(
                            text = "Message...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MayaColors.TextMuted
                        )
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        textStyle = TextStyle(color = MayaColors.TextPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(MayaColors.Cyan),
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Inline Mic inside composer bar
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { onJumpToLiveMic() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Live voice",
                        tint = MayaColors.Cyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank()) Brush.linearGradient(listOf(MayaColors.Cyan, MayaColors.Violet))
                            else Brush.linearGradient(listOf(MayaColors.Glass, MayaColors.Glass))
                        )
                        .clickable {
                            val clean = draft.trim()
                            if (clean.isNotEmpty()) {
                                onSendMessage(clean)
                                draft = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank()) MayaColors.Void else MayaColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Slide-over Chat History sheet (separate from Memory!)
        if (showHistory) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showHistory = false }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.80f)
                        .fillMaxSize()
                        .background(MayaColors.DeepNavy)
                        .border(1.dp, MayaColors.GlassBorder)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("History", style = MaterialTheme.typography.headlineMedium)
                        TopIconPill(Icons.Rounded.Close, "Close") { showHistory = false }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.threads, key = { it.id }) { thread ->
                            val active = thread.id == state.activeThread.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) MayaColors.Cyan.copy(alpha = 0.16f) else MayaColors.Surface)
                                    .border(
                                        1.dp,
                                        if (active) MayaColors.Cyan else MayaColors.GlassBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onSelectThread(thread.id)
                                        showHistory = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = thread.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                if (state.threads.size > 1) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MayaColors.TextMuted,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onDeleteThread(thread.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopIconPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MayaColors.Glass)
            .border(1.dp, MayaColors.GlassBorder, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = MayaColors.TextPrimary, modifier = Modifier.size(19.dp))
    }
}
