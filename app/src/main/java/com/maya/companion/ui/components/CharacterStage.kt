package com.maya.companion.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maya.companion.ui.state.MayaCharacter
import com.maya.companion.ui.state.MayaExpression
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 144Hz GPU-accelerated floating companion stage with:
 * - Jarvis-style rotating orbital arc rings & drifting bokeh particles
 * - Audio-reactive halo driven by live mic/speaker voiceLevel (0f..1f)
 * - Armless, sculpted, glossy floating Boo wisp + Cloud, Mochi, and Star
 */
@Composable
fun CharacterStage(
    character: MayaCharacter,
    expression: MayaExpression,
    voiceLevel: Float,
    isLive: Boolean,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    stageSize: Dp = 320.dp
) {
    val loop = rememberInfiniteTransition(label = "jarvis_stage")

    val hover by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hover"
    )

    val foldWave by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "folds"
    )

    val orbitAngle by loop.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val reverseOrbit by loop.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rev_orbit"
    )

    val smoothLevel by animateFloatAsState(
        targetValue = voiceLevel.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "voice_lvl"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3400)
            isBlinking = true
            delay(130)
            isBlinking = false
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val springX by animateFloatAsState(dragX, spring(dampingRatio = 0.52f, stiffness = 260f), label = "dx")
    val springY by animateFloatAsState(dragY, spring(dampingRatio = 0.52f, stiffness = 260f), label = "dy")

    val spinDeg by animateFloatAsState(
        targetValue = if (expression == MayaExpression.SPIN) 360f else 0f,
        animationSpec = if (expression == MayaExpression.SPIN) {
            tween(680, easing = FastOutSlowInEasing)
        } else {
            tween(180)
        },
        label = "spin"
    )

    val tilt by animateFloatAsState(
        targetValue = when (expression) {
            MayaExpression.WINK -> -8f
            MayaExpression.THINKING -> 7f
            MayaExpression.TONGUE -> 5f
            else -> sin(foldWave) * 1.6f
        },
        animationSpec = spring(dampingRatio = 0.55f),
        label = "tilt"
    )

    val breathScale = 1f + sin(foldWave) * 0.018f + smoothLevel * 0.08f

    Box(
        modifier = modifier
            .size(stageSize)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { onDoubleTap() },
                    onLongPress = { onLongPress() }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { dragX = 0f; dragY = 0f },
                    onDragCancel = { dragX = 0f; dragY = 0f }
                ) { change, amt ->
                    change.consume()
                    dragX = (dragX + amt.x).coerceIn(-100f, 100f)
                    dragY = (dragY + amt.y).coerceIn(-70f, 70f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.48f

            val accent = when (character) {
                MayaCharacter.BOO -> Color(0xFF5CE1E6)
                MayaCharacter.CLOUD -> Color(0xFF7CC6FF)
                MayaCharacter.MOCHI -> Color(0xFFA78BFA)
                MayaCharacter.STAR -> Color(0xFFFFD166)
            }

            // Deep volumetric energy halo (pulses with real speech)
            val glowRadius = w * (0.43f + smoothLevel * 0.09f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = if (isLive) 0.28f + smoothLevel * 0.24f else 0.16f),
                        Color(0xFF8B7CFF).copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(cx, cy)
            )

            // Jarvis outer rotating segmented arc ring
            val outerR = w * (0.40f + smoothLevel * 0.035f)
            val outerRect = Size(outerR * 2f, outerR * 2f)
            val outerTL = Offset(cx - outerR, cy - outerR)
            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                drawArc(
                    color = accent.copy(alpha = 0.55f),
                    startAngle = 0f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = outerTL,
                    size = outerRect,
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent.copy(alpha = 0.28f),
                    startAngle = 120f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = outerTL,
                    size = outerRect,
                    style = Stroke(width = 1.6f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color(0xFF8B7CFF).copy(alpha = 0.50f),
                    startAngle = 270f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = outerTL,
                    size = outerRect,
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                )
            }

            // Inner counter-rotating Jarvis halo ring
            val innerR = w * (0.33f + smoothLevel * 0.05f)
            val innerRect = Size(innerR * 2f, innerR * 2f)
            val innerTL = Offset(cx - innerR, cy - innerR)
            rotate(degrees = reverseOrbit, pivot = Offset(cx, cy)) {
                drawArc(
                    color = Color.White.copy(alpha = if (isLive) 0.34f else 0.16f),
                    startAngle = 25f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = innerTL,
                    size = innerRect,
                    style = Stroke(width = 1.4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent.copy(alpha = 0.42f),
                    startAngle = 200f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = innerTL,
                    size = innerRect,
                    style = Stroke(width = 1.8f, cap = StrokeCap.Round)
                )
            }

            // Subtle drifting ambient starlight particles
            for (i in 0 until 8) {
                val a = (orbitAngle * 0.5f + i * 45f) * (PI / 180.0)
                val pr = w * (0.37f + (i % 3) * 0.045f)
                val px = cx + (cos(a) * pr).toFloat()
                val py = cy + (sin(a) * pr).toFloat()
                drawCircle(
                    color = (if (i % 2 == 0) accent else Color.White).copy(alpha = 0.35f + (i % 2) * 0.25f),
                    radius = if (i % 3 == 0) 3.2f else 2f,
                    center = Offset(px, py)
                )
            }
        }

        // Character layer with independent 3D spring drag, spin & breathing
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = springX
                    translationY = springY
                    rotationZ = tilt
                    rotationY = spinDeg
                    scaleX = breathScale
                    scaleY = breathScale
                    cameraDistance = 16f * density
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val floatY = (hover - 0.5f) * h * 0.055f
            val cy = h * 0.47f + floatY

            // Soft floating shadow underneath
            val shadowScale = 1f - hover * 0.16f
            drawOval(
                color = Color.Black.copy(alpha = 0.52f),
                topLeft = Offset(cx - w * 0.14f * shadowScale, h * 0.72f),
                size = Size(w * 0.28f * shadowScale, h * 0.042f * shadowScale)
            )

            when (character) {
                MayaCharacter.BOO -> drawArmlessBoo(cx, cy, w * 0.62f, foldWave)
                MayaCharacter.CLOUD -> drawSleekCloud(cx, cy, w * 0.62f)
                MayaCharacter.MOCHI -> drawSleekMochi(cx, cy, w * 0.60f, foldWave)
                MayaCharacter.STAR -> drawSleekStar(cx, cy, w * 0.60f)
            }

            drawExpressiveFace(
                cx = cx,
                cy = cy + w * 0.005f,
                scale = w / 340f,
                isBlinking = isBlinking,
                expression = expression,
                isDarkFace = character == MayaCharacter.MOCHI
            )
        }
    }
}

/**
 * Sleek, ARMLESS sculpted floating ghost wisp with animated translucent folds & rim lighting.
 */
private fun DrawScope.drawArmlessBoo(cx: Float, cy: Float, size: Float, phase: Float) {
    val r = size * 0.28f
    val w1 = sin(phase) * r * 0.08f
    val w2 = cos(phase * 1.1f) * r * 0.08f
    val w3 = sin(phase + 1.4f) * r * 0.07f

    val body = Path().apply {
        moveTo(cx - r * 0.90f, cy + r * 0.80f + w1)
        cubicTo(
            cx - r * 0.96f, cy - r * 0.08f,
            cx - r * 0.84f, cy - r * 1.08f,
            cx, cy - r * 1.08f
        )
        cubicTo(
            cx + r * 0.84f, cy - r * 1.08f,
            cx + r * 0.96f, cy - r * 0.08f,
            cx + r * 0.90f, cy + r * 0.80f - w1
        )
        // Smooth flowing armless bottom curtain folds
        quadraticTo(cx + r * 0.68f, cy + r * 1.16f + w2, cx + r * 0.44f, cy + r * 0.88f)
        quadraticTo(cx + r * 0.22f, cy + r * 1.20f - w3, cx, cy + r * 0.90f + w2)
        quadraticTo(cx - r * 0.22f, cy + r * 1.20f + w3, cx - r * 0.44f, cy + r * 0.88f)
        quadraticTo(cx - r * 0.68f, cy + r * 1.16f - w2, cx - r * 0.90f, cy + r * 0.80f + w1)
        close()
    }

    // Main volumetric porcelain gradient
    drawPath(
        path = body,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFEAF2FF),
                Color(0xFFC5D6F4),
                Color(0xFF93ACD8)
            ),
            center = Offset(cx - r * 0.30f, cy - r * 0.52f),
            radius = r * 2.05f
        )
    )

    // Subtle cool cyan rim highlight along silhouette
    drawPath(
        path = body,
        color = Color(0xFF5CE1E6).copy(alpha = 0.28f),
        style = Stroke(width = 2.6f)
    )

    // Vertical soft cloth fold shading lines for 3D depth
    drawLine(
        color = Color(0xFF9CB3DE).copy(alpha = 0.32f),
        start = Offset(cx - r * 0.38f, cy + r * 0.28f),
        end = Offset(cx - r * 0.44f, cy + r * 0.84f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF9CB3DE).copy(alpha = 0.32f),
        start = Offset(cx + r * 0.38f, cy + r * 0.28f),
        end = Offset(cx + r * 0.44f, cy + r * 0.84f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )

    // Glossy top-left studio specular sheen
    drawOval(
        color = Color.White.copy(alpha = 0.82f),
        topLeft = Offset(cx - r * 0.44f, cy - r * 0.84f),
        size = Size(r * 0.48f, r * 0.19f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = r * 0.08f,
        center = Offset(cx + r * 0.18f, cy - r * 0.72f)
    )
}

private fun DrawScope.drawSleekCloud(cx: Float, cy: Float, size: Float) {
    val r = size * 0.24f
    val brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFDCF2FF), Color(0xFF8CC4F7)),
        center = Offset(cx - r * 0.32f, cy - r * 0.4f),
        radius = r * 2.2f
    )
    drawCircle(brush, radius = r * 0.96f, center = Offset(cx, cy - r * 0.14f))
    drawCircle(brush, radius = r * 0.76f, center = Offset(cx - r * 0.82f, cy + r * 0.18f))
    drawCircle(brush, radius = r * 0.76f, center = Offset(cx + r * 0.82f, cy + r * 0.18f))
    drawCircle(brush, radius = r * 0.68f, center = Offset(cx - r * 0.38f, cy + r * 0.45f))
    drawCircle(brush, radius = r * 0.68f, center = Offset(cx + r * 0.38f, cy + r * 0.45f))
    drawOval(
        color = Color.White.copy(alpha = 0.78f),
        topLeft = Offset(cx - r * 0.48f, cy - r * 0.80f),
        size = Size(r * 0.54f, r * 0.20f)
    )
}

private fun DrawScope.drawSleekMochi(cx: Float, cy: Float, size: Float, phase: Float) {
    val r = size * 0.26f
    val antSway = sin(phase) * 5f
    drawLine(
        color = Color(0xFFD8DDF2),
        start = Offset(cx, cy - r * 0.78f),
        end = Offset(cx + antSway, cy - r * 1.24f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFF5CE1E6), radius = r * 0.16f, center = Offset(cx + antSway, cy - r * 1.28f))
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFECE9FF), Color(0xFFB5A4FA)),
            center = Offset(cx - r * 0.3f, cy - r * 0.42f),
            radius = r * 1.95f
        ),
        topLeft = Offset(cx - r * 1.02f, cy - r * 0.80f),
        size = Size(r * 2.04f, r * 1.62f),
        cornerRadius = CornerRadius(r * 0.74f, r * 0.74f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF161D36), Color(0xFF070A16))),
        topLeft = Offset(cx - r * 0.80f, cy - r * 0.48f),
        size = Size(r * 1.60f, r * 0.98f),
        cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
    )
}

private fun DrawScope.drawSleekStar(cx: Float, cy: Float, size: Float) {
    val outer = size * 0.34f
    val inner = outer * 0.56f
    val path = Path()
    for (i in 0 until 10) {
        val a = -PI / 2.0 + i * (PI / 5.0)
        val rad = if (i % 2 == 0) outer else inner
        val x = cx + (cos(a) * rad).toFloat()
        val y = cy + (sin(a) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7D6), Color(0xFFFFD166), Color(0xFFE8930C)),
            center = Offset(cx - outer * 0.18f, cy - outer * 0.25f),
            radius = outer * 1.35f
        )
    )
}

private fun DrawScope.drawExpressiveFace(
    cx: Float,
    cy: Float,
    scale: Float,
    isBlinking: Boolean,
    expression: MayaExpression,
    isDarkFace: Boolean
) {
    val eyeColor = if (isDarkFace) Color(0xFF5CE1E6) else Color(0xFF111524)
    val ex = 21f * scale
    val ey = cy - 6f * scale

    // Soft rosy blush cheeks
    val cheek = Color(0xFFFF8FAB).copy(alpha = if (isDarkFace) 0.50f else 0.72f)
    drawOval(cheek, Offset(cx - 42f * scale, ey + 13f * scale), Size(15f * scale, 9f * scale))
    drawOval(cheek, Offset(cx + 27f * scale, ey + 13f * scale), Size(15f * scale, 9f * scale))

    // Left eye
    if (isBlinking || expression == MayaExpression.THINKING) {
        drawLine(eyeColor, Offset(cx - ex - 7f * scale, ey), Offset(cx - ex + 7f * scale, ey), 3.6f * scale, StrokeCap.Round)
    } else {
        drawOval(eyeColor, Offset(cx - ex - 7.5f * scale, ey - 10.5f * scale), Size(15f * scale, 21f * scale))
        drawCircle(Color.White, 3.3f * scale, Offset(cx - ex - 2f * scale, ey - 4.5f * scale))
    }

    // Right eye
    if (isBlinking || expression == MayaExpression.WINK || expression == MayaExpression.TONGUE) {
        val wink = Path().apply {
            moveTo(cx + ex - 8f * scale, ey + 2f * scale)
            quadraticTo(cx + ex, ey - 8f * scale, cx + ex + 8f * scale, ey + 2f * scale)
        }
        drawPath(wink, eyeColor, style = Stroke(width = 3.8f * scale, cap = StrokeCap.Round))
    } else {
        drawOval(eyeColor, Offset(cx + ex - 7.5f * scale, ey - 10.5f * scale), Size(15f * scale, 21f * scale))
        drawCircle(Color.White, 3.3f * scale, Offset(cx + ex - 2f * scale, ey - 4.5f * scale))
    }

    // Mouth / tongue
    val my = ey + 18f * scale
    when (expression) {
        MayaExpression.TONGUE -> {
            drawArc(eyeColor, 0f, 180f, true, Offset(cx - 11f * scale, my - 5f * scale), Size(22f * scale, 15f * scale))
            drawOval(Color(0xFFFF6B8A), Offset(cx - 5.5f * scale, my + 2f * scale), Size(11f * scale, 12f * scale))
        }
        MayaExpression.SPEAKING -> {
            drawOval(eyeColor, Offset(cx - 6.5f * scale, my - 2f * scale), Size(13f * scale, 10f * scale))
        }
        else -> {
            val smile = Path().apply {
                moveTo(cx - 9.5f * scale, my)
                quadraticTo(cx, my + 8.5f * scale, cx + 9.5f * scale, my)
            }
            drawPath(smile, eyeColor, style = Stroke(width = 3.1f * scale, cap = StrokeCap.Round))
        }
    }
}
