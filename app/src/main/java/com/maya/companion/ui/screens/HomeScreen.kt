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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maya.companion.ui.components.CharacterStage
import com.maya.companion.ui.state.MayaCharacter
import com.maya.companion.ui.state.MayaExpression
import com.maya.companion.ui.state.MayaTab
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.theme.MayaColors

@Composable
fun HomeScreen(
    state: MayaUiState,
    onSelectCharacter: (MayaCharacter) -> Unit,
    onTriggerExpression: (MayaExpression) -> Unit,
    onToggleMic: () -> Unit,
    onNavigate: (MayaTab) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top glass header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = state.assistantName,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "${state.selectedCharacter.displayName} • ${state.selectedVoice.label} voice",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MayaColors.PrimaryCyan
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (state.isLiveConnected) MayaColors.MintGreen.copy(alpha = 0.2f)
                        else MayaColors.GlassSurface
                    )
                    .border(
                        1.dp,
                        if (state.isLiveConnected) MayaColors.MintGreen.copy(alpha = 0.6f)
                        else MayaColors.GlassBorder,
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (state.isLiveConnected) "Live" else state.statusNote,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isLiveConnected) MayaColors.MintGreen else MayaColors.TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Floating 3D-shaded Character Stage
        CharacterStage(
            character = state.selectedCharacter,
            expression = state.expression,
            onTap = { onTriggerExpression(MayaExpression.WINK) },
            onDoubleTap = { onTriggerExpression(MayaExpression.TONGUE) },
            onLongPress = { onTriggerExpression(MayaExpression.SPIN) },
            stageSize = 236.dp
        )

        // Live Caption Glass Pill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MayaColors.GlassSurface)
                .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = state.liveCaption,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Single-word Character Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MayaCharacter.entries.forEach { character ->
                val selected = character == state.selectedCharacter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) Brush.linearGradient(
                                listOf(MayaColors.PrimaryCyan, MayaColors.PrimaryViolet)
                            ) else Brush.linearGradient(
                                listOf(MayaColors.GlassSurface, MayaColors.GlassSurface)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) Color.Transparent else MayaColors.GlassBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectCharacter(character) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = character.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color(0xFF060913) else MayaColors.TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Playful Expression Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                MayaExpression.WAVE,
                MayaExpression.WINK,
                MayaExpression.TONGUE,
                MayaExpression.SPIN
            ).forEach { expr ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MayaColors.GlassCard)
                        .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(14.dp))
                        .clickable { onTriggerExpression(expr) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = expr.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MayaColors.TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Glowing Central Voice Button
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        if (state.isListening) listOf(MayaColors.BlushPink, MayaColors.AlertCoral)
                        else listOf(MayaColors.PrimaryCyan, MayaColors.PrimaryViolet)
                    )
                )
                .clickable { onToggleMic() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (state.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = if (state.isListening) "Stop voice" else "Start voice",
                tint = Color(0xFF060913),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (state.isListening) "Listening live... tap to stop" else "Tap to talk with ${state.assistantName}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Shortcut Glass Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MayaColors.GlassSurface)
                    .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(18.dp))
                    .clickable { onNavigate(MayaTab.CHAT) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = MayaColors.PrimaryCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open Chat",
                        style = MaterialTheme.typography.labelMedium,
                        color = MayaColors.TextPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MayaColors.GlassSurface)
                    .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(18.dp))
                    .clickable { onNavigate(MayaTab.BOARD) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MayaColors.WarmGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Teacher Board",
                        style = MaterialTheme.typography.labelMedium,
                        color = MayaColors.TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}
