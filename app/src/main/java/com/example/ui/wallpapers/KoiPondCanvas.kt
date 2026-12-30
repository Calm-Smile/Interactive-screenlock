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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class KoiFish(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var phase: Float,
    val size: Float,
    val bodyColor: Color,
    val spotColor: Color,
    val finColor: Color,
    val speedMul: Float
)

private data class WaterRipple(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var alpha: Float,
    val accent: Color
)

private data class LilyPad(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val angle: Float,
    val swayOffset: Float
)

@Composable
fun KoiPondCanvas(
    koiCount: Int,
    lowPowerMode: Boolean,
    dimScrim: Float,
    modifier: Modifier = Modifier
) {
    val palettes = remember {
        listOf(
            Triple(Color(0xFFE85D4A), Color(0xFFF6EFE2), Color(0xFFFFA58C)), // Kohaku
            Triple(Color(0xFFE6B86A), Color(0xFFFFF2D2), Color(0xFFC9923A)), // Gold Ogon
            Triple(Color(0xFFF2ECE1), Color(0xFFD6453A), Color(0xFFB4CBD1)), // Ivory Tancho
            Triple(Color(0xFF4FD1C5), Color(0xFF0E2933), Color(0xFF91ECE3)), // Moonlight Teal Koi
            Triple(Color(0xFFD98A5F), Color(0xFF28201E), Color(0xFFF4B692))  // Calico Sanke
        )
    }

    val koiList = remember(koiCount) {
        val rng = Random(42 + koiCount)
        MutableList(koiCount.coerceIn(4, 14)) { idx ->
            val pal = palettes[idx % palettes.size]
            val angle = rng.nextFloat() * (2f * PI.toFloat())
            val speed = 0.045f + rng.nextFloat() * 0.04f
            KoiFish(
                x = 0.15f + rng.nextFloat() * 0.7f,
                y = 0.18f + rng.nextFloat() * 0.65f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                phase = rng.nextFloat() * 10f,
                size = 0.85f + rng.nextFloat() * 0.42f,
                bodyColor = pal.first,
                spotColor = pal.second,
                finColor = pal.third.copy(alpha = 0.55f),
                speedMul = 0.82f + rng.nextFloat() * 0.4f
            )
        }
    }

    val ripples = remember { mutableListOf<WaterRipple>() }
    val lilyPads = remember {
        listOf(
            LilyPad(0.14f, 0.22f, 34f, 35f, 0.2f),
            LilyPad(0.22f, 0.17f, 24f, 120f, 1.4f),
            LilyPad(0.84f, 0.74f, 38f, 215f, 2.7f),
            LilyPad(0.76f, 0.81f, 25f, 300f, 0.9f),
            LilyPad(0.88f, 0.28f, 28f, 65f, 3.6f)
        )
    }

    var touchTarget by remember { mutableStateOf<Offset?>(null) }
    var lastTouchPos by remember { mutableStateOf<Offset?>(null) }
    var frameTime by remember { mutableLongStateOf(0L) }
    var canvasWidth by remember { mutableStateOf(1f) }
    var canvasHeight by remember { mutableStateOf(1f) }

    LaunchedEffect(lowPowerMode) {
        var prevNanos = 0L
        var rippleCooldown = 0f
        while (true) {
            withFrameNanos { now ->
                if (prevNanos == 0L) prevNanos = now
                val rawDt = (now - prevNanos) / 1_000_000_000f
                val dt = rawDt.coerceIn(0.001f, 0.05f)
                prevNanos = now
                frameTime = now

                val simDt = if (lowPowerMode) dt * 0.55f else dt
                val target = touchTarget

                // Update koi boids + touch attraction
                for (i in koiList.indices) {
                    val fish = koiList[i]
                    var sepX = 0f
                    var sepY = 0f
                    var aliX = 0f
                    var aliY = 0f
                    var cohX = 0f
                    var cohY = 0f
                    var neighbors = 0

                    for (j in koiList.indices) {
                        if (i == j) continue
                        val other = koiList[j]
                        val dx = other.x - fish.x
                        val dy = other.y - fish.y
                        val dist = hypot(dx, dy)
                        if (dist in 0.001f..0.22f) {
                            aliX += other.vx
                            aliY += other.vy
                            cohX += other.x
                            cohY += other.y
                            neighbors++
                            if (dist < 0.09f) {
                                sepX -= dx / (dist + 0.02f) * 0.02f
                                sepY -= dy / (dist + 0.02f) * 0.02f
                            }
                        }
                    }

                    if (neighbors > 0) {
                        aliX /= neighbors
                        aliY /= neighbors
                        cohX = cohX / neighbors - fish.x
                        cohY = cohY / neighbors - fish.y
                        fish.vx += (aliX - fish.vx) * simDt * 1.1f + cohX * simDt * 0.28f + sepX * simDt * 1.4f
                        fish.vy += (aliY - fish.vy) * simDt * 1.1f + cohY * simDt * 0.28f + sepY * simDt * 1.4f
                    }

                    // Gentle edge steering
                    val margin = 0.11f
                    if (fish.x < margin) fish.vx += (margin - fish.x) * simDt * 1.4f
                    if (fish.x > 1f - margin) fish.vx -= (fish.x - (1f - margin)) * simDt * 1.4f
                    if (fish.y < margin) fish.vy += (margin - fish.y) * simDt * 1.4f
                    if (fish.y > 1f - margin) fish.vy -= (fish.y - (1f - margin)) * simDt * 1.4f

                    // Touch attraction (graceful swirl towards touch)
                    if (target != null) {
                        val tx = target.x / canvasWidth
                        val ty = target.y / canvasHeight
                        val dx = tx - fish.x
                        val dy = ty - fish.y
                        val dist = hypot(dx, dy).coerceAtLeast(0.03f)
                        if (dist < 0.65f) {
                            val pull = if (dist > 0.08f) 0.22f else -0.10f
                            fish.vx += (dx / dist) * pull * simDt * fish.speedMul
                            fish.vy += (dy / dist) * pull * simDt * fish.speedMul
                        }
                    }

                    // Clamp velocity
                    val speed = hypot(fish.vx, fish.vy).coerceAtLeast(0.001f)
                    val targetSpeed = (if (target != null) 0.105f else 0.062f) * fish.speedMul
                    val clamped = speed.coerceIn(0.038f, targetSpeed)
                    fish.vx = (fish.vx / speed) * clamped
                    fish.vy = (fish.vy / speed) * clamped

                    fish.x = (fish.x + fish.vx * simDt).coerceIn(0.03f, 0.97f)
                    fish.y = (fish.y + fish.vy * simDt).coerceIn(0.03f, 0.97f)
                    fish.phase += simDt * (5.2f + clamped * 45f)
                }

                // Update ripples moving outward and gently drifting toward touch direction
                val iter = ripples.iterator()
                while (iter.hasNext()) {
                    val r = iter.next()
                    r.x += r.vx * simDt
                    r.y += r.vy * simDt
                    r.radius += simDt * (if (lowPowerMode) 115f else 170f)
                    r.alpha -= simDt * 0.62f
                    if (r.alpha <= 0.01f) iter.remove()
                }

                // Ambient gentle water ripple
                rippleCooldown -= simDt
                if (rippleCooldown <= 0f && ripples.size < 16) {
                    ripples.add(
                        WaterRipple(
                            x = (0.18f + Random.nextFloat() * 0.64f) * canvasWidth,
                            y = (0.18f + Random.nextFloat() * 0.64f) * canvasHeight,
                            vx = 0f,
                            vy = 0f,
                            radius = 6f,
                            alpha = 0.28f,
                            accent = Color(0xFF4FD1C5)
                        )
                    )
                    rippleCooldown = if (lowPowerMode) 3.2f else 1.8f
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
                    touchTarget = down.position
                    lastTouchPos = down.position
                    ripples.add(
                        WaterRipple(
                            x = down.position.x,
                            y = down.position.y,
                            vx = 0f,
                            vy = 0f,
                            radius = 12f,
                            alpha = 0.85f,
                            accent = Color(0xFF7BE8DF)
                        )
                    )
                    var pointerActive = true
                    var distAccum = 0f
                    while (pointerActive) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.pressed }
                        if (change == null) {
                            pointerActive = false
                        } else {
                            val pos = change.position
                            val prev = lastTouchPos ?: pos
                            val dx = pos.x - prev.x
                            val dy = pos.y - prev.y
                            distAccum += hypot(dx, dy)
                            touchTarget = pos
                            if (distAccum > 26f && ripples.size < 22) {
                                distAccum = 0f
                                ripples.add(
                                    WaterRipple(
                                        x = pos.x,
                                        y = pos.y,
                                        vx = dx * 2.2f,
                                        vy = dy * 2.2f,
                                        radius = 10f,
                                        alpha = 0.72f,
                                        accent = Color(0xFFE6B86A)
                                    )
                                )
                            }
                            lastTouchPos = pos
                        }
                    }
                    touchTarget = null
                    lastTouchPos = null
                }
            }
    ) {
        // Read frameTime so Compose invalidates cleanly each frame
        val t = frameTime / 1_000_000_000f
        canvasWidth = size.width.coerceAtLeast(1f)
        canvasHeight = size.height.coerceAtLeast(1f)

        // Deep obsidian midnight pond gradient
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0A1D2C),
                    Color(0xFF06111B),
                    Color(0xFF03070C)
                ),
                center = Offset(size.width * 0.5f, size.height * 0.34f),
                radius = size.maxDimension * 0.85f
            )
        )

        // Subtle moonlight caustic pool
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x224FD1C5), Color.Transparent),
                center = Offset(
                    size.width * (0.5f + sin(t * 0.2f) * 0.08f),
                    size.height * (0.28f + cos(t * 0.16f) * 0.05f)
                ),
                radius = size.minDimension * 0.52f
            ),
            radius = size.minDimension * 0.52f,
            center = Offset(size.width * 0.5f, size.height * 0.28f)
        )

        // Koi underwater shadows first
        for (fish in koiList) {
            drawKoiFish(
                fish = fish,
                px = fish.x * size.width + 10f,
                py = fish.y * size.height + 16f,
                shadowOnly = true
            )
        }

        // Koi bodies
        for (fish in koiList) {
            drawKoiFish(
                fish = fish,
                px = fish.x * size.width,
                py = fish.y * size.height,
                shadowOnly = false
            )
        }

        // Directional expanding water ripples on surface
        for (r in ripples) {
            drawCircle(
                color = r.accent.copy(alpha = r.alpha * 0.58f),
                radius = r.radius,
                center = Offset(r.x, r.y),
                style = Stroke(width = (2.6f * r.alpha).coerceAtLeast(1f))
            )
            if (r.radius > 22f) {
                drawCircle(
                    color = Color.White.copy(alpha = r.alpha * 0.22f),
                    radius = r.radius * 0.68f,
                    center = Offset(r.x, r.y),
                    style = Stroke(width = 1.1f)
                )
            }
        }

        // Floating dark jade lily pads on top
        for (pad in lilyPads) {
            val px = pad.xFrac * size.width + sin(t * 0.6f + pad.swayOffset) * 6f
            val py = pad.yFrac * size.height + cos(t * 0.45f + pad.swayOffset) * 4f
            rotate(degrees = pad.angle + sin(t * 0.3f + pad.swayOffset) * 4f, pivot = Offset(px, py)) {
                drawCircle(
                    color = Color(0x44000000),
                    radius = pad.radius,
                    center = Offset(px + 4f, py + 7f)
                )
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1E4C47), Color(0xFF0E2929)),
                        center = Offset(px, py),
                        radius = pad.radius
                    ),
                    startAngle = 18f,
                    sweepAngle = 324f,
                    useCenter = true,
                    topLeft = Offset(px - pad.radius, py - pad.radius),
                    size = androidx.compose.ui.geometry.Size(pad.radius * 2f, pad.radius * 2f)
                )
                drawArc(
                    color = Color(0x337FE5D9),
                    startAngle = 18f,
                    sweepAngle = 324f,
                    useCenter = true,
                    topLeft = Offset(px - pad.radius, py - pad.radius),
                    size = androidx.compose.ui.geometry.Size(pad.radius * 2f, pad.radius * 2f),
                    style = Stroke(width = 1.2f)
                )
            }
        }

        // Dim scrim for OLED dark preference & crisp widget legibility
        if (dimScrim > 0f) {
            drawRect(color = Color.Black.copy(alpha = dimScrim * 0.62f))
        }
    }
}

private fun DrawScope.drawKoiFish(
    fish: KoiFish,
    px: Float,
    py: Float,
    shadowOnly: Boolean
) {
    val headingDeg = Math.toDegrees(atan2(fish.vy.toDouble(), fish.vx.toDouble())).toFloat()
    val scale = fish.size
    val wag = sin(fish.phase) * 9f * scale

    rotate(degrees = headingDeg, pivot = Offset(px, py)) {
        val color = if (shadowOnly) Color(0x35000000) else fish.bodyColor
        val finColor = if (shadowOnly) Color(0x22000000) else fish.finColor

        // Flowing caudal tail fin
        val tailPath = Path().apply {
            moveTo(px - 22f * scale, py + wag * 0.35f)
            quadraticTo(
                px - 42f * scale, py - 14f * scale + wag * 1.15f,
                px - 52f * scale, py - 10f * scale + wag * 1.45f
            )
            quadraticTo(
                px - 41f * scale, py + wag * 1.0f,
                px - 50f * scale, py + 11f * scale + wag * 1.45f
            )
            quadraticTo(
                px - 36f * scale, py + 10f * scale + wag * 0.9f,
                px - 22f * scale, py + wag * 0.35f
            )
            close()
        }
        drawPath(tailPath, color = finColor)

        // Pectoral side fins
        val leftFin = Path().apply {
            moveTo(px + 8f * scale, py - 7f * scale)
            quadraticTo(px - 2f * scale, py - 24f * scale, px - 14f * scale, py - 16f * scale + wag * 0.25f)
            quadraticTo(px - 8f * scale, py - 8f * scale, px + 8f * scale, py - 7f * scale)
            close()
        }
        val rightFin = Path().apply {
            moveTo(px + 8f * scale, py + 7f * scale)
            quadraticTo(px - 2f * scale, py + 24f * scale, px - 14f * scale, py + 16f * scale + wag * 0.25f)
            quadraticTo(px - 8f * scale, py + 8f * scale, px + 8f * scale, py + 7f * scale)
            close()
        }
        drawPath(leftFin, color = finColor)
        drawPath(rightFin, color = finColor)

        // Smooth articulated koi body
        val bodyPath = Path().apply {
            moveTo(px + 26f * scale, py)
            cubicTo(
                px + 22f * scale, py - 13f * scale,
                px - 6f * scale, py - 12f * scale + wag * 0.15f,
                px - 25f * scale, py + wag * 0.38f
            )
            cubicTo(
                px - 6f * scale, py + 12f * scale + wag * 0.15f,
                px + 22f * scale, py + 13f * scale,
                px + 26f * scale, py
            )
            close()
        }
        drawPath(bodyPath, color = color)

        if (!shadowOnly) {
            // Distinctive koi calico spot markings
            drawCircle(
                color = fish.spotColor,
                radius = 5.4f * scale,
                center = Offset(px + 6f * scale, py - 2.2f * scale)
            )
            drawCircle(
                color = fish.spotColor,
                radius = 4.0f * scale,
                center = Offset(px - 8f * scale, py + 2.5f * scale + wag * 0.16f)
            )
            // Subtle eyes
            drawCircle(Color(0xFF0A0F14), radius = 1.6f * scale, center = Offset(px + 19f * scale, py - 4.5f * scale))
            drawCircle(Color(0xFF0A0F14), radius = 1.6f * scale, center = Offset(px + 19f * scale, py + 4.5f * scale))
        }
    }
}
