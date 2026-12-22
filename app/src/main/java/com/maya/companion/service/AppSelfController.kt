package com.maya.companion.service

import com.maya.companion.ui.state.FemaleVoice
import com.maya.companion.ui.state.MayaCharacter
import com.maya.companion.ui.state.MayaExpression
import com.maya.companion.ui.state.MayaTab

sealed interface SelfActionResult {
    data object NotAnAction : SelfActionResult
    data class Handled(
        val reply: String,
        val navigateTo: MayaTab? = null,
        val switchCharacter: MayaCharacter? = null,
        val switchVoice: FemaleVoice? = null,
        val triggerExpression: MayaExpression? = null,
        val saveMemoryFact: String? = null
    ) : SelfActionResult
}

object AppSelfController {

    fun tryHandle(rawInput: String): SelfActionResult {
        val text = rawInput.trim()
        val lower = text.lowercase()

        // Explicit memory saving ("remember that ...")
        if (lower.startsWith("remember that ") || lower.startsWith("remember ")) {
            val fact = text.replaceFirst(Regex("(?i)^remember( that)?\\s+"), "").trim()
            if (fact.isNotEmpty()) {
                return SelfActionResult.Handled(
                    reply = "Saved to my memory: $fact",
                    saveMemoryFact = fact
                )
            }
        }

        // App navigation
        if (lower.contains("open setting") || lower == "settings") {
            return SelfActionResult.Handled("Opening Settings.", navigateTo = MayaTab.SETTINGS)
        }
        if (lower.contains("open memory") || lower == "memory") {
            return SelfActionResult.Handled("Opening Memory.", navigateTo = MayaTab.MEMORY)
        }
        if (lower.contains("open home") || lower == "home") {
            return SelfActionResult.Handled("Back home.", navigateTo = MayaTab.HOME)
        }
        if (lower.contains("open chat")) {
            return SelfActionResult.Handled("Opening Chat.", navigateTo = MayaTab.CHAT)
        }

        // Single-word character switches
        if (lower == "boo" || lower.contains("switch to boo") || lower.contains("change to boo")) {
            return SelfActionResult.Handled(
                "Switched to Boo.",
                switchCharacter = MayaCharacter.BOO,
                triggerExpression = MayaExpression.WAVE
            )
        }
        if (lower == "cloud" || lower.contains("switch to cloud") || lower.contains("change to cloud")) {
            return SelfActionResult.Handled(
                "Switched to Cloud.",
                switchCharacter = MayaCharacter.CLOUD,
                triggerExpression = MayaExpression.WAVE
            )
        }
        if (lower == "mochi" || lower.contains("switch to mochi") || lower.contains("change to mochi")) {
            return SelfActionResult.Handled(
                "Switched to Mochi.",
                switchCharacter = MayaCharacter.MOCHI,
                triggerExpression = MayaExpression.WINK
            )
        }
        if (lower == "star" || lower.contains("switch to star") || lower.contains("change to star")) {
            return SelfActionResult.Handled(
                "Switched to Star.",
                switchCharacter = MayaCharacter.STAR,
                triggerExpression = MayaExpression.SPIN
            )
        }

        // Female voices
        FemaleVoice.entries.firstOrNull { lower.contains("voice to ${it.id.lowercase()}") || lower.contains("use ${it.id.lowercase()}") }?.let { v ->
            return SelfActionResult.Handled("Voice switched to ${v.label}.", switchVoice = v)
        }

        // Expressions
        if (lower.contains("spin") || lower.contains("flip")) {
            return SelfActionResult.Handled("Spinning!", triggerExpression = MayaExpression.SPIN, navigateTo = MayaTab.HOME)
        }
        if (lower.contains("wink")) {
            return SelfActionResult.Handled("Wink!", triggerExpression = MayaExpression.WINK, navigateTo = MayaTab.HOME)
        }
        if (lower.contains("tongue") || lower.contains("silly") || lower.contains("funny")) {
            return SelfActionResult.Handled("Blehhh!", triggerExpression = MayaExpression.TONGUE, navigateTo = MayaTab.HOME)
        }

        return SelfActionResult.NotAnAction
    }
}
