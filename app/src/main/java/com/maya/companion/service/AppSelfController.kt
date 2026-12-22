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
        val triggerExpression: MayaExpression? = null
    ) : SelfActionResult
}

/**
 * Lets Maya control her own screens, 3D characters, animations, and voice
 * directly from natural text or voice commands.
 */
object AppSelfController {

    fun tryHandle(rawInput: String, assistantName: String): SelfActionResult {
        val text = rawInput.lowercase().trim()

        // Screen navigation commands
        if (text.contains("open setting") || text.contains("go to setting") || text == "settings") {
            return SelfActionResult.Handled(
                reply = "Opening Settings for you right now.",
                navigateTo = MayaTab.SETTINGS
            )
        }
        if (text.contains("open board") || text.contains("teacher board") || text.contains("osi")) {
            return SelfActionResult.Handled(
                reply = "Opening the Teacher Board with the visual flowchart!",
                navigateTo = MayaTab.BOARD
            )
        }
        if (text.contains("open home") || text.contains("go home")) {
            return SelfActionResult.Handled(
                reply = "Heading back to the main stage.",
                navigateTo = MayaTab.HOME
            )
        }
        if (text.contains("open chat")) {
            return SelfActionResult.Handled(
                reply = "Opening our chat window.",
                navigateTo = MayaTab.CHAT
            )
        }

        // Single-word character switches
        if (text.contains("boo")) {
            return SelfActionResult.Handled(
                reply = "Switched to Boo! Ready to float around.",
                switchCharacter = MayaCharacter.BOO,
                triggerExpression = MayaExpression.WAVE
            )
        }
        if (text.contains("cloud")) {
            return SelfActionResult.Handled(
                reply = "Cloud is here! Feeling light and breezy.",
                switchCharacter = MayaCharacter.CLOUD,
                triggerExpression = MayaExpression.WAVE
            )
        }
        if (text.contains("mochi")) {
            return SelfActionResult.Handled(
                reply = "Mochi reporting in! Boop boop.",
                switchCharacter = MayaCharacter.MOCHI,
                triggerExpression = MayaExpression.WINK
            )
        }
        if (text.contains("star")) {
            return SelfActionResult.Handled(
                reply = "Star is shining! Watch this spin.",
                switchCharacter = MayaCharacter.STAR,
                triggerExpression = MayaExpression.SPIN
            )
        }

        // Female voice switching
        if (text.contains("aoede")) {
            return SelfActionResult.Handled(
                reply = "Switched my voice to Aoede — warm and breezy.",
                switchVoice = FemaleVoice.AOEDE
            )
        }
        if (text.contains("kore")) {
            return SelfActionResult.Handled(
                reply = "Switched my voice to Kore — bright and friendly.",
                switchVoice = FemaleVoice.KORE
            )
        }
        if (text.contains("leda")) {
            return SelfActionResult.Handled(
                reply = "Switched my voice to Leda — soft and playful.",
                switchVoice = FemaleVoice.LEDA
            )
        }
        if (text.contains("zephyr")) {
            return SelfActionResult.Handled(
                reply = "Switched my voice to Zephyr — calm and natural.",
                switchVoice = FemaleVoice.ZEPHYR
            )
        }

        // Playful character reactions
        if (text.contains("spin") || text.contains("flip")) {
            return SelfActionResult.Handled(
                reply = "Wheee! Doing a full spin for you!",
                triggerExpression = MayaExpression.SPIN,
                navigateTo = MayaTab.HOME
            )
        }
        if (text.contains("wink")) {
            return SelfActionResult.Handled(
                reply = "Wink! Just for you.",
                triggerExpression = MayaExpression.WINK,
                navigateTo = MayaTab.HOME
            )
        }
        if (text.contains("silly") || text.contains("tongue") || text.contains("funny")) {
            return SelfActionResult.Handled(
                reply = "Blehhh! How's that funny face?",
                triggerExpression = MayaExpression.TONGUE,
                navigateTo = MayaTab.HOME
            )
        }
        if (text.contains("wave") || text == "hi" || text == "hello") {
            return SelfActionResult.Handled(
                reply = "Hey! $assistantName here — what are we doing today?",
                triggerExpression = MayaExpression.WAVE
            )
        }

        return SelfActionResult.NotAnAction
    }
}
