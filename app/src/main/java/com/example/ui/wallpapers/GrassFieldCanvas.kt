package com.example.ui.wallpapers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class GrassBlade(
    val xFrac: Float,
    val baseDepth: Float, // 0 back, 1 front
    val heightFrac: Float,
    val phaseOffset: Float,
    val widthDp: Float,
    var bend: Float = 0f,
    var bendVelocity: Float = 0f
)

private data class Firefly(
    var x: Float,
    var y: Float,
    var phase: Float,
    val speedX: Float,
    val speedY: Float,
    val size: Float,
    val tint: Color
)

@Composable
fun GrassFieldCanvas(
    density: Int,
    lowPowerMode: Boolean,
    dimScrim: Float,
    modifier: Modifier = Modifier
) {
    val blades = remember(density) {
        val rng = Random(108 + density)
        MutableList(density.coerceIn(48, 150)) { idx ->
            val depth = (idx.toFloat() / density.coerceAtLeast(1)).coerceIn(0f, 1f)
            GrassBlade(
                xFrac = rng.nextFloat(),
                baseDepth = depth,
                heightFrac = 0.22f + depth * 0.26f + rng.nextFloat() * 0.14f,
                phaseOffset = rng.nextFloat() * 6.28f,
                widthDp = 1.6f + depth * 3.8f
            )
        }
    }

    val fireflies = remember {
        val rng = Random(91)
        List(18) { i ->
            Firefly(
                x = rng.nextFloat(),
                y = 0.28f + rng.nextFloat() * 0.56f,
                phase = rng.nextFloat() * 6.28f,
                speedX = (rng.nextFloat() - 0.5f) * 0.025f,
                speedY = (rng.nextFloat() - 0.5f) * 0.015f,
                size = 2.5f + rng.nextFloat() * 3.5f,
                tint = if (i % 3 == 0) Color(0xFFE6B86A) else Color(0xFF69F0DF)
            )
        }
    }

    var touchPos by remember { mutableStateOf<Offset?>(null) }
    var lastTouchX by remember { mutableStateOf<Float?>(null) }
    var touchVelX by remember { mutableStateOf(0f) }
    var frameNanos by remember { mutableLongStateOf(0L) }
    var wPx by remember { mutableStateOf(1f) }
    var hPx by remember { mutableStateOf(1f) }

    LaunchedEffect(lowPowerMode) {
        var prev = 0L
        while (true) {
            withFrameNanos { now ->
                if (prev == 0L) prev = now
                val dt = ((now - prev) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                prev = now
                frameNanos = now
                val t = now / 1_000_000_000f
                val activeTouch = touchPos

                for (b in blades) {
                    val wind = (sin(t * 1.15f + b.xFrac * 5.2f + b.phaseOffset) * 20f +
                        sin(t * 2.4f + b.phaseOffset) * 7f) * (if (lowPowerMode) 0.5f else 1f)

                    // Touch bending spring impulse
                    if (activeTouch != null) {
                        val bx = b.xFrac * wPx
                        val by = hPx - (1f - b.baseDepth) * hPx * 0.09f
                        val dist = hypot(activeTouch.x - bx, (activeTouch.y - (by - hPx * b.heightFrac * 0.4f)))
                        val influenceRadius = wPx * 0.28f
                        if (dist < influenceRadius) {
                            val power = (1f - dist / influenceRadius)
                            val dir = if (abs(touchVelX) > 3f) {
                                touchVelX.coerceIn(-120f, 120f)
                            } else {
                                if (bx < activeTouch.x) -85f else 85f
                            }
                            b.bendVelocity += dir * power * dt * 11f
                        }
                    }

                    // Hooke's law spring back to natural wind angle
                    val target = wind
                    val force = (target - b.bend) * 26f - b.bendVelocity * 4.8f
                    b.bendVelocity += force * dt
                    b.bend = (b.bend + b.bendVelocity * dt).coerceIn(-150f, 150f)
                }

                touchVelX *= 0.85f

                for (f in fireflies) {
                    f.x = (f.x + f.speedX * dt + 1f) % 1f
                    f.y = (f.y + sin(t * 1.3f + f.phase) * 0.008f * dt).coerceIn(0.18f, 0.90f)
                    f.phase += dt * 2.4f
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    touchPos = down.position
                    lastTouchX = down.position.x
                    var active = true
                    while (active) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.pressed }
                        if (ch == null) {
                            active = false
                        } else {
                            val dx = ch.position.x - (lastTouchX ?: ch.position.x)
                            touchVelX = dx * 9f
                            lastTouchX = ch.position.x
                            touchPos = ch.position
                        }
                    }
                    touchPos = null
                    lastTouchX = null
                }
            }
    ) {
        val t = frameNanos / 1_000_000_000f
        wPx = size.width.coerceAtLeast(1f)
        hPx = size.height.coerceAtLeast(1f)

        // Moonlit obsidian night sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF05080F),
                    Color(0xFF0A1622),
                    Color(0xFF0B2223),
                    Color(0xFF051011)
                )
            )
        )

        // Soft glowing moon
        val moonCenter = Offset(size.width * 0.72f, size.height * 0.19f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x33E6F2EE), Color(0x0D4FD1C5), Color.Transparent),
                center = moonCenter,
                radius = size.minDimension * 0.42f
            ),
            radius = size.minDimension * 0.42f,
            center = moonCenter
        )
        drawCircle(
            color = Color(0xFFEFF4EE),
            radius = 28f,
            center = moonCenter
        )

        // Twinkling ambient stars
        val starRng = Random(7)
        for (s in 0 until 28) {
            val sx = starRng.nextFloat() * size.width
            val sy = starRng.nextFloat() * size.height * 0.48f
            val twinkle = 0.25f + 0.55f * (0.5f + 0.5f * sin(t * (1.2f + (s % 4) * 0.4f) + s))
            drawCircle(
                color = Color(0xFFD8E8EE).copy(alpha = twinkle),
                radius = 1.4f + (s % 2) * 0.8f,
                center = Offset(sx, sy)
            )
        }

        // Drifting fireflies behind & among grass
        for (f in fireflies) {
            val glow = (0.35f + 0.65f * (0.5f + 0.5f * sin(f.phase))).coerceIn(0f, 1f)
            val center = Offset(f.x * size.width, f.y * size.height)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(f.tint.copy(alpha = glow * 0.65f), Color.Transparent),
                    center = center,
                    radius = f.size * 5.2f
                ),
                radius = f.size * 5.2f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = glow),
                radius = f.size * 0.7f,
                center = center
            )
        }

        // Layered interactive grass blades
        for (b in blades) {
            val baseX = b.xFrac * size.width
            val baseY = size.height + 16f - (1f - b.baseDepth) * size.height * 0.08f
            val bladeH = size.height * b.heightFrac
            val tipX = baseX + b.bend
            val tipY = baseY - bladeH + abs(b.bend) * 0.26f
            val ctrlX = baseX + b.bend * 0.35f
            val ctrlY = baseY - bladeH * 0.55f

            val baseColor = Color(
                red = 0.02f + b.baseDepth * 0.03f,
                green = 0.11f + b.baseDepth * 0.12f,
                blue = 0.10f + b.baseDepth * 0.08f
            )
            val tipColor = Color(
                red = 0.18f + b.baseDepth * 0.16f,
                green = 0.45f + b.baseDepth * 0.32f,
                blue = 0.42f + b.baseDepth * 0.24f
            )

            val path = Path().apply {
                moveTo(baseX, baseY)
                quadraticTo(ctrlX, ctrlY, tipX, tipY)
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, tipColor),
                    start = Offset(baseX, baseY),
                    end = Offset(tipX, tipY)
                ),
                style = Stroke(width = b.widthDp, cap = StrokeCap.Round)
            )
        }

        if (dimScrim > 0f) {
            drawRect(color = Color.Black.copy(alpha = dimScrim * 0.58f))
        }
    }
}
