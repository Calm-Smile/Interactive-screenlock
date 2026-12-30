package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LockWidgetEntity
import com.example.data.local.SukoonDatabase
import com.example.data.local.SukoonPreferences
import com.example.data.local.TrustedZoneEntity
import com.example.data.local.UnlockEventEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AssistantMessage
import com.example.data.model.CompanionGender
import com.example.data.model.NavTab
import com.example.data.model.RobotEmotion
import com.example.data.model.SystemTelemetry
import com.example.data.model.TimeoutOption
import com.example.data.model.UserSettings
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.data.model.WidgetType
import com.example.data.repository.SukoonRepository
import com.example.util.GravityOrientationTracker
import com.example.util.OfflineAssistantEngine
import com.example.util.SecurityHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SukoonViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SukoonDatabase.getInstance(application)
    private val prefs = SukoonPreferences(application)
    val repository = SukoonRepository(
        zoneDao = db.trustedZoneDao(),
        widgetDao = db.lockWidgetDao(),
        eventDao = db.unlockEventDao(),
        prefs = prefs
    )

    val assistantEngine = OfflineAssistantEngine(application)

    val settings: StateFlow<UserSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val trustedZones: StateFlow<List<TrustedZoneEntity>> = repository.trustedZones.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val wallWatchWidgets: StateFlow<List<LockWidgetEntity>> =
        repository.widgetsFor("WALL_WATCH").stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val liveOverlayWidgets: StateFlow<List<LockWidgetEntity>> =
        repository.widgetsFor("LIVE_OVERLAY").stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentEvents: StateFlow<List<UnlockEventEntity>> = repository.recentEvents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(NavTab.VAULT)
    val selectedTab: StateFlow<NavTab> = _selectedTab.asStateFlow()

    private val _isLockScreenOpen = MutableStateFlow(false)
    val isLockScreenOpen: StateFlow<Boolean> = _isLockScreenOpen.asStateFlow()

    private val _unlockRippleTrigger = MutableStateFlow(0L)
    val unlockRippleTrigger: StateFlow<Long> = _unlockRippleTrigger.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _telemetry = MutableStateFlow(SystemTelemetry())
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    private val _robotEmotion = MutableStateFlow(RobotEmotion.CALM)
    val robotEmotion: StateFlow<RobotEmotion> = _robotEmotion.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _lastAssistantMessage = MutableStateFlow<AssistantMessage?>(null)
    val lastAssistantMessage: StateFlow<AssistantMessage?> = _lastAssistantMessage.asStateFlow()

    private val gravityTracker = GravityOrientationTracker(application) { reading ->
        _telemetry.update {
            it.copy(
                deviceGravityDegrees = reading.rotationDegrees,
                isGravityLandscape = reading.isLandscape
            )
        }
    }

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshTelemetry()
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureDefaultWidgets()
        }
        refreshTelemetry()
        gravityTracker.start()
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction("android.app.action.ENTER_CAR_MODE")
                addAction("android.app.action.EXIT_CAR_MODE")
                addAction("androidx.car.app.connection.action.CAR_CONNECTION_UPDATED")
            }
            ContextCompat.registerReceiver(
                application,
                systemReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (_: Exception) {
        }
    }

    override fun onCleared() {
        super.onCleared()
        gravityTracker.stop()
        assistantEngine.release()
        try {
            getApplication<Application>().unregisterReceiver(systemReceiver)
        } catch (_: Exception) {
        }
    }

    fun refreshTelemetry() {
        val ctx = getApplication<Application>()
        val (pct, charging) = SecurityHelper.readBatteryStatus(ctx)
        val carMode = SecurityHelper.isCarModeActive(ctx)
        val btName = SecurityHelper.detectBondedCarBluetoothName(ctx)
        _telemetry.update {
            it.copy(
                batteryPercent = pct,
                isCharging = charging,
                realCarModeConnected = carMode,
                bluetoothCarName = btName
            )
        }
    }

    fun selectTab(tab: NavTab) {
        _selectedTab.value = tab
    }

    fun openLockScreen() {
        refreshTelemetry()
        _isLockScreenOpen.value = true
    }

    fun closeLockScreen() {
        _isLockScreenOpen.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun toggleSimulatedAutoLink() {
        val willConnect = !_telemetry.value.simulatedAutoConnected
        val firstZone = trustedZones.value.firstOrNull()?.name ?: "Android Auto"
        _telemetry.update {
            it.copy(
                simulatedAutoConnected = willConnect,
                simulatedVehicleName = firstZone
            )
        }
        SecurityHelper.triggerHaptic(getApplication(), strong = willConnect)
        if (willConnect) {
            _robotEmotion.value = RobotEmotion.CELEBRATORY
            if (_isLockScreenOpen.value && settings.value.autoUnlockEnabled) {
                completeUnlock("ANDROID_AUTO", firstZone)
            }
        } else if (settings.value.autoLockOnDisconnect) {
            _robotEmotion.value = RobotEmotion.PROTECTIVE
        }
    }

    fun completeUnlock(method: String, label: String, exitLockScreenAfter: Boolean = true) {
        SecurityHelper.triggerHaptic(getApplication(), strong = true)
        _unlockRippleTrigger.value = System.currentTimeMillis()
        _robotEmotion.value = RobotEmotion.CELEBRATORY
        viewModelScope.launch {
            repository.logUnlock(method, label)
            if (exitLockScreenAfter) {
                delay(650)
                _isLockScreenOpen.value = false
                _toastMessage.value = if (settings.value.language == AppLanguage.ARABIC) {
                    "تم الفتح بنجاح عبر $label"
                } else {
                    "Unlocked smoothly via $label"
                }
            }
        }
    }

    fun handleAssistantQuery(query: String) {
        val currentSettings = settings.value
        val tel = _telemetry.value
        _robotEmotion.value = RobotEmotion.THINKING
        viewModelScope.launch {
            delay(280)
            val result = assistantEngine.processCommand(
                rawQuery = query,
                language = currentSettings.language,
                batteryPercent = tel.batteryPercent,
                isCharging = tel.isCharging,
                isAutoConnected = tel.isAutoConnected,
                currentWeather = currentSettings.weatherEffect
            )
            _robotEmotion.value = result.emotion
            _lastAssistantMessage.value = AssistantMessage(
                userQuery = query,
                reply = result.reply,
                emotion = result.emotion
            )
            // Always animate mouth & gesturing hands smoothly for the reply duration even on silent emulators
            val estimatedMs = (result.reply.length * 62L).coerceIn(1600L, 4800L)
            _isSpeaking.value = true
            val speakingFallbackJob = viewModelScope.launch {
                delay(estimatedMs)
                _isSpeaking.value = false
            }
            assistantEngine.speak(
                text = result.reply,
                language = currentSettings.language,
                enabled = currentSettings.voiceTtsEnabled,
                gender = currentSettings.companionGender,
                onSpeakingChanged = { speaking ->
                    if (!speaking) speakingFallbackJob.cancel()
                    _isSpeaking.value = speaking
                }
            )
            result.newWeather?.let { newWeather ->
                repository.setWeather(newWeather)
            }
            if (result.requestUnlock) {
                completeUnlock("VOICE", "Noor Offline Voice")
            }
        }
    }

    fun startVoiceListening() {
        _isListening.value = true
        _robotEmotion.value = RobotEmotion.LISTENING
        assistantEngine.startOfflineListening(
            language = settings.value.language,
            onPartialOrReady = { _robotEmotion.value = RobotEmotion.LISTENING },
            onResult = { spoken ->
                _isListening.value = false
                handleAssistantQuery(spoken)
            },
            onError = { err ->
                _isListening.value = false
                _robotEmotion.value = RobotEmotion.CURIOUS
                if (err.isNotBlank()) _toastMessage.value = err
            }
        )
    }

    fun stopVoiceListening() {
        assistantEngine.stopListening()
        _isListening.value = false
        _robotEmotion.value = RobotEmotion.CALM
    }

    fun cycleRobotEmotion() {
        val emotions = RobotEmotion.entries
        val next = emotions[(emotions.indexOf(_robotEmotion.value) + 1) % emotions.size]
        _robotEmotion.value = next
    }

    // Settings mutations
    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch { repository.setDarkTheme(enabled) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }
    fun setWallpaper(mode: WallpaperMode) = viewModelScope.launch { repository.setWallpaper(mode) }
    fun setCompanionGender(gender: CompanionGender) = viewModelScope.launch { repository.setCompanionGender(gender) }
    fun setWeather(effect: WeatherEffect) = viewModelScope.launch { repository.setWeather(effect) }
    fun setTimeout(option: TimeoutOption) = viewModelScope.launch { repository.setTimeout(option) }
    fun setAutoUnlock(enabled: Boolean) = viewModelScope.launch { repository.setAutoUnlock(enabled) }
    fun setBiometric(enabled: Boolean) = viewModelScope.launch { repository.setBiometricEnabled(enabled) }
    fun setWallpaperDim(dim: Float) = viewModelScope.launch { repository.setWallpaperDim(dim) }
    fun setOledShift(enabled: Boolean) = viewModelScope.launch { repository.setOledShift(enabled) }
    fun setBatterySaver(enabled: Boolean) = viewModelScope.launch { repository.setBatterySaverAuto(enabled) }
    fun setShowWidgetsOnLiveWall(enabled: Boolean) = viewModelScope.launch { repository.setShowWidgetsOnLiveWall(enabled) }
    fun setKoiCount(count: Int) = viewModelScope.launch { repository.setKoiCount(count) }
    fun setGrassDensity(density: Int) = viewModelScope.launch { repository.setGrassDensity(density) }
    fun setVoiceTts(enabled: Boolean) = viewModelScope.launch { repository.setVoiceTts(enabled) }
    fun setForceLandscape(enabled: Boolean) = viewModelScope.launch { repository.setForceLandscapeWatch(enabled) }
    fun setAutoLockOnDisconnect(enabled: Boolean) = viewModelScope.launch { repository.setAutoLockOnDisconnect(enabled) }
    fun savePattern(nodes: List<Int>) = viewModelScope.launch { repository.setPattern(nodes) }

    // Zones CRUD
    fun addZone(
        name: String,
        identifier: String,
        connectionType: String,
        lat: Double?,
        lon: Double?,
        radiusMeters: Int
    ) = viewModelScope.launch {
        repository.saveZone(
            TrustedZoneEntity(
                name = name.trim(),
                vehicleIdentifier = identifier.trim().ifBlank { "Android Auto Head Unit" },
                connectionType = connectionType,
                latitude = lat,
                longitude = lon,
                radiusMeters = radiusMeters,
                autoUnlockEnabled = true,
                lastConnectedAt = null
            )
        )
    }

    fun toggleZone(zone: TrustedZoneEntity) = viewModelScope.launch {
        repository.updateZone(zone.copy(autoUnlockEnabled = !zone.autoUnlockEnabled))
    }

    fun deleteZone(id: Int) = viewModelScope.launch { repository.deleteZone(id) }
    fun clearEvents() = viewModelScope.launch { repository.clearEvents() }

    // Widget CRUD & drag/resize
    fun addWidget(type: WidgetType, surfaceMode: String, configValue: String = "") = viewModelScope.launch {
        val defaultW = when (type) {
            WidgetType.ANALOG_WATCH -> 0.42f
            WidgetType.DIGITAL_CLOCK -> 0.62f
            WidgetType.AUTO_STATUS -> 0.72f
            WidgetType.FOCUS_QUOTE -> 0.76f
            else -> 0.42f
        }
        val defaultH = when (type) {
            WidgetType.ANALOG_WATCH -> 0.24f
            WidgetType.DIGITAL_CLOCK -> 0.13f
            else -> 0.11f
        }
        repository.saveWidget(
            LockWidgetEntity(
                widgetType = type.id,
                xFraction = 0.12f,
                yFraction = 0.22f,
                widthFraction = defaultW,
                heightFraction = defaultH,
                configValue = configValue.ifBlank { if (type == WidgetType.WORLD_CLOCK) "dubai" else "" },
                surfaceMode = surfaceMode,
                zOrder = 20
            )
        )
    }

    fun updateWidget(widget: LockWidgetEntity) = viewModelScope.launch {
        repository.updateWidget(widget)
    }

    fun deleteWidget(id: Int) = viewModelScope.launch {
        repository.deleteWidget(id)
    }

    fun resetWallWatchLayout() = viewModelScope.launch {
        repository.resetWallWatchWidgets()
    }
}
