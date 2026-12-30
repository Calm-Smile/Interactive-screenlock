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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.cos
import kotlin.math.sin

private data class FluxPulse(
    val x: Float,
    val y: Float,
    var radius: Float,
    var alpha: Float,
    val color: Color
)

@Composable
fun AuroraFluxCanvas(
    lowPowerMode: Boolean,
    dimScrim: Float,
    modifier: Modifier = Modifier
) {
    val pulses = remember { mutableListOf<FluxPulse>() }
    var pointerOffset by remember { mutableStateOf<Offset?>(null) }
    var frameNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(lowPowerMode) {
        var prev = 0L
        while (true) {
            withFrameNanos { now ->
                if (prev == 0L) prev = now
                val dt = ((now - prev) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                prev = now
                frameNanos = now
                val iter = pulses.iterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.radius += dt * 320f
                    p.alpha -= dt * 0.72f
                    if (p.alpha <= 0.01f) iter.remove()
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
                    pointerOffset = down.position
                    pulses.add(
                        FluxPulse(
                            down.position.x,
                            down.position.y,
                            18f,
                            0.85f,
                            Color(0xFFE6B86A)
                        )
                    )
                    var active = true
                    while (active) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.firstOrNull { it.pressed }
                        if (ch == null) {
                            active = false
                        } else {
                            pointerOffset = ch.position
                            if (pulses.size < 14) {
                                pulses.add(
                                    FluxPulse(
                                        ch.position.x,
                                        ch.position.y,
                                        12f,
                                        0.45f,
                                        Color(0xFF4FD1C5)
                                    )
                                )
                            }
                        }
                    }
                    pointerOffset = null
                }
            }
    ) {
        val t = frameNanos / 1_000_000_000f * (if (lowPowerMode) 0.45f else 0.9f)

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF040509), Color(0xFF080D16), Color(0xFF04060B))
            )
        )

        val focusX = pointerOffset?.x ?: (size.width * (0.5f + sin(t * 0.4f) * 0.22f))
        val focusY = pointerOffset?.y ?: (size.height * (0.36f + cos(t * 0.35f) * 0.14f))

        // Radiant silk aurora glow following touch or gentle orbit
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x384FD1C5), Color(0x18E6B86A), Color.Transparent),
                center = Offset(focusX, focusY),
                radius = size.minDimension * 0.72f
            ),
            radius = size.minDimension * 0.72f,
            center = Offset(focusX, focusY)
        )

        // Flowing kinetic silk ribbons
        val ribbonColors = listOf(
            Color(0x444FD1C5),
            Color(0x3BE6B86A),
            Color(0x2E7180FF),
            Color(0x334FD1C5)
        )
        for (i in ribbonColors.indices) {
            val baseY = size.height * (0.28f + i * 0.16f)
            val amp = 48f + i * 16f
            val path = Path().apply {
                moveTo(0f, baseY)
                var x = 0f
                while (x <= size.width + 24f) {
                    val norm = x / size.width
                    val pull = if (pointerOffset != null) {
                        val dx = x - pointerOffset!!.x
                        val weight = kotlin.math.exp(-(dx * dx) / (size.width * size.width * 0.08f))
                        (pointerOffset!!.y - baseY) * weight * 0.42f
                    } else 0f
                    val y = baseY +
                        sin(norm * 5.2f + t * (1.1f + i * 0.22f) + i) * amp +
                        cos(norm * 2.8f - t * 0.65f) * (amp * 0.45f) + pull
                    lineTo(x, y)
                    x += 24f
                }
            }
            drawPath(
                path = path,
                color = ribbonColors[i],
                style = Stroke(width = 3.2f + i * 1.4f)
            )
            drawPath(
                path = path,
                color = ribbonColors[i].copy(alpha = ribbonColors[i].alpha * 0.35f),
                style = Stroke(width = 18f + i * 6f)
            )
        }

        // Expanding touch shockwave rings
        for (p in pulses) {
            drawCircle(
                color = p.color.copy(alpha = p.alpha * 0.62f),
                radius = p.radius,
                center = Offset(p.x, p.y),
                style = Stroke(width = (3f * p.alpha).coerceAtLeast(1f))
            )
        }

        if (dimScrim > 0f) {
            drawRect(color = Color.Black.copy(alpha = dimScrim * 0.55f))
        }
    }
}
