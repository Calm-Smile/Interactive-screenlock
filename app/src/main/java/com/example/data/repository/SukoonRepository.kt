package com.example.data.repository

import com.example.data.local.LockWidgetDao
import com.example.data.local.LockWidgetEntity
import com.example.data.local.SukoonPreferences
import com.example.data.local.TrustedZoneDao
import com.example.data.local.TrustedZoneEntity
import com.example.data.local.UnlockEventDao
import com.example.data.local.UnlockEventEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CompanionGender
import com.example.data.model.TimeoutOption
import com.example.data.model.UserSettings
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.data.model.WidgetType
import kotlinx.coroutines.flow.Flow

class SukoonRepository(
    private val zoneDao: TrustedZoneDao,
    private val widgetDao: LockWidgetDao,
    private val eventDao: UnlockEventDao,
    private val prefs: SukoonPreferences
) {
    val settings: Flow<UserSettings> = prefs.settingsFlow
    val trustedZones: Flow<List<TrustedZoneEntity>> = zoneDao.getAllZones()
    val recentEvents: Flow<List<UnlockEventEntity>> = eventDao.getRecentEvents()

    fun widgetsFor(surfaceMode: String): Flow<List<LockWidgetEntity>> =
        widgetDao.getWidgetsForSurface(surfaceMode)

    suspend fun ensureDefaultWidgets() {
        if (widgetDao.countForSurface("WALL_WATCH") == 0) {
            widgetDao.insertWidgets(defaultWallWatchWidgets())
        }
        if (widgetDao.countForSurface("LIVE_OVERLAY") == 0) {
            widgetDao.insertWidgets(defaultLiveOverlayWidgets())
        }
    }

    suspend fun resetWallWatchWidgets() {
        widgetDao.clearSurface("WALL_WATCH")
        widgetDao.insertWidgets(defaultWallWatchWidgets())
    }

    suspend fun saveWidget(widget: LockWidgetEntity) = widgetDao.insertWidget(widget)
    suspend fun updateWidget(widget: LockWidgetEntity) = widgetDao.updateWidget(widget)
    suspend fun deleteWidget(id: Int) = widgetDao.deleteWidgetById(id)

    suspend fun saveZone(zone: TrustedZoneEntity) = zoneDao.insertZone(zone)
    suspend fun updateZone(zone: TrustedZoneEntity) = zoneDao.updateZone(zone)
    suspend fun deleteZone(id: Int) = zoneDao.deleteZoneById(id)

    suspend fun logUnlock(method: String, label: String) {
        eventDao.insertEvent(UnlockEventEntity(method = method, label = label))
    }

    suspend fun clearEvents() = eventDao.clearAll()

    suspend fun setDarkTheme(enabled: Boolean) = prefs.setDarkTheme(enabled)
    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setWallpaper(mode: WallpaperMode) = prefs.setWallpaper(mode)
    suspend fun setCompanionGender(gender: CompanionGender) = prefs.setCompanionGender(gender)
    suspend fun setWeather(effect: WeatherEffect) = prefs.setWeather(effect)
    suspend fun setTimeout(option: TimeoutOption) = prefs.setTimeout(option)
    suspend fun setAutoUnlock(enabled: Boolean) = prefs.setAutoUnlock(enabled)
    suspend fun setBiometricEnabled(enabled: Boolean) = prefs.setBiometricEnabled(enabled)
    suspend fun setWallpaperDim(dim: Float) = prefs.setWallpaperDim(dim)
    suspend fun setOledShift(enabled: Boolean) = prefs.setOledShift(enabled)
    suspend fun setBatterySaverAuto(enabled: Boolean) = prefs.setBatterySaverAuto(enabled)
    suspend fun setShowWidgetsOnLiveWall(enabled: Boolean) = prefs.setShowWidgetsOnLiveWall(enabled)
    suspend fun setKoiCount(count: Int) = prefs.setKoiCount(count)
    suspend fun setGrassDensity(density: Int) = prefs.setGrassDensity(density)
    suspend fun setVoiceTts(enabled: Boolean) = prefs.setVoiceTts(enabled)
    suspend fun setForceLandscapeWatch(enabled: Boolean) = prefs.setForceLandscapeWatch(enabled)
    suspend fun setAutoLockOnDisconnect(enabled: Boolean) = prefs.setAutoLockOnDisconnect(enabled)
    suspend fun setPattern(nodes: List<Int>) = prefs.setPattern(nodes)

    private fun defaultWallWatchWidgets(): List<LockWidgetEntity> = listOf(
        LockWidgetEntity(
            widgetType = WidgetType.ANALOG_WATCH.id,
            xFraction = 0.05f,
            yFraction = 0.08f,
            widthFraction = 0.44f,
            heightFraction = 0.25f,
            configValue = "local",
            surfaceMode = "WALL_WATCH",
            zOrder = 1
        ),
        LockWidgetEntity(
            widgetType = WidgetType.DIGITAL_CLOCK.id,
            xFraction = 0.52f,
            yFraction = 0.09f,
            widthFraction = 0.43f,
            heightFraction = 0.13f,
            configValue = "local",
            surfaceMode = "WALL_WATCH",
            zOrder = 2
        ),
        LockWidgetEntity(
            widgetType = WidgetType.DATE_HIJRI.id,
            xFraction = 0.52f,
            yFraction = 0.24f,
            widthFraction = 0.43f,
            heightFraction = 0.09f,
            configValue = "",
            surfaceMode = "WALL_WATCH",
            zOrder = 3
        ),
        LockWidgetEntity(
            widgetType = WidgetType.WORLD_CLOCK.id,
            xFraction = 0.05f,
            yFraction = 0.36f,
            widthFraction = 0.43f,
            heightFraction = 0.12f,
            configValue = "riyadh",
            surfaceMode = "WALL_WATCH",
            zOrder = 4
        ),
        LockWidgetEntity(
            widgetType = WidgetType.WORLD_CLOCK.id,
            xFraction = 0.52f,
            yFraction = 0.36f,
            widthFraction = 0.43f,
            heightFraction = 0.12f,
            configValue = "london",
            surfaceMode = "WALL_WATCH",
            zOrder = 5
        ),
        LockWidgetEntity(
            widgetType = WidgetType.WEATHER_PILL.id,
            xFraction = 0.05f,
            yFraction = 0.51f,
            widthFraction = 0.44f,
            heightFraction = 0.11f,
            configValue = "",
            surfaceMode = "WALL_WATCH",
            zOrder = 6
        ),
        LockWidgetEntity(
            widgetType = WidgetType.BATTERY_RING.id,
            xFraction = 0.52f,
            yFraction = 0.51f,
            widthFraction = 0.43f,
            heightFraction = 0.11f,
            configValue = "",
            surfaceMode = "WALL_WATCH",
            zOrder = 7
        ),
        LockWidgetEntity(
            widgetType = WidgetType.AUTO_STATUS.id,
            xFraction = 0.05f,
            yFraction = 0.65f,
            widthFraction = 0.90f,
            heightFraction = 0.10f,
            configValue = "",
            surfaceMode = "WALL_WATCH",
            zOrder = 8
        )
    )

    private fun defaultLiveOverlayWidgets(): List<LockWidgetEntity> = listOf(
        LockWidgetEntity(
            widgetType = WidgetType.DIGITAL_CLOCK.id,
            xFraction = 0.06f,
            yFraction = 0.10f,
            widthFraction = 0.88f,
            heightFraction = 0.15f,
            configValue = "local",
            surfaceMode = "LIVE_OVERLAY",
            zOrder = 1
        ),
        LockWidgetEntity(
            widgetType = WidgetType.WEATHER_PILL.id,
            xFraction = 0.06f,
            yFraction = 0.27f,
            widthFraction = 0.44f,
            heightFraction = 0.09f,
            configValue = "",
            surfaceMode = "LIVE_OVERLAY",
            zOrder = 2
        ),
        LockWidgetEntity(
            widgetType = WidgetType.AUTO_STATUS.id,
            xFraction = 0.52f,
            yFraction = 0.27f,
            widthFraction = 0.42f,
            heightFraction = 0.09f,
            configValue = "",
            surfaceMode = "LIVE_OVERLAY",
            zOrder = 3
        )
    )
}
