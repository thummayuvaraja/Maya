package com.maya.companion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maya.companion.ui.state.WhiteboardState
import com.maya.companion.ui.theme.MayaColors
import kotlinx.coroutines.delay

/**
 * On-demand floating Whiteboard sheet — zero hardcoded lessons.
 * Animates AI explanations line-by-line like a real teacher writing on a board.
 */
@Composable
fun WhiteboardOverlay(
    state: WhiteboardState,
    onAskTopic: (String) -> Unit,
    onClose: () -> Unit
) {
    var topicDraft by remember { mutableStateOf("") }
    var visibleSteps by remember(state.steps) { mutableIntStateOf(0) }

    LaunchedEffect(state.visible, state.steps) {
        if (state.visible && state.steps.isNotEmpty()) {
            visibleSteps = 0
            for (i in 1..state.steps.size) {
                delay(380)
                visibleSteps = i
            }
        }
    }

    AnimatedVisibility(
        visible = state.visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0A0F1F))
                    .border(1.dp, MayaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.title.isNotBlank()) state.title else "Whiteboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = MayaColors.Cyan
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MayaColors.Glass)
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, "Close", tint = MayaColors.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.steps.isEmpty()) {
                        Text(
                            text = "Ask any topic below — I'll write it out step by step.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        state.steps.take(visibleSteps).forEachIndexed { idx, line ->
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MayaColors.SurfaceElevated)
                                        .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                if (idx < state.steps.lastIndex && idx < visibleSteps - 1) {
                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text("↓", color = MayaColors.Cyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = topicDraft,
                        onValueChange = { topicDraft = it },
                        placeholder = { Text("Topic to explain...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MayaColors.Surface,
                            unfocusedContainerColor = MayaColors.Surface,
                            focusedBorderColor = MayaColors.Cyan,
                            unfocusedBorderColor = MayaColors.GlassBorder,
                            focusedTextColor = MayaColors.TextPrimary,
                            unfocusedTextColor = MayaColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MayaColors.Cyan)
                            .clickable {
                                val t = topicDraft.trim()
                                if (t.isNotEmpty()) {
                                    onAskTopic(t)
                                    topicDraft = ""
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 15.dp)
                    ) {
                        Text("Go", color = MayaColors.Void, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
