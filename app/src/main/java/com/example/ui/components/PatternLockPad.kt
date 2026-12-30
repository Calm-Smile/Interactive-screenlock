package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.util.SecurityHelper
import kotlin.math.hypot

@Composable
fun PatternLockPad(
    isError: Boolean,
    onPatternComplete: (List<Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val errorColor = MaterialTheme.colorScheme.error
    val idleDotColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

    val selectedNodes = remember { mutableStateListOf<Int>() }
    var currentFinger by remember { mutableStateOf<Offset?>(null) }
    var nodeCenters by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError) {
        if (isError) {
            for (target in listOf(-22f, 22f, -16f, 16f, -8f, 8f, 0f)) {
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val activeColor = if (isError) errorColor else primaryColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("pattern_lock_pad")
            .pointerInput(nodeCenters) {
                if (nodeCenters.isEmpty()) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    selectedNodes.clear()
                    currentFinger = down.position
                    val hitRadius = size.width / 7.2f

                    fun checkHit(pos: Offset) {
                        nodeCenters.forEachIndexed { idx, center ->
                            if (idx !in selectedNodes && hypot(pos.x - center.x, pos.y - center.y) < hitRadius) {
                                selectedNodes.add(idx)
                                SecurityHelper.triggerHaptic(context, strong = false)
                            }
                        }
                    }

                    checkHit(down.position)
                    var active = true
                    while (active) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.pressed }
                        if (change == null) {
                            active = false
                        } else {
                            currentFinger = change.position
                            checkHit(change.position)
                            change.consume()
                        }
                    }
                    currentFinger = null
                    if (selectedNodes.isNotEmpty()) {
                        onPatternComplete(selectedNodes.toList())
                        selectedNodes.clear()
                    }
                }
            }
    ) {
        val cols = 3
        val stepX = size.width / cols
        val stepY = size.height / cols
        val centers = buildList {
            for (r in 0 until 3) {
                for (c in 0 until 3) {
                    add(Offset(stepX * c + stepX / 2f + shakeOffset.value, stepY * r + stepY / 2f))
                }
            }
        }
        if (nodeCenters.size != 9) {
            nodeCenters = centers
        }

        // Connecting path lines
        for (i in 0 until selectedNodes.size - 1) {
            val start = centers[selectedNodes[i]]
            val end = centers[selectedNodes[i + 1]]
            drawLine(
                color = activeColor.copy(alpha = 0.85f),
                start = start,
                end = end,
                strokeWidth = 7.5f,
                cap = StrokeCap.Round
            )
        }
        val finger = currentFinger
        if (selectedNodes.isNotEmpty() && finger != null) {
            drawLine(
                color = secondaryColor.copy(alpha = 0.6f),
                start = centers[selectedNodes.last()],
                end = finger,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }

        // Nodes
        centers.forEachIndexed { idx, center ->
            val selected = idx in selectedNodes
            if (selected) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.20f),
                    radius = 40f,
                    center = center
                )
                drawCircle(
                    color = activeColor,
                    radius = 24f,
                    center = center,
                    style = Stroke(width = 3.2f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 10f,
                    center = center
                )
            } else {
                drawCircle(
                    color = idleDotColor.copy(alpha = 0.16f),
                    radius = 26f,
                    center = center
                )
                drawCircle(
                    color = idleDotColor,
                    radius = 8.5f,
                    center = center
                )
            }
        }
    }
}

@Composable
fun UnlockShockwaveOverlay(
    triggerKey: Long,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0L) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680)
            )
        }
    }

    if (progress.value > 0f && progress.value < 1f) {
        Canvas(modifier = modifier) {
            val p = progress.value
            val maxR = size.maxDimension * 1.15f
            val center = Offset(size.width / 2f, size.height * 0.72f)
            drawCircle(
                color = primary.copy(alpha = (1f - p) * 0.55f),
                radius = maxR * p,
                center = center,
                style = Stroke(width = (18f * (1f - p)).coerceAtLeast(2f))
            )
            drawCircle(
                color = secondary.copy(alpha = (1f - p) * 0.35f),
                radius = maxR * (p * 0.78f),
                center = center,
                style = Stroke(width = (12f * (1f - p)).coerceAtLeast(1f))
            )
            drawRect(color = primary.copy(alpha = (1f - p) * 0.12f))
        }
    }
}
