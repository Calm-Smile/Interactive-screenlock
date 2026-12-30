package com.example.ui.wallpapers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.RobotEmotion
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AiCompanionCanvas(
    emotion: RobotEmotion,
    isListening: Boolean,
    lowPowerMode: Boolean,
    onRobotTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    var frameNanos by remember { mutableLongStateOf(0L) }
    var gazeOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(lowPowerMode) {
        while (true) {
            withFrameNanos { now ->
                frameNanos = now
            }
        }
    }

    val eyeAccent = when (emotion) {
        RobotEmotion.CALM -> Color(0xFF4FD1C5)
        RobotEmotion.HAPPY -> Color(0xFF6CF0C2)
        RobotEmotion.CURIOUS -> Color(0xFF7DD3FC)
        RobotEmotion.LISTENING -> Color(0xFFE6B86A)
        RobotEmotion.THINKING -> Color(0xFFA78BFA)
        RobotEmotion.PROTECTIVE -> Color(0xFFF6AD55)
        RobotEmotion.SLEEPY -> Color(0xFF94A3B8)
        RobotEmotion.CELEBRATORY -> Color(0xFFE6B86A)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    gazeOffset = Offset(
                        x = ((offset.x - cx) / cx).coerceIn(-1f, 1f) * 14f,
                        y = ((offset.y - cy) / cy).coerceIn(-1f, 1f) * 10f
                    )
                    onRobotTapped()
                }
            }
    ) {
        val t = frameNanos / 1_000_000_000f * (if (lowPowerMode) 0.5f else 1f)
        val cx = size.width / 2f
        val bob = sin(t * (if (emotion == RobotEmotion.CELEBRATORY) 4.2f else 1.9f)) *
            (if (emotion == RobotEmotion.CELEBRATORY) 16f else 9f)
        val cy = size.height * 0.48f + bob
        val bodyRadius = (size.minDimension * 0.25f).coerceIn(74f, 145f)

        // Outer ambient halo aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(eyeAccent.copy(alpha = if (isListening) 0.34f else 0.20f), Color.Transparent),
                center = Offset(cx, cy),
                radius = bodyRadius * 2.2f
            ),
            radius = bodyRadius * 2.2f,
            center = Offset(cx, cy)
        )

        // Orbiting telemetry rings when listening or thinking
        if (isListening || emotion == RobotEmotion.THINKING || emotion == RobotEmotion.CELEBRATORY) {
            val ringRadius = bodyRadius * (1.32f + sin(t * 3.5f) * 0.06f)
            drawArc(
                color = eyeAccent.copy(alpha = 0.65f),
                startAngle = (t * 95f) % 360f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - ringRadius, cy - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFE6B86A).copy(alpha = 0.45f),
                startAngle = ((t * -70f) + 180f) % 360f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - ringRadius * 1.12f, cy - ringRadius * 1.12f),
                size = Size(ringRadius * 2.24f, ringRadius * 2.24f),
                style = Stroke(width = 2f, cap = StrokeCap.Round)
            )
        }

        // Ground shadow beneath hovering robot orb
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55000000), Color.Transparent),
                center = Offset(cx, size.height * 0.48f + bodyRadius * 1.48f),
                radius = bodyRadius * 0.9f
            ),
            topLeft = Offset(cx - bodyRadius * 0.85f, size.height * 0.48f + bodyRadius * 1.32f),
            size = Size(bodyRadius * 1.7f, bodyRadius * 0.3f)
        )

        // Tiny floating side ear pods (audio receptors)
        val earOffset = bodyRadius * 1.07f
        for (dir in listOf(-1f, 1f)) {
            drawRoundRect(
                color = Color(0xFF1A2230),
                topLeft = Offset(cx + dir * earOffset - 9f, cy - 22f),
                size = Size(18f, 44f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = eyeAccent.copy(alpha = if (isListening) 0.95f else 0.5f),
                topLeft = Offset(cx + dir * (earOffset + dir * 2f) - 4f, cy - 12f),
                size = Size(8f, 24f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }

        // Main dark titanium spherical chassis
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF283448), Color(0xFF121824), Color(0xFF070B12)),
                center = Offset(cx - bodyRadius * 0.32f, cy - bodyRadius * 0.35f),
                radius = bodyRadius * 1.45f
            ),
            radius = bodyRadius,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = eyeAccent.copy(alpha = 0.28f),
            radius = bodyRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.2f)
        )

        // Glossy OLED face visor
        val visorW = bodyRadius * 1.44f
        val visorH = bodyRadius * 0.86f
        val visorTopLeft = Offset(cx - visorW / 2f, cy - visorH / 2f - 4f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF030509), Color(0xFF0B111C))
            ),
            topLeft = visorTopLeft,
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorH * 0.44f, visorH * 0.44f)
        )
        drawRoundRect(
            color = Color(0x33FFFFFF),
            topLeft = visorTopLeft,
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorH * 0.44f, visorH * 0.44f),
            style = Stroke(width = 1.2f)
        )

        // Subtle glass reflection arc
        drawArc(
            color = Color(0x1FFFFFFF),
            startAngle = 205f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(visorTopLeft.x + 12f, visorTopLeft.y + 8f),
            size = Size(visorW - 24f, visorH * 0.55f),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )

        // Blink factor
        val blinkCycle = (t % 4.6f)
        val blinkScale = if (blinkCycle in 4.35f..4.52f && emotion != RobotEmotion.LISTENING) 0.12f else 1f

        val eyeCenterY = cy - 4f + gazeOffset.y * 0.35f
        val eyeSpacing = visorW * 0.22f
        val leftEyeX = cx - eyeSpacing + gazeOffset.x * 0.4f
        val rightEyeX = cx + eyeSpacing + gazeOffset.x * 0.4f

        drawRobotEyes(
            emotion = emotion,
            leftX = leftEyeX,
            rightX = rightEyeX,
            eyeY = eyeCenterY,
            eyeSize = bodyRadius * 0.20f,
            blinkScale = blinkScale,
            accent = eyeAccent,
            time = t
        )

        // Expressive bottom waveform / smile inside visor
        if (isListening) {
            for (b in -3..3) {
                val bx = cx + b * (visorW * 0.08f)
                val barH = (8f + abs(sin(t * 9f + b * 0.9f)) * 18f)
                drawLine(
                    color = eyeAccent,
                    start = Offset(bx, cy + visorH * 0.28f - barH / 2f),
                    end = Offset(bx, cy + visorH * 0.28f + barH / 2f),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
            }
        } else if (emotion == RobotEmotion.HAPPY || emotion == RobotEmotion.CELEBRATORY) {
            val smilePath = Path().apply {
                moveTo(cx - 18f, cy + visorH * 0.24f)
                quadraticTo(cx, cy + visorH * 0.37f, cx + 18f, cy + visorH * 0.24f)
            }
            drawPath(
                path = smilePath,
                color = eyeAccent.copy(alpha = 0.85f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawRobotEyes(
    emotion: RobotEmotion,
    leftX: Float,
    rightX: Float,
    eyeY: Float,
    eyeSize: Float,
    blinkScale: Float,
    accent: Color,
    time: Float
) {
    when (emotion) {
        RobotEmotion.HAPPY, RobotEmotion.CELEBRATORY -> {
            // Warm glowing crescent smiling eyes
            for (ex in listOf(leftX, rightX)) {
                val arch = Path().apply {
                    moveTo(ex - eyeSize, eyeY + eyeSize * 0.25f)
                    quadraticTo(ex, eyeY - eyeSize * 0.95f, ex + eyeSize, eyeY + eyeSize * 0.25f)
                }
                drawPath(arch, color = accent, style = Stroke(width = 8.5f, cap = StrokeCap.Round))
            }
            if (emotion == RobotEmotion.CELEBRATORY) {
                for (s in 0..3) {
                    val sx = leftX - eyeSize + s * (rightX - leftX + eyeSize * 2f) / 3f
                    val sy = eyeY - eyeSize * 1.45f + cos(time * 6f + s) * 8f
                    drawCircle(color = Color(0xFFFFE7A3), radius = 4f, center = Offset(sx, sy))
                }
            }
        }

        RobotEmotion.SLEEPY -> {
            for (ex in listOf(leftX, rightX)) {
                drawLine(
                    color = accent.copy(alpha = 0.85f),
                    start = Offset(ex - eyeSize * 0.85f, eyeY + 4f),
                    end = Offset(ex + eyeSize * 0.85f, eyeY + 4f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
        }

        RobotEmotion.PROTECTIVE -> {
            // Sharp angled alert eyes
            val lPath = Path().apply {
                moveTo(leftX - eyeSize, eyeY - eyeSize * 0.35f)
                lineTo(leftX + eyeSize * 0.9f, eyeY + eyeSize * 0.1f)
            }
            val rPath = Path().apply {
                moveTo(rightX - eyeSize * 0.9f, eyeY + eyeSize * 0.1f)
                lineTo(rightX + eyeSize, eyeY - eyeSize * 0.35f)
            }
            drawPath(lPath, color = accent, style = Stroke(width = 9f, cap = StrokeCap.Round))
            drawPath(rPath, color = accent, style = Stroke(width = 9f, cap = StrokeCap.Round))
        }

        RobotEmotion.CURIOUS -> {
            // One larger raised eye + tilted smaller eye
            drawRoundRect(
                color = accent,
                topLeft = Offset(leftX - eyeSize * 0.85f, eyeY - eyeSize * 1.05f * blinkScale),
                size = Size(eyeSize * 1.7f, (eyeSize * 2.1f * blinkScale).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(eyeSize * 0.65f, eyeSize * 0.65f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(rightX - eyeSize * 0.72f, eyeY - eyeSize * 0.7f * blinkScale),
                size = Size(eyeSize * 1.44f, (eyeSize * 1.4f * blinkScale).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(eyeSize * 0.55f, eyeSize * 0.55f)
            )
        }

        else -> {
            // Soft rounded glowing OLED pill eyes (CALM, LISTENING, THINKING)
            val w = eyeSize * 1.65f
            val h = (eyeSize * 1.9f * blinkScale).coerceAtLeast(5f)
            for (ex in listOf(leftX, rightX)) {
                drawRoundRect(
                    color = accent.copy(alpha = 0.28f),
                    topLeft = Offset(ex - w * 0.65f, eyeY - h * 0.65f),
                    size = Size(w * 1.3f, h * 1.3f),
                    cornerRadius = CornerRadius(w * 0.6f, w * 0.6f)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(ex - w / 2f, eyeY - h / 2f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(w * 0.45f, w * 0.45f)
                )
                // Inner glint
                if (blinkScale > 0.5f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.82f),
                        radius = eyeSize * 0.24f,
                        center = Offset(ex - eyeSize * 0.22f, eyeY - eyeSize * 0.30f)
                    )
                }
            }
        }
    }
}
