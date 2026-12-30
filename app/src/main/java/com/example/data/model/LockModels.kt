package com.example.data.model

enum class WallpaperMode(val id: String) {
    KOI_POND("koi_pond"),
    GRASS_FIELD("grass_field"),
    GESTURE_COMPANION("gesture_companion"),
    AI_COMPANION("ai_companion"),
    WALL_WATCH("wall_watch"),
    AURORA_FLUX("aurora_flux");

    companion object {
        fun fromId(id: String): WallpaperMode = entries.firstOrNull { it.id == id } ?: KOI_POND
    }
}

enum class CompanionGender(val id: String) {
    FEMALE("female"),
    MALE("male");

    companion object {
        fun fromId(id: String): CompanionGender = entries.firstOrNull { it.id == id } ?: FEMALE
    }
}

enum class WeatherEffect(val id: String) {
    CLEAR_NIGHT("clear_night"),
    RAIN("rain"),
    STORM("storm"),
    MIST("mist"),
    DESERT_WIND("desert_wind"),
    SNOW("snow");

    companion object {
        fun fromId(id: String): WeatherEffect = entries.firstOrNull { it.id == id } ?: RAIN
    }
}

enum class RobotEmotion {
    CALM,
    HAPPY,
    CURIOUS,
    LISTENING,
    THINKING,
    PROTECTIVE,
    SLEEPY,
    CELEBRATORY
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class TimeoutOption(val seconds: Int) {
    INSTANT(0),
    SEC_15(15),
    SEC_30(30),
    MIN_1(60),
    MIN_5(300),
    MIN_15(900),
    NEVER_IN_CAR(-1);

    companion object {
        fun fromSeconds(sec: Int): TimeoutOption = entries.firstOrNull { it.seconds == sec } ?: SEC_30
    }
}

enum class WidgetType(val id: String) {
    ANALOG_WATCH("analog_watch"),
    DIGITAL_CLOCK("digital_clock"),
    WORLD_CLOCK("world_clock"),
    WEATHER_PILL("weather_pill"),
    BATTERY_RING("battery_ring"),
    AUTO_STATUS("auto_status"),
    DATE_HIJRI("date_hijri"),
    FOCUS_QUOTE("focus_quote");

    companion object {
        fun fromId(id: String): WidgetType = entries.firstOrNull { it.id == id } ?: DIGITAL_CLOCK
    }
}

enum class NavTab {
    VAULT,
    STYLES,
    ZONES,
    SETTINGS
}

data class WorldCity(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val zoneId: String
)

val AvailableWorldCities = listOf(
    WorldCity("local", "Local Time", "التوقيت المحلي", ""),
    WorldCity("riyadh", "Riyadh", "الرياض", "Asia/Riyadh"),
    WorldCity("dubai", "Dubai", "دبي", "Asia/Dubai"),
    WorldCity("cairo", "Cairo", "القاهرة", "Africa/Cairo"),
    WorldCity("london", "London", "لندن", "Europe/London"),
    WorldCity("tokyo", "Tokyo", "طوكيو", "Asia/Tokyo"),
    WorldCity("new_york", "New York", "نيويورك", "America/New_York"),
    WorldCity("paris", "Paris", "باريس", "Europe/Paris")
)

data class UserSettings(
    val darkTheme: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val activeWallpaper: WallpaperMode = WallpaperMode.KOI_POND,
    val companionGender: CompanionGender = CompanionGender.FEMALE,
    val weatherEffect: WeatherEffect = WeatherEffect.RAIN,
    val timeoutOption: TimeoutOption = TimeoutOption.SEC_30,
    val autoUnlockEnabled: Boolean = true,
    val biometricEnabled: Boolean = true,
    val wallpaperDim: Float = 0.25f,
    val oledShiftEnabled: Boolean = true,
    val batterySaverAuto: Boolean = true,
    val showWidgetsOnLiveWall: Boolean = true,
    val koiCount: Int = 8,
    val grassDensity: Int = 96,
    val voiceTtsEnabled: Boolean = true,
    val forceLandscapeWatch: Boolean = false,
    val autoLockOnDisconnect: Boolean = true,
    val patternHash: String = ""
)

data class AssistantMessage(
    val id: Long = System.currentTimeMillis(),
    val userQuery: String,
    val reply: String,
    val emotion: RobotEmotion
)

data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val realCarModeConnected: Boolean = false,
    val bluetoothCarName: String? = null,
    val simulatedAutoConnected: Boolean = false,
    val simulatedVehicleName: String = "Android Auto",
    val deviceGravityDegrees: Float = 0f,
    val isGravityLandscape: Boolean = false
) {
    val isAutoConnected: Boolean
        get() = realCarModeConnected || bluetoothCarName != null || simulatedAutoConnected
}
