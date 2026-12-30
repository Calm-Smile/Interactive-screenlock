package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.data.local.LockWidgetEntity
import com.example.data.model.AssistantMessage
import com.example.data.model.CompanionGender
import com.example.data.model.RobotEmotion
import com.example.data.model.SystemTelemetry
import com.example.data.model.UserSettings
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.data.model.WidgetType
import com.example.ui.components.FreeformWidgetCanvas
import com.example.ui.components.PatternLockPad
import com.example.ui.components.UnlockShockwaveOverlay
import com.example.ui.wallpapers.AiCompanionCanvas
import com.example.ui.wallpapers.AuroraFluxCanvas
import com.example.ui.wallpapers.GestureCompanionCanvas
import com.example.ui.wallpapers.GrassFieldCanvas
import com.example.ui.wallpapers.KoiPondCanvas
import com.example.ui.wallpapers.WeatherEffectsCanvas
import com.example.util.LocalSukoonStrings
import com.example.util.SecurityHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveLockScreen(
    settings: UserSettings,
    telemetry: SystemTelemetry,
    wallWatchWidgets: List<LockWidgetEntity>,
    liveOverlayWidgets: List<LockWidgetEntity>,
    robotEmotion: RobotEmotion,
    isListening: Boolean,
    isSpeaking: Boolean,
    lastMessage: AssistantMessage?,
    unlockRippleTrigger: Long,
    onExit: () -> Unit,
    onToggleAutoSim: () -> Unit,
    onUnlockSuccess: (method: String, label: String) -> Unit,
    onSwitchWallpaper: (WallpaperMode) -> Unit,
    onSelectCompanionGender: (CompanionGender) -> Unit,
    onSwitchWeather: (WeatherEffect) -> Unit,
    onVoiceQuery: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onRobotTapped: () -> Unit,
    onUpdateWidget: (LockWidgetEntity) -> Unit,
    onDeleteWidget: (Int) -> Unit,
    onAddWidget: (WidgetType, String) -> Unit,
    onResetLayout: () -> Unit,
    onToggleLandscape: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalSukoonStrings.current
    val lowPower = settings.batterySaverAuto && telemetry.batteryPercent < 20

    var showPatternSheet by remember { mutableStateOf(false) }
    var patternError by remember { mutableStateOf(false) }
    var editWidgetsMode by remember { mutableStateOf(false) }
    var showAddWidgetSheet by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartListening()
        } else {
            onShowToast(strings.micPermissionNeeded)
        }
    }

    BackHandler {
        when {
            editWidgetsMode -> editWidgetsMode = false
            showPatternSheet -> showPatternSheet = false
            showAddWidgetSheet -> showAddWidgetSheet = false
            else -> onExit()
        }
    }

    val isWatchMode = settings.activeWallpaper == WallpaperMode.WALL_WATCH
    val activeSurface = if (isWatchMode) "WALL_WATCH" else "LIVE_OVERLAY"
    val activeWidgets = if (isWatchMode) wallWatchWidgets else liveOverlayWidgets
    val effectiveLandscape = isWatchMode && (settings.forceLandscapeWatch || telemetry.isGravityLandscape)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04060A))
    ) {
        // 1. Live Interactive Wallpaper Background Layer
        when (settings.activeWallpaper) {
            WallpaperMode.KOI_POND -> KoiPondCanvas(
                koiCount = settings.koiCount,
                lowPowerMode = lowPower,
                dimScrim = settings.wallpaperDim
            )

            WallpaperMode.GRASS_FIELD -> GrassFieldCanvas(
                density = settings.grassDensity,
                lowPowerMode = lowPower,
                dimScrim = settings.wallpaperDim
            )

            WallpaperMode.GESTURE_COMPANION -> GestureCompanionCanvas(
                gender = settings.companionGender,
                language = settings.language,
                emotion = robotEmotion,
                isListening = isListening,
                isSpeaking = isSpeaking,
                lastMessage = lastMessage,
                lowPowerMode = lowPower,
                dimScrim = settings.wallpaperDim,
                onSelectGender = onSelectCompanionGender,
                onVoiceQuery = onVoiceQuery,
                onMicClick = {
                    if (isListening) {
                        onStopListening()
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) onStartListening()
                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onUnlockTriggered = {
                    onUnlockSuccess("GESTURE", strings.companionGenderLabel(settings.companionGender))
                }
            )

            WallpaperMode.AURORA_FLUX -> AuroraFluxCanvas(
                lowPowerMode = lowPower,
                dimScrim = settings.wallpaperDim
            )

            WallpaperMode.WALL_WATCH -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF101929), Color(0xFF06090F), Color(0xFF020407))
                        )
                    )
            )

            WallpaperMode.AI_COMPANION -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF050811), Color(0xFF0C1726), Color(0xFF050A12))
                        )
                    )
            ) {
                WeatherEffectsCanvas(
                    weather = settings.weatherEffect,
                    lowPowerMode = lowPower
                )
                AiCompanionCanvas(
                    emotion = robotEmotion,
                    isListening = isListening,
                    lowPowerMode = lowPower,
                    onRobotTapped = onRobotTapped,
                    modifier = Modifier.padding(bottom = 170.dp)
                )
            }
        }

        // 2. Draggable & Resizable Widget Layer (Full screen in Wall Watch, optional overlay on Live Walls)
        if (isWatchMode || (settings.showWidgetsOnLiveWall && settings.activeWallpaper !in listOf(WallpaperMode.AI_COMPANION, WallpaperMode.GESTURE_COMPANION))) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 56.dp, bottom = 126.dp)
                    .graphicsLayer {
                        if (effectiveLandscape) {
                            rotationZ = if (telemetry.deviceGravityDegrees == -90f) -90f else 90f
                            scaleX = 0.72f
                            scaleY = 0.72f
                        }
                    }
            ) {
                FreeformWidgetCanvas(
                    widgets = activeWidgets,
                    language = settings.language,
                    weather = settings.weatherEffect,
                    telemetry = telemetry,
                    editMode = editWidgetsMode,
                    oledShiftEnabled = settings.oledShiftEnabled,
                    onUpdateWidget = onUpdateWidget,
                    onDeleteWidget = onDeleteWidget
                )
            }
        }

        // 3. Top Glass Bar (Exit, Mode Switcher Pills, Landscape/Edit buttons)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color(0x990C111B),
                shape = CircleShape,
                modifier = Modifier.border(1.dp, Color(0x28FFFFFF), CircleShape)
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lock_exit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backToStudio,
                        tint = Color(0xFFF4EFE6)
                    )
                }
            }

            // Quick Atmosphere Dots/Pills
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WallpaperMode.entries.forEach { mode ->
                    val selected = settings.activeWallpaper == mode
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else Color(0x880D131E),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onSwitchWallpaper(mode) }
                            .testTag("lock_mode_${mode.id}")
                    ) {
                        Text(
                            text = strings.wallpaperName(mode).split(" ").first(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFD5DCE8),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Edit Widgets & Landscape Rotate actions
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isWatchMode) {
                    Surface(
                        color = if (effectiveLandscape) MaterialTheme.colorScheme.secondary.copy(alpha = 0.26f)
                        else Color(0x990C111B),
                        shape = CircleShape,
                        modifier = Modifier.border(1.dp, Color(0x28FFFFFF), CircleShape)
                    ) {
                        IconButton(
                            onClick = onToggleLandscape,
                            modifier = Modifier.testTag("wall_watch_rotate_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenRotation,
                                contentDescription = strings.rotateLandscape,
                                tint = if (effectiveLandscape) MaterialTheme.colorScheme.secondary else Color(0xFFF4EFE6)
                            )
                        }
                    }
                }

                if (isWatchMode || (settings.showWidgetsOnLiveWall && settings.activeWallpaper !in listOf(WallpaperMode.AI_COMPANION, WallpaperMode.GESTURE_COMPANION))) {
                    Surface(
                        color = if (editWidgetsMode) MaterialTheme.colorScheme.primary else Color(0x990C111B),
                        shape = CircleShape,
                        modifier = Modifier.border(1.dp, Color(0x28FFFFFF), CircleShape)
                    ) {
                        IconButton(
                            onClick = { editWidgetsMode = !editWidgetsMode },
                            modifier = Modifier.testTag("toggle_edit_widgets_btn")
                        ) {
                            Icon(
                                imageVector = if (editWidgetsMode) Icons.Rounded.Check else Icons.Rounded.DashboardCustomize,
                                contentDescription = if (editWidgetsMode) strings.doneEditing else strings.editWidgets,
                                tint = if (editWidgetsMode) Color.Black else Color(0xFFF4EFE6)
                            )
                        }
                    }
                }
            }
        }

        // 4. Edit Mode Secondary Toolbar
        AnimatedVisibility(
            visible = editWidgetsMode,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 60.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showAddWidgetSheet = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.testTag("add_widget_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addWidget, style = MaterialTheme.typography.labelLarge)
                }
                if (isWatchMode) {
                    OutlinedButton(
                        onClick = onResetLayout,
                        modifier = Modifier.testTag("reset_layout_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.resetLayout, style = MaterialTheme.typography.labelLarge, color = Color(0xFFF4EFE6))
                    }
                }
            }
        }

        // 5. AI Companion Voice Dock (only visible in AI_COMPANION mode)
        if (settings.activeWallpaper == WallpaperMode.AI_COMPANION && !editWidgetsMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 112.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Reply Bubble
                Surface(
                    color = Color(0xCC0C121D),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0x384FD1C5), RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${strings.aiName} • ${strings.emotionLabel(robotEmotion)} • ${strings.aiOfflineNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lastMessage?.reply ?: strings.offlinePrivacyBadge,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF4EFE6),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Weather quick selector + Voice Command Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickPrompts = listOf(
                        strings.promptTime,
                        strings.promptCar,
                        strings.promptBattery,
                        strings.promptWisdom,
                        strings.promptRain,
                        strings.promptSnow,
                        strings.promptDesert,
                        strings.promptUnlock
                    )
                    quickPrompts.forEach { prompt ->
                        FilterChip(
                            selected = false,
                            onClick = { onVoiceQuery(prompt) },
                            label = {
                                Text(prompt, style = MaterialTheme.typography.labelMedium, color = Color(0xFFF4EFE6))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0x99121A28)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = Color(0x444FD1C5)
                            )
                        )
                    }
                }

                // Weather effect pills + Mic Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = if (isListening) MaterialTheme.colorScheme.primary else Color(0xCC121A28),
                        shape = CircleShape,
                        modifier = Modifier
                            .border(
                                1.5.dp,
                                if (isListening) Color.White else MaterialTheme.colorScheme.secondary,
                                CircleShape
                            )
                            .clickable {
                                if (isListening) {
                                    onStopListening()
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onStartListening()
                                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                            .testTag("ai_mic_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = strings.tapToSpeak,
                                tint = if (isListening) Color.Black else MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isListening) strings.listeningNow else strings.tapToSpeak,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isListening) Color.Black else Color(0xFFF4EFE6)
                            )
                        }
                    }
                }
            }
        }

        // 6. Subtle Interactive Touch Hint on Live Wallpapers
        if (!editWidgetsMode && settings.activeWallpaper in listOf(
                WallpaperMode.KOI_POND,
                WallpaperMode.GRASS_FIELD,
                WallpaperMode.AURORA_FLUX
            )
        ) {
            val hint = when (settings.activeWallpaper) {
                WallpaperMode.KOI_POND -> strings.touchHintKoi
                WallpaperMode.GRASS_FIELD -> strings.touchHintGrass
                else -> strings.touchHintAurora
            }
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0x99F4EFE6),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 112.dp)
            )
        }

        // 7. Bottom Unlock Dock: Android Auto Seamless + Biometric + Pattern Fallback
        if (!editWidgetsMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Android Auto Primary Hands-Free Unlock Action
                    Button(
                        onClick = {
                            if (telemetry.isAutoConnected && settings.autoUnlockEnabled) {
                                onUnlockSuccess("ANDROID_AUTO", telemetry.simulatedVehicleName)
                            } else {
                                onToggleAutoSim()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (telemetry.isAutoConnected) Color(0xFF48BB78) else MaterialTheme.colorScheme.primary,
                            contentColor = Color(0xFF06080D)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("lock_auto_unlock_btn")
                    ) {
                        Icon(
                            imageVector = if (telemetry.isAutoConnected) Icons.Rounded.LockOpen else Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (telemetry.isAutoConnected) strings.unlockWithAuto else strings.testAutoLink,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }

                    // Biometric Fallback Button
                    if (settings.biometricEnabled) {
                        Surface(
                            color = Color(0xCC121A28),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(52.dp)
                                .border(1.dp, Color(0x44E6B86A), CircleShape)
                                .clickable {
                                    val activity = context as? FragmentActivity
                                    if (activity != null && SecurityHelper.isBiometricAvailable(context)) {
                                        SecurityHelper.promptBiometric(
                                            activity = activity,
                                            title = strings.appName,
                                            subtitle = strings.useBiometric,
                                            negativeText = strings.usePattern,
                                            onSuccess = { onUnlockSuccess("BIOMETRIC", strings.useBiometric) },
                                            onFallback = { showPatternSheet = true },
                                            onError = { msg ->
                                                onShowToast(msg.ifBlank { strings.biometricFailed })
                                                showPatternSheet = true
                                            }
                                        )
                                    } else {
                                        onShowToast(strings.biometricUnavailable)
                                        showPatternSheet = true
                                    }
                                }
                                .testTag("lock_biometric_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = strings.useBiometric,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // Pattern Lock Fallback Button
                    Surface(
                        color = Color(0xCC121A28),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(52.dp)
                            .border(1.dp, Color(0x444FD1C5), CircleShape)
                            .clickable {
                                patternError = false
                                showPatternSheet = true
                            }
                            .testTag("lock_pattern_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = strings.usePattern,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // 8. Expanding Unlock Shockwave Transition
        UnlockShockwaveOverlay(
            triggerKey = unlockRippleTrigger,
            modifier = Modifier.fillMaxSize()
        )
    }

    // Pattern Lock Modal Sheet
    if (showPatternSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPatternSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (patternError) strings.patternWrong else strings.drawPatternPrompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (patternError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.defaultPatternHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                PatternLockPad(
                    isError = patternError,
                    onPatternComplete = { nodes ->
                        if (SecurityHelper.verifyPattern(nodes, settings.patternHash)) {
                            patternError = false
                            showPatternSheet = false
                            onUnlockSuccess("PATTERN", strings.usePattern)
                        } else {
                            patternError = true
                            SecurityHelper.triggerHaptic(context, strong = true)
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { showPatternSheet = false }) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.cancel)
                }
            }
        }
    }

    // Add Widget Picker Sheet
    if (showAddWidgetSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddWidgetSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.addWidget,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                WidgetType.entries.forEach { wType ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAddWidget(wType, activeSurface)
                                showAddWidgetSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.widgetName(wType),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
