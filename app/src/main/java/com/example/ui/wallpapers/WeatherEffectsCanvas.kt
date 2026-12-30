package com.example.ui.wallpapers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.example.data.model.WeatherEffect
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class WeatherParticle(
    var x: Float,
    var y: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float,
    val drift: Float
)

@Composable
fun WeatherEffectsCanvas(
    weather: WeatherEffect,
    lowPowerMode: Boolean,
    modifier: Modifier = Modifier
) {
    val particles = remember(weather) {
        val rng = Random(weather.ordinal * 313 + 17)
        val count = when (weather) {
            WeatherEffect.RAIN -> 68
            WeatherEffect.STORM -> 95
            WeatherEffect.SNOW -> 58
            WeatherEffect.DESERT_WIND -> 54
            WeatherEffect.CLEAR_NIGHT -> 42
            WeatherEffect.MIST -> 12
        }
        MutableList(count) {
            WeatherParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.75f,
                size = 0.6f + rng.nextFloat() * 1.4f,
                alpha = 0.25f + rng.nextFloat() * 0.65f,
                drift = (rng.nextFloat() - 0.5f) * 0.22f
            )
        }
    }

    var frameNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(weather, lowPowerMode) {
        var prev = 0L
        while (true) {
            withFrameNanos { now ->
                if (prev == 0L) prev = now
                val dt = ((now - prev) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                prev = now
                frameNanos = now
                val pace = if (lowPowerMode) 0.55f else 1f

                for (p in particles) {
                    when (weather) {
                        WeatherEffect.RAIN -> {
                            p.y += dt * (0.55f + p.speed * 0.75f) * pace
                            p.x -= dt * 0.08f * pace
                            if (p.y > 1.05f) {
                                p.y = -0.05f
                                p.x = Random.nextFloat()
                            }
                            if (p.x < -0.05f) p.x = 1.05f
                        }

                        WeatherEffect.STORM -> {
                            p.y += dt * (0.85f + p.speed * 0.95f) * pace
                            p.x -= dt * 0.24f * pace
                            if (p.y > 1.05f || p.x < -0.05f) {
                                p.y = -0.05f
                                p.x = Random.nextFloat() * 1.25f
                            }
                        }

                        WeatherEffect.SNOW -> {
                            p.y += dt * (0.06f + p.speed * 0.11f) * pace
                            p.x += (sin(now / 1_000_000_000f * 1.2f + p.drift * 20f) * 0.025f) * dt
                            if (p.y > 1.05f) {
                                p.y = -0.03f
                                p.x = Random.nextFloat()
                            }
                        }

                        WeatherEffect.DESERT_WIND -> {
                            p.x += dt * (0.28f + p.speed * 0.42f) * pace
                            p.y += sin(now / 1_000_000_000f * 1.8f + p.size * 6f) * 0.03f * dt
                            if (p.x > 1.05f) {
                                p.x = -0.05f
                                p.y = Random.nextFloat()
                            }
                        }

                        WeatherEffect.MIST -> {
                            p.x += dt * (0.025f + p.speed * 0.03f) * pace
                            if (p.x > 1.3f) p.x = -0.3f
                        }

                        WeatherEffect.CLEAR_NIGHT -> {
                            // Stars twinkle in place
                        }
                    }
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = frameNanos / 1_000_000_000f

        when (weather) {
            WeatherEffect.CLEAR_NIGHT -> {
                for ((idx, p) in particles.withIndex()) {
                    val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(t * (1.2f + p.speed * 2f) + idx))
                    drawCircle(
                        color = Color(0xFFEFF6FF).copy(alpha = p.alpha * twinkle),
                        radius = p.size * 1.9f,
                        center = Offset(p.x * size.width, p.y * size.height * 0.72f)
                    )
                }
                // Occasional gentle shooting star
                val cycle = (t % 7f)
                if (cycle < 1.1f) {
                    val frac = cycle / 1.1f
                    val startX = size.width * (0.15f + frac * 0.55f)
                    val startY = size.height * (0.10f + frac * 0.18f)
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color(0xCCFFE9BA)),
                            start = Offset(startX - 95f, startY - 34f),
                            end = Offset(startX, startY)
                        ),
                        start = Offset(startX - 95f, startY - 34f),
                        end = Offset(startX, startY),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherEffect.RAIN -> {
                for (p in particles) {
                    val x = p.x * size.width
                    val y = p.y * size.height
                    val len = 18f + p.size * 22f
                    drawLine(
                        color = Color(0xFF9DEAE2).copy(alpha = p.alpha * 0.48f),
                        start = Offset(x, y),
                        end = Offset(x - 5f, y + len),
                        strokeWidth = p.size * 1.1f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherEffect.STORM -> {
                // Sheet lightning flash pulse every ~5.5s
                val pulse = sin(t * 1.15f)
                if (pulse > 0.965f) {
                    val intensity = ((pulse - 0.965f) / 0.035f).coerceIn(0f, 1f)
                    drawRect(color = Color(0xFFDCEEFF).copy(alpha = intensity * 0.24f))
                }
                for (p in particles) {
                    val x = p.x * size.width
                    val y = p.y * size.height
                    val len = 26f + p.size * 30f
                    drawLine(
                        color = Color(0xFFB5E3F8).copy(alpha = p.alpha * 0.55f),
                        start = Offset(x, y),
                        end = Offset(x - 12f, y + len),
                        strokeWidth = p.size * 1.25f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherEffect.SNOW -> {
                for (p in particles) {
                    val cx = p.x * size.width
                    val cy = p.y * size.height
                    drawCircle(
                        color = Color(0xFFF3F8FF).copy(alpha = p.alpha * 0.72f),
                        radius = p.size * 3.1f,
                        center = Offset(cx, cy)
                    )
                }
            }

            WeatherEffect.DESERT_WIND -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x28C89242), Color(0x3D8F5E24))
                    )
                )
                for (p in particles) {
                    val cx = p.x * size.width
                    val cy = p.y * size.height
                    drawLine(
                        color = Color(0xFFE6B86A).copy(alpha = p.alpha * 0.42f),
                        start = Offset(cx - 24f * p.size, cy),
                        end = Offset(cx, cy + cos(t * 2f + p.size) * 3f),
                        strokeWidth = p.size * 1.6f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherEffect.MIST -> {
                for (p in particles) {
                    val cx = p.x * size.width
                    val cy = p.y * size.height
                    val rad = size.minDimension * (0.28f + p.size * 0.16f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x22CBD5E1), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = rad
                        ),
                        radius = rad,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}
