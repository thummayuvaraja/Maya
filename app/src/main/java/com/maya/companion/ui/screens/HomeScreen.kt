package com.maya.companion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maya.companion.ui.components.CharacterStage
import com.maya.companion.ui.state.MayaExpression
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.theme.MayaColors

/**
 * Pure, minimal Jarvis-style center stage:
 * ZERO cluttered chip rows, ZERO voice-name labels, ZERO giant stop button.
 */
@Composable
fun HomeScreen(
    state: MayaUiState,
    onTriggerExpression: (MayaExpression) -> Unit,
    onToggleMute: () -> Unit,
    onRetryConnect: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {

        // Minimal floating top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onRetryConnect() }
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                state.isLiveConnected && !state.isMicMuted -> MayaColors.Cyan
                                state.isMicMuted -> MayaColors.Gold
                                else -> MayaColors.TextMuted
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.assistantName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MayaColors.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MayaColors.Glass)
                    .border(1.dp, MayaColors.GlassBorder, CircleShape)
                    .clickable { onToggleMute() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = "Mute",
                    tint = if (state.isMicMuted) MayaColors.Gold else MayaColors.Cyan,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Center Jarvis + Armless Floating Boo Stage
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CharacterStage(
                character = state.selectedCharacter,
                expression = state.expression,
                voiceLevel = state.voiceLevel,
                isLive = state.isLiveConnected && !state.isMicMuted,
                onTap = { onTriggerExpression(MayaExpression.WINK) },
                onDoubleTap = { onTriggerExpression(MayaExpression.TONGUE) },
                onLongPress = { onTriggerExpression(MayaExpression.SPIN) },
                stageSize = 326.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(
                visible = state.liveCaption.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = state.liveCaption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MayaColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 36.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MayaColors.Surface.copy(alpha = 0.65f))
                        .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}
