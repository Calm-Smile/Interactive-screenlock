package com.example.ui.wallpapers

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AssistantMessage
import com.example.data.model.CompanionGender
import com.example.data.model.RobotEmotion
import com.example.util.LocalSukoonStrings
import com.example.util.SecurityHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

private fun lerpF(start: Float, end: Float, t: Float): Float = start + (end - start) * t.coerceIn(0f, 1f)

private fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private data class PortraitLandmarks(
    val leftEyeX: Float,
    val rightEyeX: Float,
    val eyeY: Float,
    val eyeRx: Float,
    val eyeRy: Float,
    val leftCheekX: Float,
    val rightCheekX: Float,
    val cheekY: Float,
    val mouthX: Float,
    val mouthY: Float,
    val mouthW: Float,
    val skinTone: Color,
    val lipInner: Color,
    val handSkin: Color,
    val sleeveColor: Color,
    val drawableRes: Int
)

private fun landmarksFor(gender: CompanionGender): PortraitLandmarks =
    if (gender == CompanionGender.MALE) {
        PortraitLandmarks(
            leftEyeX = 0.432f,
            rightEyeX = 0.568f,
            eyeY = 0.405f,
            eyeRx = 0.044f,
            eyeRy = 0.019f,
            leftCheekX = 0.40f,
            rightCheekX = 0.60f,
            cheekY = 0.456f,
            mouthX = 0.50f,
            mouthY = 0.506f,
            mouthW = 0.105f,
            skinTone = Color(0xFFD8B8A7),
            lipInner = Color(0xFF4B2527),
            handSkin = Color(0xFFE1C2B0),
            sleeveColor = Color(0xFF101721),
            drawableRes = R.drawable.img_companion_male_1798649873690
        )
    } else {
        PortraitLandmarks(
            leftEyeX = 0.422f,
            rightEyeX = 0.578f,
            eyeY = 0.405f,
            eyeRx = 0.048f,
            eyeRy = 0.022f,
            leftCheekX = 0.39f,
            rightCheekX = 0.61f,
            cheekY = 0.455f,
            mouthX = 0.50f,
            mouthY = 0.515f,
            mouthW = 0.112f,
            skinTone = Color(0xFFE8C8B9),
            lipInner = Color(0xFF5D272E),
            handSkin = Color(0xFFF2D6C8),
            sleeveColor = Color(0xFF111A24),
            drawableRes = R.drawable.img_companion_female_1798649872910
        )
    }

@Composable
fun GestureCompanionCanvas(
    gender: CompanionGender,
    language: AppLanguage,
    emotion: RobotEmotion,
    isListening: Boolean,
    isSpeaking: Boolean,
    lastMessage: AssistantMessage?,
    lowPowerMode: Boolean,
    dimScrim: Float,
    onSelectGender: (CompanionGender) -> Unit,
    onVoiceQuery: (String) -> Unit,
    onMicClick: () -> Unit,
    onUnlockTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalSukoonStrings.current
    val scope = rememberCoroutineScope()

    val progressAnim = remember { Animatable(0f) }
    var isTouching by remember { mutableStateOf(false) }
    var fingerPos by remember { mutableStateOf<Offset?>(null) }
    var lastMilestone by remember { mutableStateOf(0) }
    var unlockFired by remember { mutableStateOf(false) }
    var frameNanos by remember { mutableLongStateOf(0L) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LaunchedEffect(lowPowerMode) {
        while (true) {
            withFrameNanos { now ->
                frameNanos = now
            }
        }
    }

    val p = progressAnim.value
    val t = frameNanos / 1_000_000_000f * (if (lowPowerMode) 0.45f else 1f)
    val landmarks = remember(gender) { landmarksFor(gender) }
    val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    val timeFmt = remember(locale) { SimpleDateFormat("HH:mm", locale) }
    val dateFmt = remember(locale) { SimpleDateFormat("EEE, d MMM", locale) }
    val companionName = if (gender == CompanionGender.MALE) strings.companionMaleName else strings.companionFemaleName

    val scrubModifier = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            isTouching = true
            unlockFired = false
            fingerPos = down.position
            val startX = down.position.x
            val startY = down.position.y
            val baseProgress = progressAnim.value
            val scrubSpan = (max(size.width, size.height) * 0.36f).coerceAtLeast(220f)

            scope.launch {
                progressAnim.snapTo(max(baseProgress, 0.08f))
            }
            SecurityHelper.triggerHaptic(context, strong = false)

            var active = true
            while (active) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.pressed }
                if (change == null) {
                    active = false
                } else {
                    val pos = change.position
                    fingerPos = pos
                    val dy = startY - pos.y
                    val dx = pos.x - startX
                    val travel = (dy * 0.85f + dx * 0.45f)
                    val dist = hypot(pos.x - startX, pos.y - startY)
                    val signedRatio = if (travel >= 0f) {
                        max(travel, dist * 0.35f) / scrubSpan
                    } else {
                        travel / scrubSpan
                    }
                    val target = (baseProgress + signedRatio).coerceIn(0f, 1f)
                    scope.launch { progressAnim.snapTo(target) }
                    val milestone = (target * 4f).toInt()
                    if (milestone != lastMilestone && milestone in 1..4) {
                        lastMilestone = milestone
                        SecurityHelper.triggerHaptic(context, strong = milestone == 4)
                    }
                    change.consume()
                }
            }

            isTouching = false
            fingerPos = null
            val finalP = progressAnim.value
            if (finalP >= 0.88f && !unlockFired) {
                unlockFired = true
                scope.launch {
                    progressAnim.animateTo(1f, tween(220))
                    SecurityHelper.triggerHaptic(context, strong = true)
                    onUnlockTriggered()
                }
            } else {
                lastMilestone = 0
                scope.launch {
                    progressAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow)
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B13))
            .testTag("gesture_companion_surface")
    ) {
        val isLandscape = maxWidth > maxHeight

        // Atmospheric obsidian glow behind character
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            if (p > 0.6f) Color(0xFF281320) else Color(0xFF0D2129),
                            Color(0xFF070B13),
                            Color(0xFF04060B)
                        ),
                        radius = 1200f
                    )
                )
        )

        if (isLandscape) {
            // === CANONICAL LANDSCAPE TWO-PANE LAYOUT ===
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 54.dp, bottom = 74.dp, start = 14.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Start Pane: Full-height interactive realistic portrait (touch-scrubbable!)
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .border(1.dp, Color(0x28E6B86A), RoundedCornerShape(26.dp))
                        .then(scrubModifier),
                    contentAlignment = Alignment.Center
                ) {
                    RealisticCompanionStage(
                        landmarks = landmarks,
                        progress = p,
                        time = t,
                        isTouching = isTouching,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        emotion = emotion,
                        fingerPos = fingerPos,
                        dimScrim = dimScrim
                    )
                }

                // End Pane: Clock + Gender Toggle + Scrub Bar + Offline AI Voice Dock
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Header Row: Clock + Female/Male Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = timeFmt.format(Date(nowMillis)),
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                                color = Color(0xFFF6F2EA)
                            )
                            Text(
                                text = dateFmt.format(Date(nowMillis)),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        CompanionGenderPill(
                            selected = gender,
                            onSelect = onSelectGender
                        )
                    }

                    // Live Scrubbing Stage Bar
                    ScrubProgressCard(
                        progress = p,
                        stageLabel = strings.gestureStageLabel(p),
                        hintText = strings.touchHintGesture
                    )

                    // Interactive Offline AI Voice Dock
                    AiVoiceDockCard(
                        name = companionName,
                        emotionLabel = strings.emotionLabel(emotion),
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        replyText = lastMessage?.reply ?: strings.offlinePrivacyBadge,
                        onVoiceQuery = onVoiceQuery,
                        onMicClick = onMicClick,
                        compact = true
                    )
                }
            }
        } else {
            // === PORTRAIT FULL-BLEED LAYOUT ===
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrubModifier),
                contentAlignment = Alignment.Center
            ) {
                RealisticCompanionStage(
                    landmarks = landmarks,
                    progress = p,
                    time = t,
                    isTouching = isTouching,
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    emotion = emotion,
                    fingerPos = fingerPos,
                    dimScrim = dimScrim
                )
            }

            // Soft bottom gradient veil so UI chips remain ultra-crisp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.42f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xB805080F), Color(0xF005080F))
                        )
                    )
            )

            // Top Clock + Character Gender Switcher
            val clockAlpha = (1f - smoothStep(0.66f, 0.96f, p)).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 58.dp)
                    .graphicsLayer {
                        alpha = clockAlpha
                        translationY = -p * 20f
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = timeFmt.format(Date(nowMillis)),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFF6F2EA)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = dateFmt.format(Date(nowMillis)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    CompanionGenderPill(
                        selected = gender,
                        onSelect = onSelectGender
                    )
                }
            }

            // Bottom Dock: Scrub Bar + Talking Offline AI Voice Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 86.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScrubProgressCard(
                    progress = p,
                    stageLabel = strings.gestureStageLabel(p),
                    hintText = strings.touchHintGesture
                )
                AiVoiceDockCard(
                    name = companionName,
                    emotionLabel = strings.emotionLabel(emotion),
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    replyText = lastMessage?.reply ?: strings.offlinePrivacyBadge,
                    onVoiceQuery = onVoiceQuery,
                    onMicClick = onMicClick,
                    compact = false
                )
            }
        }
    }
}

@Composable
private fun RealisticCompanionStage(
    landmarks: PortraitLandmarks,
    progress: Float,
    time: Float,
    isTouching: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    emotion: RobotEmotion,
    fingerPos: Offset?,
    dimScrim: Float
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) painterResource(landmarks.drawableRes) else null

    val notice = smoothStep(0.06f, 0.30f, progress)
    val handsUp = smoothStep(0.28f, 0.66f, progress)
    val blush = smoothStep(0.45f, 0.82f, progress)
    val finale = smoothStep(0.84f, 1.0f, progress)

    // Subtle organic breathing, 3D tilt on swipe, gentle nod while speaking
    val breathScale = 1f + sin(time * 1.6f) * 0.012f + (if (isSpeaking) sin(time * 5.2f) * 0.008f else 0f)
    val tiltDeg = lerpF(0f, -2.5f, notice) + lerpF(0f, 3.8f, blush) - lerpF(0f, 2.5f, finale) +
        (if (isSpeaking) sin(time * 3.1f) * 1.1f else 0f)
    val shiftY = lerpF(0f, 12f, blush) - lerpF(0f, 14f, finale) + sin(time * 1.6f) * 4f
    val zoomBoost = 1f + notice * 0.03f + blush * 0.03f + finale * 0.05f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = breathScale * zoomBoost
                scaleY = breathScale * zoomBoost
                rotationZ = tiltDeg
                translationY = shiftY
                cameraDistance = 14f * density
            },
        contentAlignment = Alignment.Center
    ) {
        // Exact 3:4 aspect-ratio container so Canvas facial landmarks match portrait pixel-for-pixel!
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(3f / 4f)
        ) {
            AsyncImage(
                model = landmarks.drawableRes,
                contentDescription = "Interactive companion portrait",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Precision-aligned live animation overlay (eyelids, talking lip-sync mouth, blush, gesturing hands)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Soft edge blend vignette so portrait dissolves seamlessly into dark obsidian background
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Transparent, Color(0xCC070B13)),
                        center = Offset(w * 0.5f, h * 0.44f),
                        radius = size.maxDimension * 0.56f
                    )
                )

                // 2. Natural Eyelid Blinking & Shy Squint
                val blinkCycle = (time % 4.3f)
                val blinkClosed = when {
                    finale > 0.65f -> 0.85f
                    !isTouching && blinkCycle in 4.10f..4.26f -> 0.96f
                    blush > 0.65f -> 0.28f
                    else -> 0f
                }
                if (blinkClosed > 0.05f) {
                    val eyeRy = h * landmarks.eyeRy * blinkClosed
                    val eyeRx = w * landmarks.eyeRx
                    for (exFrac in listOf(landmarks.leftEyeX, landmarks.rightEyeX)) {
                        val ex = w * exFrac
                        val ey = h * landmarks.eyeY
                        // Soft feathered eyelid tint matching portrait skin
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(landmarks.skinTone, landmarks.skinTone.copy(alpha = 0.0f)),
                                center = Offset(ex, ey - eyeRy * 0.2f),
                                radius = eyeRx * 1.15f
                            ),
                            topLeft = Offset(ex - eyeRx, ey - eyeRy),
                            size = Size(eyeRx * 2f, eyeRy * 2.1f)
                        )
                        // Subtle dark eyelash curve line
                        if (blinkClosed > 0.6f) {
                            val lash = Path().apply {
                                moveTo(ex - eyeRx * 0.85f, ey + 2f)
                                quadraticTo(ex, ey + (if (finale > 0.6f) -6f else 6f), ex + eyeRx * 0.85f, ey + 2f)
                            }
                            drawPath(
                                lash,
                                color = Color(0xCC222630),
                                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                            )
                        }
                    }
                }

                // 3. Real-Time Talking Mouth Lip-Sync (when speaking OR tiny 'o' surprise on touch!)
                val talkOpen = if (isSpeaking) {
                    (0.28f + 0.72f * abs(sin(time * 11.5f) * cos(time * 4.3f))).coerceIn(0.18f, 1f)
                } else 0f
                val surpriseOpen = if (!isSpeaking && notice > 0.25f && blush < 0.4f) {
                    ((notice - 0.25f) / 0.75f) * 0.55f
                } else 0f
                val mouthOpenAmt = max(talkOpen, surpriseOpen)

                if (mouthOpenAmt > 0.06f) {
                    val mx = w * landmarks.mouthX
                    val my = h * landmarks.mouthY
                    val mw = w * landmarks.mouthW * lerpF(0.65f, 1.0f, mouthOpenAmt)
                    val mh = h * 0.032f * mouthOpenAmt

                    // Outer soft lip glow feather
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x66B05A66), Color.Transparent),
                            center = Offset(mx, my),
                            radius = mw * 0.8f
                        ),
                        topLeft = Offset(mx - mw * 0.7f, my - mh * 1.15f),
                        size = Size(mw * 1.4f, mh * 2.3f)
                    )
                    // Inner mouth cavity
                    drawOval(
                        color = landmarks.lipInner.copy(alpha = 0.88f),
                        topLeft = Offset(mx - mw / 2f, my - mh / 2f),
                        size = Size(mw, mh)
                    )
                    // Subtle upper tooth glint on open vowels
                    if (mouthOpenAmt > 0.45f) {
                        drawRoundRect(
                            color = Color(0xBBF4EFE8),
                            topLeft = Offset(mx - mw * 0.28f, my - mh * 0.42f),
                            size = Size(mw * 0.56f, mh * 0.26f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    // Lower warm tongue tint
                    drawOval(
                        color = Color(0x88C96D75),
                        topLeft = Offset(mx - mw * 0.26f, my + mh * 0.05f),
                        size = Size(mw * 0.52f, mh * 0.34f)
                    )
                }

                // 4. Embarrassed Rosy Cheek Blush Bloom + Floating Hearts/Sparks
                val blushAmt = max(blush, if (emotion == RobotEmotion.CELEBRATORY || emotion == RobotEmotion.HAPPY) 0.42f else 0f)
                if (blushAmt > 0.05f) {
                    val blushR = w * 0.11f
                    for (cxFrac in listOf(landmarks.leftCheekX, landmarks.rightCheekX)) {
                        val c = Offset(w * cxFrac, h * landmarks.cheekY)
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF6D8E).copy(alpha = blushAmt * 0.48f),
                                    Color.Transparent
                                ),
                                center = c,
                                radius = blushR
                            ),
                            topLeft = Offset(c.x - blushR, c.y - blushR * 0.58f),
                            size = Size(blushR * 2f, blushR * 1.16f)
                        )
                        // Subtle delicate anime blush hash lines when deeply embarrassed
                        if (blush > 0.35f) {
                            val la = ((blush - 0.35f) / 0.65f) * 0.58f
                            for (k in -1..1) {
                                val lx = c.x + k * (w * 0.02f)
                                drawLine(
                                    color = Color(0xFFE05474).copy(alpha = la),
                                    start = Offset(lx - 4f, c.y + 8f),
                                    end = Offset(lx + 5f, c.y - 6f),
                                    strokeWidth = 2.4f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    // Floating soft hearts during blush finale
                    if (blush > 0.45f) {
                        val ha = ((blush - 0.45f) / 0.55f).coerceIn(0f, 1f)
                        for (i in 0..2) {
                            val hx = w * (0.28f + i * 0.22f)
                            val hy = h * (0.22f - i * 0.03f) + sin(time * 2.4f + i) * 9f
                            drawMiniHeart(
                                center = Offset(hx, hy),
                                radius = w * (0.018f + (i % 2) * 0.006f),
                                color = Color(0xFFFF88A4).copy(alpha = ha * 0.85f)
                            )
                        }
                    }
                }

                // 5. Expressive Gesturing Hands (Talking Wave + Shy Swipe-to-Unlock Raise!)
                if (isSpeaking && handsUp < 0.18f) {
                    val talkWave = sin(time * 4.2f) * 16f
                    drawStylizedHand(
                        anchorX = w * 0.78f,
                        anchorY = h * 0.88f,
                        handX = w * 0.74f + sin(time * 3.1f) * 14f,
                        handY = h * 0.66f + talkWave,
                        tiltDeg = -18f + sin(time * 4.2f) * 12f,
                        scale = w / 420f,
                        skin = landmarks.handSkin,
                        sleeve = landmarks.sleeveColor,
                        alpha = 0.94f
                    )
                }

                if (handsUp > 0.04f) {
                    val curY = lerpF(h * 0.96f, h * 0.52f, handsUp)
                    // Left hand rises shyly near left cheek
                    drawStylizedHand(
                        anchorX = w * 0.18f,
                        anchorY = h * 1.02f,
                        handX = lerpF(w * 0.22f, w * 0.34f, handsUp),
                        handY = curY,
                        tiltDeg = 22f * handsUp,
                        scale = w / 410f,
                        skin = landmarks.handSkin,
                        sleeve = landmarks.sleeveColor,
                        alpha = (handsUp * 1.15f).coerceIn(0f, 0.96f)
                    )
                    // Right hand rises shyly near right cheek
                    drawStylizedHand(
                        anchorX = w * 0.82f,
                        anchorY = h * 1.02f,
                        handX = lerpF(w * 0.78f, w * 0.66f, handsUp),
                        handY = curY,
                        tiltDeg = -22f * handsUp,
                        scale = w / 410f,
                        skin = landmarks.handSkin,
                        sleeve = landmarks.sleeveColor,
                        alpha = (handsUp * 1.15f).coerceIn(0f, 0.96f)
                    )
                }

                // 6. Listening subtle halo ring behind head
                if (isListening || isSpeaking) {
                    val ringColor = if (isSpeaking) Color(0xFFE6B86A) else Color(0xFF4FD1C5)
                    val ringR = w * (0.34f + sin(time * 4.5f) * 0.02f)
                    drawCircle(
                        color = ringColor.copy(alpha = 0.32f),
                        radius = ringR,
                        center = Offset(w * 0.5f, h * 0.40f),
                        style = Stroke(width = 3f)
                    )
                }

                // 7. Touch glow ring under finger
                if (fingerPos != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x44E6B86A), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.46f),
                            radius = w * 0.24f
                        ),
                        radius = w * 0.24f,
                        center = Offset(w * 0.5f, h * 0.46f)
                    )
                }

                // 8. Radiant golden-teal unlock veil at 100%
                if (finale > 0.01f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFE5B8).copy(alpha = finale * 0.46f),
                                Color(0xFF4FD1C5).copy(alpha = finale * 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, h * 0.46f),
                            radius = size.maxDimension * (0.5f + finale * 0.8f)
                        )
                    )
                }

                if (dimScrim > 0f) {
                    drawRect(color = Color.Black.copy(alpha = dimScrim * 0.30f * (1f - finale)))
                }
            }
        }
    }
}

private fun DrawScope.drawStylizedHand(
    anchorX: Float,
    anchorY: Float,
    handX: Float,
    handY: Float,
    tiltDeg: Float,
    scale: Float,
    skin: Color,
    sleeve: Color,
    alpha: Float
) {
    val sleevePath = Path().apply {
        moveTo(anchorX, anchorY)
        quadraticTo(
            lerpF(anchorX, handX, 0.4f),
            lerpF(anchorY, handY, 0.55f),
            handX,
            handY + 26f * scale
        )
    }
    drawPath(
        sleevePath,
        color = sleeve.copy(alpha = alpha),
        style = Stroke(width = 44f * scale, cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color(0xFFE6B86A).copy(alpha = alpha * 0.72f),
        radius = 22f * scale,
        center = Offset(handX, handY + 24f * scale),
        style = Stroke(width = 2.4f * scale)
    )
    rotate(degrees = tiltDeg, pivot = Offset(handX, handY)) {
        drawOval(
            brush = Brush.verticalGradient(
                listOf(skin.copy(alpha = alpha), skin.copy(alpha = alpha * 0.86f))
            ),
            topLeft = Offset(handX - 20f * scale, handY - 22f * scale),
            size = Size(40f * scale, 46f * scale)
        )
        for (f in -1..1) {
            drawRoundRect(
                color = skin.copy(alpha = alpha),
                topLeft = Offset(handX + (f * 10f - 4.5f) * scale, handY - 40f * scale),
                size = Size(9f * scale, 26f * scale),
                cornerRadius = CornerRadius(4.5f * scale, 4.5f * scale)
            )
        }
    }
}

@Composable
private fun CompanionGenderPill(
    selected: CompanionGender,
    onSelect: (CompanionGender) -> Unit
) {
    val strings = LocalSukoonStrings.current
    Surface(
        color = Color(0x990D131F),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.border(1.dp, Color(0x33E6B86A), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                CompanionGender.FEMALE to strings.companionFemaleName,
                CompanionGender.MALE to strings.companionMaleName
            ).forEach { (g, label) ->
                val active = selected == g
                Surface(
                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .clickable { onSelect(g) }
                        .testTag("gender_pill_${g.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (active) Color.Black else Color(0xFFD5DCE8),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color.Black else Color(0xFFD5DCE8)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrubProgressCard(
    progress: Float,
    stageLabel: String,
    hintText: String
) {
    Surface(
        color = Color(0xB8090E17),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (progress > 0.6f) Color(0x66F08FA3) else Color(0x334FD1C5),
                RoundedCornerShape(18.dp)
            )
            .testTag("gesture_progress_hud")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (progress > 0.65f) Color(0xFFFFB2C2) else MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4FD1C5), Color(0xFFE6B86A), Color(0xFFF08FA3))
                            )
                        )
                )
            }
            Text(
                text = hintText,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0x99F4EFE6),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AiVoiceDockCard(
    name: String,
    emotionLabel: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    replyText: String,
    onVoiceQuery: (String) -> Unit,
    onMicClick: () -> Unit,
    compact: Boolean
) {
    val strings = LocalSukoonStrings.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xCC0C121D),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isSpeaking) Color(0x88E6B86A) else Color(0x334FD1C5),
                    RoundedCornerShape(18.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = when {
                        isListening -> MaterialTheme.colorScheme.primary
                        isSpeaking -> MaterialTheme.colorScheme.secondary
                        else -> Color(0xFF1A2333)
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onMicClick() }
                        .testTag("gesture_ai_mic_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                isListening -> Icons.Rounded.MicOff
                                isSpeaking -> Icons.Rounded.GraphicEq
                                else -> Icons.Rounded.Mic
                            },
                            contentDescription = strings.tapToSpeak,
                            tint = if (isListening || isSpeaking) Color.Black else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$name • ${if (isSpeaking) strings.companionSpeakingNow else emotionLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                    Text(
                        text = replyText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF4EFE6),
                        maxLines = if (compact) 2 else 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        // Quick Offline Voice Command Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                strings.promptTime,
                strings.promptCar,
                strings.promptBattery,
                strings.promptWisdom,
                strings.promptWeather
            ).forEach { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onVoiceQuery(prompt) },
                    label = {
                        Text(prompt, style = MaterialTheme.typography.labelSmall, color = Color(0xFFF4EFE6))
                    },
                    colors = FilterChipDefaults.filterChipColors(containerColor = Color(0x99121A28)),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = Color(0x384FD1C5)
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawMiniHeart(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.8f)
        cubicTo(
            center.x - radius * 1.4f, center.y + radius * 0.1f,
            center.x - radius * 1.1f, center.y - radius * 1.1f,
            center.x, center.y - radius * 0.35f
        )
        cubicTo(
            center.x + radius * 1.1f, center.y - radius * 1.1f,
            center.x + radius * 1.4f, center.y + radius * 0.1f,
            center.x, center.y + radius * 0.8f
        )
        close()
    }
    drawPath(path, color = color)
}
