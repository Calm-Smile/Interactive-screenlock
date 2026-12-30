package com.example

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.NavTab
import com.example.ui.SukoonViewModel
import com.example.ui.screens.AtmospheresScreen
import com.example.ui.screens.LiveLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VaultHomeScreen
import com.example.ui.screens.ZonesScreen
import com.example.ui.theme.SukoonTheme
import com.example.util.LocalSukoonStrings
import com.example.util.stringsFor

class MainActivity : FragmentActivity() {

    private val viewModel: SukoonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
            val zones by viewModel.trustedZones.collectAsStateWithLifecycle()
            val wallWatchWidgets by viewModel.wallWatchWidgets.collectAsStateWithLifecycle()
            val liveOverlayWidgets by viewModel.liveOverlayWidgets.collectAsStateWithLifecycle()
            val events by viewModel.recentEvents.collectAsStateWithLifecycle()
            val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
            val isLockOpen by viewModel.isLockScreenOpen.collectAsStateWithLifecycle()
            val rippleTrigger by viewModel.unlockRippleTrigger.collectAsStateWithLifecycle()
            val robotEmotion by viewModel.robotEmotion.collectAsStateWithLifecycle()
            val isListening by viewModel.isListening.collectAsStateWithLifecycle()
            val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
            val lastMessage by viewModel.lastAssistantMessage.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

            val strings = remember(settings.language) { stringsFor(settings.language) }
            val layoutDirection = if (settings.language == AppLanguage.ARABIC) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(toastMessage) {
                toastMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }
            }

            CompositionLocalProvider(
                LocalSukoonStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                SukoonTheme(darkTheme = settings.darkTheme) {
                    AnimatedContent(
                        targetState = isLockOpen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "sukoon_root_transition"
                    ) { showingLock ->
                        if (showingLock) {
                            LiveLockScreen(
                                settings = settings,
                                telemetry = telemetry,
                                wallWatchWidgets = wallWatchWidgets,
                                liveOverlayWidgets = liveOverlayWidgets,
                                robotEmotion = robotEmotion,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                lastMessage = lastMessage,
                                unlockRippleTrigger = rippleTrigger,
                                onExit = { viewModel.closeLockScreen() },
                                onToggleAutoSim = { viewModel.toggleSimulatedAutoLink() },
                                onUnlockSuccess = { method, label ->
                                    viewModel.completeUnlock(method, label)
                                },
                                onSwitchWallpaper = { viewModel.setWallpaper(it) },
                                onSelectCompanionGender = { viewModel.setCompanionGender(it) },
                                onSwitchWeather = { viewModel.setWeather(it) },
                                onVoiceQuery = { viewModel.handleAssistantQuery(it) },
                                onStartListening = { viewModel.startVoiceListening() },
                                onStopListening = { viewModel.stopVoiceListening() },
                                onRobotTapped = { viewModel.cycleRobotEmotion() },
                                onUpdateWidget = { viewModel.updateWidget(it) },
                                onDeleteWidget = { viewModel.deleteWidget(it) },
                                onAddWidget = { type, surface -> viewModel.addWidget(type, surface) },
                                onResetLayout = { viewModel.resetWallWatchLayout() },
                                onToggleLandscape = {
                                    viewModel.setForceLandscape(!settings.forceLandscapeWatch)
                                },
                                onShowToast = { viewModel.showToast(it) }
                            )
                        } else {
                            if (selectedTab != NavTab.VAULT) {
                                BackHandler { viewModel.selectTab(NavTab.VAULT) }
                            }
                            AdaptiveStudioShell(
                                selectedTab = selectedTab,
                                onSelectTab = { viewModel.selectTab(it) },
                                snackbarHostState = snackbarHostState
                            ) {
                                when (selectedTab) {
                                    NavTab.VAULT -> VaultHomeScreen(
                                        settings = settings,
                                        telemetry = telemetry,
                                        events = events,
                                        onOpenLockScreen = { viewModel.openLockScreen() },
                                        onToggleAutoSim = { viewModel.toggleSimulatedAutoLink() },
                                        onOpenStyles = { viewModel.selectTab(NavTab.STYLES) },
                                        onClearEvents = { viewModel.clearEvents() }
                                    )

                                    NavTab.STYLES -> AtmospheresScreen(
                                        settings = settings,
                                        onSelectWallpaper = { viewModel.setWallpaper(it) },
                                        onSelectCompanionGender = { viewModel.setCompanionGender(it) },
                                        onPreviewLive = { mode ->
                                            viewModel.setWallpaper(mode)
                                            viewModel.openLockScreen()
                                        },
                                        onSelectWeather = { viewModel.setWeather(it) },
                                        onKoiCountChange = { viewModel.setKoiCount(it) },
                                        onGrassDensityChange = { viewModel.setGrassDensity(it) },
                                        onDimScrimChange = { viewModel.setWallpaperDim(it) },
                                        onToggleOverlayWidgets = { viewModel.setShowWidgetsOnLiveWall(it) }
                                    )

                                    NavTab.ZONES -> ZonesScreen(
                                        zones = zones,
                                        onAddZone = { name, id, type, lat, lon, r ->
                                            viewModel.addZone(name, id, type, lat, lon, r)
                                        },
                                        onToggleZone = { viewModel.toggleZone(it) },
                                        onDeleteZone = { viewModel.deleteZone(it) },
                                        onShowToast = { viewModel.showToast(it) }
                                    )

                                    NavTab.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        onToggleDark = { viewModel.setDarkTheme(it) },
                                        onSelectLanguage = { viewModel.setLanguage(it) },
                                        onSelectTimeout = { viewModel.setTimeout(it) },
                                        onToggleAutoUnlock = { viewModel.setAutoUnlock(it) },
                                        onToggleAutoLockDisconnect = { viewModel.setAutoLockOnDisconnect(it) },
                                        onToggleBiometric = { viewModel.setBiometric(it) },
                                        onToggleOledShift = { viewModel.setOledShift(it) },
                                        onToggleBatterySaver = { viewModel.setBatterySaver(it) },
                                        onToggleVoiceTts = { viewModel.setVoiceTts(it) },
                                        onToggleForceLandscape = { viewModel.setForceLandscape(it) },
                                        onSavePattern = { viewModel.savePattern(it) },
                                        onShowToast = { viewModel.showToast(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveStudioShell(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit
) {
    val strings = LocalSukoonStrings.current

    val navItems = listOf(
        Triple(NavTab.VAULT, strings.navVault, Icons.Rounded.Shield to Icons.Outlined.Shield),
        Triple(NavTab.STYLES, strings.navStyles, Icons.Rounded.Palette to Icons.Outlined.Palette),
        Triple(NavTab.ZONES, strings.navZones, Icons.Rounded.DirectionsCar to Icons.Outlined.DirectionsCar),
        Triple(NavTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings to Icons.Outlined.Settings)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { _ ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val active = selectedTab == tab
                            NavigationRailItem(
                                selected = active,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (active) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 760.dp)) {
                            content()
                        }
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val active = selectedTab == tab
                            NavigationBarItem(
                                selected = active,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (active) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    content()
                }
            }
        }
    }
}
