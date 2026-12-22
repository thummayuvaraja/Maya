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

@Composable
fun CharacterStage(
    character: MayaCharacter,
    expression: MayaExpression,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    stageSize: Dp = 240.dp
) {
    val infinite = rememberInfiniteTransition(label = "character_loop")

    val hoverPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hover"
    )

    val wavePhase by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    val pulsePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            isBlinking = true
            delay(140)
            isBlinking = false
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val springX by animateFloatAsState(dragX, spring(dampingRatio = 0.55f, stiffness = 280f), label = "dx")
    val springY by animateFloatAsState(dragY, spring(dampingRatio = 0.55f, stiffness = 280f), label = "dy")

    val spinTarget = if (expression == MayaExpression.SPIN) 360f else 0f
    val spinDegrees by animateFloatAsState(
        targetValue = spinTarget,
        animationSpec = if (expression == MayaExpression.SPIN) {
            tween(durationMillis = 680, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 200)
        },
        label = "spin"
    )

    val tiltTarget = when (expression) {
        MayaExpression.WINK -> -9f
        MayaExpression.THINKING -> 8f
        MayaExpression.TONGUE -> 5f
        else -> 0f
    }
    val tilt by animateFloatAsState(tiltTarget, spring(dampingRatio = 0.5f), label = "tilt")

    val bounceScale by animateFloatAsState(
        targetValue = when (expression) {
            MayaExpression.LISTENING -> 1.07f
            MayaExpression.SPEAKING -> 1.04f
            MayaExpression.TONGUE -> 1.08f
            MayaExpression.WINK -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 320f),
        label = "scale"
    )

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
                    onDragEnd = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDragCancel = {
                        dragX = 0f
                        dragY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    dragX = (dragX + dragAmount.x).coerceIn(-90f, 90f)
                    dragY = (dragY + dragAmount.y).coerceIn(-60f, 60f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = springX
                    translationY = springY
                    rotationZ = tilt
                    rotationY = spinDegrees
                    scaleX = bounceScale
                    scaleY = bounceScale
                    cameraDistance = 14f * density
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val hoverOffset = (hoverPhase - 0.5f) * h * 0.08f
            val cy = h * 0.46f + hoverOffset

            // Ambient radial halo
            val haloColor = when (character) {
                MayaCharacter.BOO -> Color(0xFF5CE1E6)
                MayaCharacter.CLOUD -> Color(0xFF7CC6FF)
                MayaCharacter.MOCHI -> Color(0xFFA78BFA)
                MayaCharacter.STAR -> Color(0xFFFFD166)
            }
            val haloAlpha = if (expression == MayaExpression.LISTENING || expression == MayaExpression.SPEAKING) {
                0.38f + 0.16f * sin(pulsePhase * 2f * PI.toFloat())
            } else {
                0.24f
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor.copy(alpha = haloAlpha), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(cx, cy)
            )

            // Soft floating shadow underneath
            val shadowScale = 1f - (hoverPhase * 0.18f)
            drawOval(
                color = Color(0xFF000000).copy(alpha = 0.45f),
                topLeft = Offset(cx - w * 0.22f * shadowScale, h * 0.84f),
                size = Size(w * 0.44f * shadowScale, h * 0.075f * shadowScale)
            )

            when (character) {
                MayaCharacter.BOO -> drawBoo(cx, cy, w, wavePhase, expression)
                MayaCharacter.CLOUD -> drawCloud(cx, cy, w, wavePhase, expression)
                MayaCharacter.MOCHI -> drawMochi(cx, cy, w, wavePhase, expression)
                MayaCharacter.STAR -> drawStar(cx, cy, w, hoverPhase, expression)
            }

            // Shared glossy expressive face
            drawFace(
                cx = cx,
                cy = if (character == MayaCharacter.MOCHI) cy + w * 0.01f else cy + w * 0.005f,
                scale = w / 240f,
                isBlinking = isBlinking,
                expression = expression,
                isDarkFace = character == MayaCharacter.MOCHI
            )
        }
    }
}

private fun DrawScope.drawBoo(
    cx: Float,
    cy: Float,
    w: Float,
    wavePhase: Float,
    expression: MayaExpression
) {
    val r = w * 0.25f

    // Left arm
    val leftArmAngle = if (expression == MayaExpression.WAVE) -38f + wavePhase * 22f else -22f
    rotate(degrees = leftArmAngle, pivot = Offset(cx - r * 0.78f, cy + r * 0.05f)) {
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6E2F5))
            ),
            topLeft = Offset(cx - r * 1.48f, cy - r * 0.10f),
            size = Size(r * 0.75f, r * 0.38f)
        )
    }

    // Right arm
    val rightArmAngle = if (expression == MayaExpression.WAVE) 38f - wavePhase * 24f else 22f
    rotate(degrees = rightArmAngle, pivot = Offset(cx + r * 0.78f, cy + r * 0.05f)) {
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6E2F5))
            ),
            topLeft = Offset(cx + r * 0.73f, cy - r * 0.10f),
            size = Size(r * 0.75f, r * 0.38f)
        )
    }

    // Glossy wavy ghost body
    val path = Path().apply {
        moveTo(cx - r * 0.92f, cy + r * 0.78f)
        cubicTo(
            cx - r * 0.98f, cy - r * 0.10f,
            cx - r * 0.86f, cy - r * 1.05f,
            cx, cy - r * 1.05f
        )
        cubicTo(
            cx + r * 0.86f, cy - r * 1.05f,
            cx + r * 0.98f, cy - r * 0.10f,
            cx + r * 0.94f, cy + r * 0.78f
        )
        // Wavy bottom hem
        quadraticTo(cx + r * 0.68f, cy + r * 1.08f, cx + r * 0.44f, cy + r * 0.84f)
        quadraticTo(cx + r * 0.20f, cy + r * 1.12f, cx, cy + r * 0.86f)
        quadraticTo(cx - r * 0.24f, cy + r * 1.12f, cx - r * 0.48f, cy + r * 0.84f)
        quadraticTo(cx - r * 0.72f, cy + r * 1.06f, cx - r * 0.92f, cy + r * 0.78f)
        close()
    }

    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFEAF1FF),
                Color(0xFFC3D0EC)
            ),
            center = Offset(cx - r * 0.28f, cy - r * 0.45f),
            radius = r * 1.85f
        )
    )

    // Top-left glossy specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.72f),
        topLeft = Offset(cx - r * 0.46f, cy - r * 0.84f),
        size = Size(r * 0.46f, r * 0.20f)
    )
}

private fun DrawScope.drawCloud(
    cx: Float,
    cy: Float,
    w: Float,
    wavePhase: Float,
    expression: MayaExpression
) {
    val r = w * 0.22f
    val puffBrush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0xFFD9F1FF), Color(0xFF9AC9F7)),
        center = Offset(cx - r * 0.3f, cy - r * 0.4f),
        radius = r * 2.1f
    )
    drawCircle(puffBrush, radius = r * 0.95f, center = Offset(cx, cy - r * 0.15f))
    drawCircle(puffBrush, radius = r * 0.76f, center = Offset(cx - r * 0.85f, cy + r * 0.14f))
    drawCircle(puffBrush, radius = r * 0.76f, center = Offset(cx + r * 0.85f, cy + r * 0.14f))
    drawCircle(puffBrush, radius = r * 0.68f, center = Offset(cx - r * 0.42f, cy + r * 0.45f))
    drawCircle(puffBrush, radius = r * 0.68f, center = Offset(cx + r * 0.42f, cy + r * 0.45f))

    // Cute tiny waving puffs
    if (expression == MayaExpression.WAVE) {
        drawCircle(
            color = Color(0xFFE7F6FF),
            radius = r * 0.24f,
            center = Offset(cx + r * 1.48f, cy - r * 0.15f + wavePhase * r * 0.2f)
        )
    }

    drawOval(
        color = Color.White.copy(alpha = 0.75f),
        topLeft = Offset(cx - r * 0.55f, cy - r * 0.82f),
        size = Size(r * 0.55f, r * 0.22f)
    )
}

private fun DrawScope.drawMochi(
    cx: Float,
    cy: Float,
    w: Float,
    wavePhase: Float,
    expression: MayaExpression
) {
    val r = w * 0.25f

    // Antenna
    val antTilt = if (expression == MayaExpression.WAVE || expression == MayaExpression.SPIN) wavePhase * 8f else 0f
    drawLine(
        color = Color(0xFFD8DDF2),
        start = Offset(cx, cy - r * 0.78f),
        end = Offset(cx + antTilt, cy - r * 1.28f),
        strokeWidth = r * 0.12f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = Color(0xFF5CE1E6),
        radius = r * 0.17f,
        center = Offset(cx + antTilt, cy - r * 1.32f)
    )

    // Rounded glossy mini-bot shell
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFECE9FF), Color(0xFFC4B5FD)),
            center = Offset(cx - r * 0.3f, cy - r * 0.4f),
            radius = r * 1.9f
        ),
        topLeft = Offset(cx - r * 1.05f, cy - r * 0.82f),
        size = Size(r * 2.1f, r * 1.65f),
        cornerRadius = CornerRadius(r * 0.72f, r * 0.72f)
    )

    // Glossy dark visor screen
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF161D36), Color(0xFF0A0E1E))
        ),
        topLeft = Offset(cx - r * 0.82f, cy - r * 0.50f),
        size = Size(r * 1.64f, r * 1.02f),
        cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
    )

    // Side ear buds
    drawRoundRect(
        color = Color(0xFF8B7CFF),
        topLeft = Offset(cx - r * 1.26f, cy - r * 0.25f),
        size = Size(r * 0.28f, r * 0.55f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )
    drawRoundRect(
        color = Color(0xFF8B7CFF),
        topLeft = Offset(cx + r * 0.98f, cy - r * 0.25f),
        size = Size(r * 0.28f, r * 0.55f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )
}

private fun DrawScope.drawStar(
    cx: Float,
    cy: Float,
    w: Float,
    hoverPhase: Float,
    expression: MayaExpression
) {
    val outer = w * 0.31f
    val inner = outer * 0.58f
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val radius = if (i % 2 == 0) outer else inner
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF5CC), Color(0xFFFFD166), Color(0xFFF59E0B)),
            center = Offset(cx - outer * 0.2f, cy - outer * 0.25f),
            radius = outer * 1.3f
        )
    )

    // Tiny sparkles around star
    val sparkleAlpha = if (expression == MayaExpression.SPIN) 0.95f else 0.45f + hoverPhase * 0.4f
    drawCircle(Color(0xFFFFF3B0).copy(alpha = sparkleAlpha), radius = 5f, center = Offset(cx - outer * 0.95f, cy - outer * 0.65f))
    drawCircle(Color(0xFF5CE1E6).copy(alpha = sparkleAlpha), radius = 4f, center = Offset(cx + outer * 0.92f, cy - outer * 0.52f))
    drawCircle(Color(0xFFFF8FAB).copy(alpha = sparkleAlpha), radius = 4.5f, center = Offset(cx + outer * 0.72f, cy + outer * 0.72f))
}

private fun DrawScope.drawFace(
    cx: Float,
    cy: Float,
    scale: Float,
    isBlinking: Boolean,
    expression: MayaExpression,
    isDarkFace: Boolean
) {
    val eyeColor = if (isDarkFace) Color(0xFF5CE1E6) else Color(0xFF141827)
    val eyeOffsetX = 21f * scale
    val eyeY = cy - 6f * scale

    // Rosy cheeks
    val cheekColor = if (isDarkFace) Color(0xFFFF8FAB).copy(alpha = 0.55f) else Color(0xFFFF8FAB).copy(alpha = 0.72f)
    drawOval(
        color = cheekColor,
        topLeft = Offset(cx - 42f * scale, eyeY + 12f * scale),
        size = Size(16f * scale, 10f * scale)
    )
    drawOval(
        color = cheekColor,
        topLeft = Offset(cx + 26f * scale, eyeY + 12f * scale),
        size = Size(16f * scale, 10f * scale)
    )

    // Left eye
    if (isBlinking || expression == MayaExpression.THINKING) {
        drawLine(
            color = eyeColor,
            start = Offset(cx - eyeOffsetX - 7f * scale, eyeY),
            end = Offset(cx - eyeOffsetX + 7f * scale, eyeY),
            strokeWidth = 3.6f * scale,
            cap = StrokeCap.Round
        )
    } else {
        drawOval(
            color = eyeColor,
            topLeft = Offset(cx - eyeOffsetX - 7.5f * scale, eyeY - 10f * scale),
            size = Size(15f * scale, 20f * scale)
        )
        drawCircle(
            color = Color.White,
            radius = 3.2f * scale,
            center = Offset(cx - eyeOffsetX - 2f * scale, eyeY - 4f * scale)
        )
    }

    // Right eye (winks on WINK & TONGUE)
    if (isBlinking || expression == MayaExpression.WINK || expression == MayaExpression.TONGUE) {
        val winkPath = Path().apply {
            moveTo(cx + eyeOffsetX - 8f * scale, eyeY + 2f * scale)
            quadraticTo(cx + eyeOffsetX, eyeY - 8f * scale, cx + eyeOffsetX + 8f * scale, eyeY + 2f * scale)
        }
        drawPath(
            path = winkPath,
            color = eyeColor,
            style = Stroke(width = 3.8f * scale, cap = StrokeCap.Round)
        )
    } else {
        drawOval(
            color = eyeColor,
            topLeft = Offset(cx + eyeOffsetX - 7.5f * scale, eyeY - 10f * scale),
            size = Size(15f * scale, 20f * scale)
        )
        drawCircle(
            color = Color.White,
            radius = 3.2f * scale,
            center = Offset(cx + eyeOffsetX - 2f * scale, eyeY - 4f * scale)
        )
    }

    // Mouth / Tongue
    val mouthY = eyeY + 18f * scale
    when (expression) {
        MayaExpression.TONGUE -> {
            drawArc(
                color = eyeColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - 12f * scale, mouthY - 6f * scale),
                size = Size(24f * scale, 16f * scale)
            )
            // Funny pink tongue
            drawOval(
                color = Color(0xFFFF6B8A),
                topLeft = Offset(cx - 6f * scale, mouthY + 2f * scale),
                size = Size(12f * scale, 13f * scale)
            )
        }
        MayaExpression.SPEAKING, MayaExpression.LISTENING -> {
            drawOval(
                color = eyeColor,
                topLeft = Offset(cx - 7f * scale, mouthY - 3f * scale),
                size = Size(14f * scale, 11f * scale)
            )
        }
        else -> {
            val smilePath = Path().apply {
                moveTo(cx - 10f * scale, mouthY)
                quadraticTo(cx, mouthY + 9f * scale, cx + 10f * scale, mouthY)
            }
            drawPath(
                path = smilePath,
                color = eyeColor,
                style = Stroke(width = 3.2f * scale, cap = StrokeCap.Round)
            )
        }
    }
}
