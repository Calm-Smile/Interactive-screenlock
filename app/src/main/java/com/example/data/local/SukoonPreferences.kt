package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.CompanionGender
import com.example.data.model.TimeoutOption
import com.example.data.model.UserSettings
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.util.SecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sukoonDataStore: DataStore<Preferences> by preferencesDataStore(name = "sukoon_prefs")

class SukoonPreferences(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language")
        val ACTIVE_WALLPAPER = stringPreferencesKey("active_wallpaper")
        val COMPANION_GENDER = stringPreferencesKey("companion_gender")
        val WEATHER_EFFECT = stringPreferencesKey("weather_effect")
        val TIMEOUT_SECONDS = intPreferencesKey("timeout_seconds")
        val AUTO_UNLOCK_ENABLED = booleanPreferencesKey("auto_unlock_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val OLED_SHIFT_ENABLED = booleanPreferencesKey("oled_shift_enabled")
        val BATTERY_SAVER_AUTO = booleanPreferencesKey("battery_saver_auto")
        val SHOW_WIDGETS_LIVE = booleanPreferencesKey("show_widgets_live")
        val KOI_COUNT = intPreferencesKey("koi_count")
        val GRASS_DENSITY = intPreferencesKey("grass_density")
        val VOICE_TTS_ENABLED = booleanPreferencesKey("voice_tts_enabled")
        val FORCE_LANDSCAPE = booleanPreferencesKey("force_landscape")
        val AUTO_LOCK_DISCONNECT = booleanPreferencesKey("auto_lock_disconnect")
        val PATTERN_HASH = stringPreferencesKey("pattern_hash")
    }

    // Default pattern: L-shape 0 -> 1 -> 2 -> 5 -> 8
    private val defaultPatternHash = SecurityHelper.hashPattern(listOf(0, 1, 2, 5, 8))

    val settingsFlow: Flow<UserSettings> = context.sukoonDataStore.data.map { prefs ->
        UserSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            activeWallpaper = WallpaperMode.fromId(prefs[Keys.ACTIVE_WALLPAPER] ?: WallpaperMode.KOI_POND.id),
            companionGender = CompanionGender.fromId(prefs[Keys.COMPANION_GENDER] ?: CompanionGender.FEMALE.id),
            weatherEffect = WeatherEffect.fromId(prefs[Keys.WEATHER_EFFECT] ?: WeatherEffect.RAIN.id),
            timeoutOption = TimeoutOption.fromSeconds(prefs[Keys.TIMEOUT_SECONDS] ?: TimeoutOption.SEC_30.seconds),
            autoUnlockEnabled = prefs[Keys.AUTO_UNLOCK_ENABLED] ?: true,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            wallpaperDim = prefs[Keys.WALLPAPER_DIM] ?: 0.25f,
            oledShiftEnabled = prefs[Keys.OLED_SHIFT_ENABLED] ?: true,
            batterySaverAuto = prefs[Keys.BATTERY_SAVER_AUTO] ?: true,
            showWidgetsOnLiveWall = prefs[Keys.SHOW_WIDGETS_LIVE] ?: true,
            koiCount = prefs[Keys.KOI_COUNT] ?: 8,
            grassDensity = prefs[Keys.GRASS_DENSITY] ?: 96,
            voiceTtsEnabled = prefs[Keys.VOICE_TTS_ENABLED] ?: true,
            forceLandscapeWatch = prefs[Keys.FORCE_LANDSCAPE] ?: false,
            autoLockOnDisconnect = prefs[Keys.AUTO_LOCK_DISCONNECT] ?: true,
            patternHash = prefs[Keys.PATTERN_HASH] ?: defaultPatternHash
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sukoonDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setWallpaper(mode: WallpaperMode) {
        context.sukoonDataStore.edit { it[Keys.ACTIVE_WALLPAPER] = mode.id }
    }

    suspend fun setCompanionGender(gender: CompanionGender) {
        context.sukoonDataStore.edit { it[Keys.COMPANION_GENDER] = gender.id }
    }

    suspend fun setWeather(effect: WeatherEffect) {
        context.sukoonDataStore.edit { it[Keys.WEATHER_EFFECT] = effect.id }
    }

    suspend fun setTimeout(option: TimeoutOption) {
        context.sukoonDataStore.edit { it[Keys.TIMEOUT_SECONDS] = option.seconds }
    }

    suspend fun setAutoUnlock(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.AUTO_UNLOCK_ENABLED] = enabled }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setWallpaperDim(dim: Float) {
        context.sukoonDataStore.edit { it[Keys.WALLPAPER_DIM] = dim.coerceIn(0f, 0.75f) }
    }

    suspend fun setOledShift(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.OLED_SHIFT_ENABLED] = enabled }
    }

    suspend fun setBatterySaverAuto(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.BATTERY_SAVER_AUTO] = enabled }
    }

    suspend fun setShowWidgetsOnLiveWall(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.SHOW_WIDGETS_LIVE] = enabled }
    }

    suspend fun setKoiCount(count: Int) {
        context.sukoonDataStore.edit { it[Keys.KOI_COUNT] = count.coerceIn(4, 14) }
    }

    suspend fun setGrassDensity(density: Int) {
        context.sukoonDataStore.edit { it[Keys.GRASS_DENSITY] = density.coerceIn(48, 150) }
    }

    suspend fun setVoiceTts(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.VOICE_TTS_ENABLED] = enabled }
    }

    suspend fun setForceLandscapeWatch(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.FORCE_LANDSCAPE] = enabled }
    }

    suspend fun setAutoLockOnDisconnect(enabled: Boolean) {
        context.sukoonDataStore.edit { it[Keys.AUTO_LOCK_DISCONNECT] = enabled }
    }

    suspend fun setPattern(nodes: List<Int>) {
        val hash = SecurityHelper.hashPattern(nodes)
        context.sukoonDataStore.edit { it[Keys.PATTERN_HASH] = hash }
    }
}
