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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.maya.companion.ui.state.FemaleVoice
import com.maya.companion.ui.state.MayaCharacter
import com.maya.companion.ui.state.MayaUiState
import com.maya.companion.ui.theme.MayaColors

@Composable
fun SettingsScreen(
    state: MayaUiState,
    onSaveName: (String) -> Unit,
    onSelectCharacter: (MayaCharacter) -> Unit,
    onSelectVoice: (FemaleVoice) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onSaveGithubRepo: (String) -> Unit,
    onToggleProtectedApp: (String) -> Unit,
    onCheckUpdates: () -> Unit
) {
    val scroll = rememberScrollState()
    var nameInput by remember(state.assistantName) { mutableStateOf(state.assistantName) }
    var apiKeyInput by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var repoInput by remember(state.githubRepo) { mutableStateOf(state.githubRepo) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        // Assistant Name
        GlassSectionCard(title = "Assistant Name") {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                singleLine = true,
                placeholder = { Text("Maya") },
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryGlassButton("Save Name") { onSaveName(nameInput.trim()) }
        }

        // Character Selector
        GlassSectionCard(title = "3D Companion Character") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MayaCharacter.entries.forEach { character ->
                    val selected = character == state.selectedCharacter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) MayaColors.PrimaryCyan else MayaColors.GlassSurface)
                            .clickable { onSelectCharacter(character) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = character.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MayaColors.Background else MayaColors.TextPrimary
                        )
                    }
                }
            }
        }

        // Female Voice Picker
        GlassSectionCard(title = "Female Voice (Gemini Live)") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FemaleVoice.entries.forEach { voice ->
                    val selected = voice == state.selectedVoice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) MayaColors.PrimaryViolet.copy(alpha = 0.28f) else MayaColors.GlassSurface)
                            .border(
                                1.dp,
                                if (selected) MayaColors.PrimaryCyan else MayaColors.GlassBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectVoice(voice) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = voice.label, style = MaterialTheme.typography.titleMedium)
                            Text(text = voice.vibe, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (selected) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = MayaColors.PrimaryCyan
                            )
                        }
                    }
                }
            }
        }

        // Gemini API Key
        GlassSectionCard(title = "Gemini API Key (Google AI Studio)") {
            Text(
                text = "Stored only on your phone — never uploaded anywhere else.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("Paste AIza... key") },
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryGlassButton("Save API Key") { onSaveApiKey(apiKeyInput.trim()) }
        }

        // Banking & UPI Privacy Blacklist
        GlassSectionCard(title = "Banking & UPI Privacy Shield") {
            Text(
                text = "Screen reading pauses automatically whenever a protected app is open.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            state.protectedApps.forEach { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = app.displayName, style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = app.blocked,
                        onCheckedChange = { onToggleProtectedApp(app.packageName) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MayaColors.Background,
                            checkedTrackColor = MayaColors.MintGreen
                        )
                    )
                }
            }
        }

        // 1-Tap GitHub Releases Auto-Updater
        GlassSectionCard(title = "Auto-Updates (GitHub Releases)") {
            Text(text = state.updateStatus, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = repoInput,
                onValueChange = { repoInput = it },
                singleLine = true,
                placeholder = { Text("username/maya-android") },
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            PrimaryGlassButton("Save Repo & Check Updates") {
                onSaveGithubRepo(repoInput.trim())
                onCheckUpdates()
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}

@Composable
private fun GlassSectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MayaColors.GlassCard)
            .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MayaColors.PrimaryCyan
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun PrimaryGlassButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MayaColors.PrimaryCyan)
            .clickable { onClick() }
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF060913)
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MayaColors.GlassSurface,
    unfocusedContainerColor = MayaColors.GlassSurface,
    focusedBorderColor = MayaColors.PrimaryCyan,
    unfocusedBorderColor = MayaColors.GlassBorder,
    focusedTextColor = MayaColors.TextPrimary,
    unfocusedTextColor = MayaColors.TextPrimary
)
