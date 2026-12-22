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
    onSaveLiveModel: (String) -> Unit,
    onSaveRepo: (String) -> Unit,
    onToggleProtectedApp: (String) -> Unit,
    onCheckUpdates: () -> Unit
) {
    val scroll = rememberScrollState()
    var nameInput by remember(state.assistantName) { mutableStateOf(state.assistantName) }
    var keyInput by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var modelInput by remember(state.liveModel) { mutableStateOf(state.liveModel) }
    var repoInput by remember(state.githubRepo) { mutableStateOf(state.githubRepo) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        SectionCard("Companion") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MayaCharacter.entries.forEach { ch ->
                    val selected = ch == state.selectedCharacter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MayaColors.Cyan else MayaColors.SurfaceElevated)
                            .clickable { onSelectCharacter(ch) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ch.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MayaColors.Void else MayaColors.TextPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                singleLine = true,
                label = { Text("Name") },
                colors = inputColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            AccentButton("Save Name") { onSaveName(nameInput.trim()) }
        }

        SectionCard("Female Voice") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FemaleVoice.entries.forEach { v ->
                    val selected = v == state.selectedVoice
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MayaColors.Violet else MayaColors.SurfaceElevated)
                            .clickable { onSelectVoice(v) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = v.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MayaColors.TextPrimary
                        )
                    }
                }
            }
        }

        SectionCard("Gemini Live API") {
            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("API Key") },
                colors = inputColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = modelInput,
                onValueChange = { modelInput = it },
                singleLine = true,
                label = { Text("Live Model") },
                colors = inputColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            AccentButton("Save & Connect") {
                onSaveApiKey(keyInput.trim())
                onSaveLiveModel(modelInput.trim())
            }
        }

        SectionCard("Privacy Shield") {
            state.protectedApps.forEach { app ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(app.displayName, style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = app.blocked,
                        onCheckedChange = { onToggleProtectedApp(app.packageName) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MayaColors.Void,
                            checkedTrackColor = MayaColors.Mint
                        )
                    )
                }
            }
        }

        SectionCard("Updates") {
            Text(state.updateStatus, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = repoInput,
                onValueChange = { repoInput = it },
                singleLine = true,
                label = { Text("GitHub Repo") },
                colors = inputColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            AccentButton("Check Updates") {
                onSaveRepo(repoInput.trim())
                onCheckUpdates()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MayaColors.Surface)
            .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MayaColors.Cyan)
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun AccentButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MayaColors.Cyan)
            .clickable { onClick() }
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MayaColors.Void)
    }
}

@Composable
private fun inputColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MayaColors.SurfaceElevated,
    unfocusedContainerColor = MayaColors.SurfaceElevated,
    focusedBorderColor = MayaColors.Cyan,
    unfocusedBorderColor = MayaColors.GlassBorder,
    focusedTextColor = MayaColors.TextPrimary,
    unfocusedTextColor = MayaColors.TextPrimary
)
