package com.example.util

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.CompanionGender
import com.example.data.model.RobotEmotion
import com.example.data.model.TimeoutOption
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.data.model.WidgetType

data class SukoonStrings(
    val isRtl: Boolean,
    val appName: String,
    val tagline: String,
    // Bottom Navigation
    val navVault: String,
    val navStyles: String,
    val navZones: String,
    val navSettings: String,
    // Vault / Dashboard
    val statusProtected: String,
    val statusHandsFree: String,
    val androidAutoLinked: String,
    val androidAutoStandby: String,
    val launchLockScreen: String,
    val testAutoLink: String,
    val disconnectAutoLink: String,
    val testBadge: String,
    val activeAtmosphere: String,
    val timeoutLabel: String,
    val quickControls: String,
    val biometricReady: String,
    val recentActivity: String,
    val emptyActivity: String,
    val clearLog: String,
    val batteryStatus: String,
    val charging: String,
    val autoUnlockCardDesc: String,
    val offlinePrivacyBadge: String,
    // Wallpapers
    val atmospheresTitle: String,
    val atmospheresSubtitle: String,
    val activeBadge: String,
    val applyStyle: String,
    val previewLive: String,
    val koiCountLabel: String,
    val grassDensityLabel: String,
    val weatherEffectLabel: String,
    val showWidgetsOverlay: String,
    val dimScrimLabel: String,
    val wallpaperName: (WallpaperMode) -> String,
    val wallpaperDesc: (WallpaperMode) -> String,
    val weatherName: (WeatherEffect) -> String,
    // AI Assistant
    val aiName: String,
    val aiOfflineNote: String,
    val tapToSpeak: String,
    val listeningNow: String,
    val quickPromptsTitle: String,
    val emotionLabel: (RobotEmotion) -> String,
    val promptTime: String,
    val promptWeather: String,
    val promptCar: String,
    val promptBattery: String,
    val promptWisdom: String,
    val promptRain: String,
    val promptSnow: String,
    val promptDesert: String,
    val promptUnlock: String,
    val micPermissionNeeded: String,
    // Zones
    val zonesTitle: String,
    val zonesSubtitle: String,
    val addZone: String,
    val emptyZonesTitle: String,
    val emptyZonesBody: String,
    val zoneNameLabel: String,
    val vehicleIdLabel: String,
    val connectionTypeLabel: String,
    val captureGps: String,
    val gpsCaptured: String,
    val locationDenied: String,
    val radiusLabel: String,
    val saveZone: String,
    val cancel: String,
    val delete: String,
    val typeAndroidAuto: String,
    val typeBluetooth: String,
    val typeGeofence: String,
    // Settings
    val settingsTitle: String,
    val settingsSubtitle: String,
    val sectionSecurity: String,
    val sectionAppearance: String,
    val sectionHorology: String,
    val sectionBattery: String,
    val darkModeLabel: String,
    val languageLabel: String,
    val autoUnlockToggle: String,
    val autoLockDisconnect: String,
    val biometricToggle: String,
    val updatePattern: String,
    val oledShiftLabel: String,
    val batterySaverLabel: String,
    val voiceTtsLabel: String,
    val forceLandscapeLabel: String,
    val timeoutTitle: String,
    val timeoutText: (TimeoutOption) -> String,
    val defaultPatternHint: String,
    // Lock Screen & Auth
    val unlockWithAuto: String,
    val useBiometric: String,
    val usePattern: String,
    val drawPatternPrompt: String,
    val drawNewPatternPrompt: String,
    val confirmPatternPrompt: String,
    val patternSaved: String,
    val patternMismatch: String,
    val patternWrong: String,
    val patternTooShort: String,
    val biometricFailed: String,
    val biometricUnavailable: String,
    val backToStudio: String,
    val editWidgets: String,
    val doneEditing: String,
    val addWidget: String,
    val resetLayout: String,
    val rotateLandscape: String,
    val exitLandscape: String,
    val touchHintKoi: String,
    val touchHintGrass: String,
    val touchHintAurora: String,
    val touchHintGesture: String,
    val gestureStageLabel: (Float) -> String,
    val companionFemaleName: String,
    val companionMaleName: String,
    val companionStyleLabel: String,
    val companionSpeakingNow: String,
    val companionGenderLabel: (CompanionGender) -> String,
    val dragResizeHint: String,
    val chooseTimezone: String,
    val widgetName: (WidgetType) -> String,
    val unlockedToast: String,
    val focusQuoteText: String
)

private val EnglishStrings = SukoonStrings(
    isRtl = false,
    appName = "Sukoon",
    tagline = "Serene Automotive Screen Lock",
    navVault = "Vault",
    navStyles = "Atmospheres",
    navZones = "Auto Zones",
    navSettings = "Settings",
    statusProtected = "Protected",
    statusHandsFree = "Hands-Free Ready",
    androidAutoLinked = "Android Auto Linked",
    androidAutoStandby = "Standby — Ready to Link",
    launchLockScreen = "Open Live Lock Screen",
    testAutoLink = "Simulate Auto Connect",
    disconnectAutoLink = "Disconnect Auto Test",
    testBadge = "TEST MODE",
    activeAtmosphere = "Active Atmosphere",
    timeoutLabel = "Auto-Lock Timeout",
    quickControls = "Instant Security",
    biometricReady = "Biometric & Pattern Armed",
    recentActivity = "Security Activity Log",
    emptyActivity = "No unlock events recorded yet. Open the Live Lock Screen to test hands-free, biometric, or pattern unlock.",
    clearLog = "Clear",
    batteryStatus = "Battery",
    charging = "Charging",
    autoUnlockCardDesc = "Hands-free unlock triggers automatically when connected to a trusted Android Auto vehicle.",
    offlinePrivacyBadge = "100% Offline • Zero Cloud",
    atmospheresTitle = "Living Atmospheres",
    atmospheresSubtitle = "Dark-first interactive wallpapers reacting to every touch, gravity tilt, and unlock ripple.",
    activeBadge = "ACTIVE",
    applyStyle = "Activate",
    previewLive = "Experience Live",
    koiCountLabel = "Koi Swarm Size",
    grassDensityLabel = "Grass Blade Density",
    weatherEffectLabel = "Atmospheric Weather",
    showWidgetsOverlay = "Floating Widgets on Live Wall",
    dimScrimLabel = "Nocturnal Dim Scrim",
    wallpaperName = { mode ->
        when (mode) {
            WallpaperMode.KOI_POND -> "Obsidian Koi Pond"
            WallpaperMode.GRASS_FIELD -> "Moonlit Grass Field"
            WallpaperMode.GESTURE_COMPANION -> "Gesture Companion"
            WallpaperMode.AI_COMPANION -> "Noor Offline AI"
            WallpaperMode.WALL_WATCH -> "Horology Wall Watch"
            WallpaperMode.AURORA_FLUX -> "Noir Aurora Flux"
        }
    },
    wallpaperDesc = { mode ->
        when (mode) {
            WallpaperMode.KOI_POND -> "Articulated koi swarm gliding in midnight water with touch-steered ripples."
            WallpaperMode.GRASS_FIELD -> "Wind-swept nocturnal meadow that parts beneath your fingers with drifting fireflies."
            WallpaperMode.GESTURE_COMPANION -> "Gesture-scrubbed anime-style companion that notices your touch, raises her hands, blushes & unlocks."
            WallpaperMode.AI_COMPANION -> "Expressive offline voice robot with live weather effects and emotional eyes."
            WallpaperMode.WALL_WATCH -> "Smart Launcher-style draggable, resizable widgets with gravity landscape rotation."
            WallpaperMode.AURORA_FLUX -> "Fluid kinetic dark silk ribbons emitting golden shockwaves on touch and unlock."
        }
    },
    weatherName = { effect ->
        when (effect) {
            WeatherEffect.CLEAR_NIGHT -> "Clear Night"
            WeatherEffect.RAIN -> "Midnight Rain"
            WeatherEffect.STORM -> "Thunderstorm"
            WeatherEffect.MIST -> "Velvet Mist"
            WeatherEffect.DESERT_WIND -> "Golden Dust"
            WeatherEffect.SNOW -> "Quiet Snow"
        }
    },
    aiName = "Noor",
    aiOfflineNote = "Offline Voice Engine • Private & Low Battery",
    tapToSpeak = "Tap mic to speak",
    listeningNow = "Listening offline...",
    quickPromptsTitle = "Voice Commands",
    emotionLabel = { e ->
        when (e) {
            RobotEmotion.CALM -> "Calm"
            RobotEmotion.HAPPY -> "Happy"
            RobotEmotion.CURIOUS -> "Curious"
            RobotEmotion.LISTENING -> "Listening"
            RobotEmotion.THINKING -> "Thinking"
            RobotEmotion.PROTECTIVE -> "Alert"
            RobotEmotion.SLEEPY -> "Restful"
            RobotEmotion.CELEBRATORY -> "Delighted"
        }
    },
    promptTime = "What time is it?",
    promptWeather = "Weather report",
    promptCar = "Car link status",
    promptBattery = "Battery level",
    promptWisdom = "Share wisdom",
    promptRain = "Rain mode",
    promptSnow = "Snow mode",
    promptDesert = "Desert breeze",
    promptUnlock = "Unlock now",
    micPermissionNeeded = "Microphone permission is needed for live voice recognition. Use quick command chips anytime.",
    zonesTitle = "Trusted Vehicle Zones",
    zonesSubtitle = "Save cars, Bluetooth head units, or parking geofences for seamless Android Auto unlock.",
    addZone = "Add Vehicle Zone",
    emptyZonesTitle = "No Trusted Vehicles Yet",
    emptyZonesBody = "Add your car's Android Auto signature, Bluetooth device, or GPS parking zone for hands-free unlocking.",
    zoneNameLabel = "Zone or Vehicle Name",
    vehicleIdLabel = "Head Unit / Bluetooth ID",
    connectionTypeLabel = "Link Method",
    captureGps = "Capture Current GPS",
    gpsCaptured = "Coordinates saved",
    locationDenied = "Location permission needed to capture GPS coordinates.",
    radiusLabel = "Geofence Radius",
    saveZone = "Save Zone",
    cancel = "Cancel",
    delete = "Remove",
    typeAndroidAuto = "Android Auto",
    typeBluetooth = "Bluetooth Audio",
    typeGeofence = "GPS Zone",
    settingsTitle = "Preferences",
    settingsSubtitle = "Fine-tune security fallbacks, Arabic RTL, Amiri typography, and OLED protection.",
    sectionSecurity = "Security & Fallbacks",
    sectionAppearance = "Theme & Language",
    sectionHorology = "Wall Watch & Audio",
    sectionBattery = "OLED & Efficiency",
    darkModeLabel = "Obsidian Dark Mode",
    languageLabel = "Interface Language",
    autoUnlockToggle = "Auto-Unlock on Android Auto",
    autoLockDisconnect = "Relock on Car Disconnect",
    biometricToggle = "Biometric Fallback",
    updatePattern = "Change Fallback Pattern",
    oledShiftLabel = "OLED Burn-in Micro Shift",
    batterySaverLabel = "Low-Battery Calm FPS (<20%)",
    voiceTtsLabel = "Offline Voice Replies (TTS)",
    forceLandscapeLabel = "Lock Wall Watch to Landscape",
    timeoutTitle = "Screen Lock Timeout",
    timeoutText = { option ->
        when (option) {
            TimeoutOption.INSTANT -> "Instant"
            TimeoutOption.SEC_15 -> "15 sec"
            TimeoutOption.SEC_30 -> "30 sec"
            TimeoutOption.MIN_1 -> "1 min"
            TimeoutOption.MIN_5 -> "5 min"
            TimeoutOption.MIN_15 -> "15 min"
            TimeoutOption.NEVER_IN_CAR -> "Stay unlocked in car"
        }
    },
    defaultPatternHint = "Default fallback pattern: L-shape (top-left → top-right → bottom-right).",
    unlockWithAuto = "Tap to Unlock via Android Auto",
    useBiometric = "Biometric",
    usePattern = "Pattern",
    drawPatternPrompt = "Draw your fallback pattern",
    drawNewPatternPrompt = "Draw a new pattern (min 4 dots)",
    confirmPatternPrompt = "Draw again to confirm",
    patternSaved = "Fallback pattern updated securely",
    patternMismatch = "Patterns did not match. Try again.",
    patternWrong = "Incorrect pattern",
    patternTooShort = "Connect at least 4 nodes",
    biometricFailed = "Biometric not recognized. Use pattern fallback.",
    biometricUnavailable = "No biometrics enrolled on this device. Switching to pattern.",
    backToStudio = "Exit Lock View",
    editWidgets = "Edit Widgets",
    doneEditing = "Done",
    addWidget = "Add Widget",
    resetLayout = "Reset Layout",
    rotateLandscape = "Landscape",
    exitLandscape = "Portrait",
    touchHintKoi = "Touch water to guide koi & send ripples",
    touchHintGrass = "Swipe across grass to bend the meadow",
    touchHintAurora = "Trace light ribbons across the dark glass",
    touchHintGesture = "Swipe slowly to interact • Hold to freeze • Release to rebound",
    gestureStageLabel = { p ->
        when {
            p < 0.14f -> "Calm • Resting"
            p < 0.40f -> "Noticed your touch"
            p < 0.65f -> "Raising hands"
            p < 0.90f -> "Embarrassed"
            else -> "Unlocking..."
        }
    },
    companionFemaleName = "Layla",
    companionMaleName = "Zayd",
    companionStyleLabel = "Companion Character",
    companionSpeakingNow = "Speaking...",
    companionGenderLabel = { g -> if (g == CompanionGender.MALE) "Male • Zayd" else "Female • Layla" },
    dragResizeHint = "Drag widgets to move • Drag corner dot to resize",
    chooseTimezone = "Timezone",
    widgetName = { type ->
        when (type) {
            WidgetType.ANALOG_WATCH -> "Analog Chrono"
            WidgetType.DIGITAL_CLOCK -> "Amiri Digital"
            WidgetType.WORLD_CLOCK -> "World Zone"
            WidgetType.WEATHER_PILL -> "Weather Live"
            WidgetType.BATTERY_RING -> "Power Arc"
            WidgetType.AUTO_STATUS -> "Auto Link"
            WidgetType.DATE_HIJRI -> "Calendar Date"
            WidgetType.FOCUS_QUOTE -> "Reflection"
        }
    },
    unlockedToast = "Unlocked seamlessly",
    focusQuoteText = "Stillness is the sharpest form of clarity."
)

private val ArabicStrings = SukoonStrings(
    isRtl = true,
    appName = "سكون",
    tagline = "قفل شاشة هادئ وذكي للسيارة",
    navVault = "الخزينة",
    navStyles = "الأجواء",
    navZones = "المركبات",
    navSettings = "الإعدادات",
    statusProtected = "محمي",
    statusHandsFree = "جاهز للفتح التلقائي",
    androidAutoLinked = "متصل بأندرويد أوتو",
    androidAutoStandby = "في الانتظار — جاهز للربط",
    launchLockScreen = "فتح شاشة القفل الحية",
    testAutoLink = "محاكاة اتصال السيارة",
    disconnectAutoLink = "فصل اتصال المحاكاة",
    testBadge = "وضع اختبار",
    activeAtmosphere = "الجو النشط",
    timeoutLabel = "مهلة القفل التلقائي",
    quickControls = "الأمان الفوري",
    biometricReady = "البصمة والنمط مفعّلان",
    recentActivity = "سجل الأمان",
    emptyActivity = "لا توجد عمليات فتح مسجلة بعد. افتح شاشة القفل الحية لتجربة الفتح التلقائي أو البصمة أو النمط.",
    clearLog = "مسح",
    batteryStatus = "البطارية",
    charging = "يشحن",
    autoUnlockCardDesc = "يُفتح القفل تلقائياً دون لمس عند الاتصال بمركبة أندرويد أوتو موثوقة.",
    offlinePrivacyBadge = "يعمل دون إنترنت • خصوصية تامة",
    atmospheresTitle = "الأجواء التفاعلية",
    atmospheresSubtitle = "خلفيات داكنة تفاعلية تستجيب للمس وميلان الجهاز وموجات الفتح.",
    activeBadge = "نشط",
    applyStyle = "تفعيل",
    previewLive = "معاينة حية",
    koiCountLabel = "عدد أسماك الكوي",
    grassDensityLabel = "كثافة العشب",
    weatherEffectLabel = "تأثيرات الطقس",
    showWidgetsOverlay = "عرض الإضافات فوق الخلفية",
    dimScrimLabel = "درجة التعتيم الليلي",
    wallpaperName = { mode ->
        when (mode) {
            WallpaperMode.KOI_POND -> "بركة أسماك الكوي"
            WallpaperMode.GRASS_FIELD -> "حقل العشب الليلي"
            WallpaperMode.GESTURE_COMPANION -> "الرفيقة التفاعلية"
            WallpaperMode.AI_COMPANION -> "نور — المساعد المحلي"
            WallpaperMode.WALL_WATCH -> "ساعة الحائط والإضافات"
            WallpaperMode.AURORA_FLUX -> "شفق الليل الحركي"
        }
    },
    wallpaperDesc = { mode ->
        when (mode) {
            WallpaperMode.KOI_POND -> "سرب من أسماك الكوي يسبح في ماء داكن مع تموجات ماء تتحرك باتجاه لمستك."
            WallpaperMode.GRASS_FIELD -> "مرج ليلي تتمايل فيه الأعشاب مع الريح وتنحني تحت أصابعك بين اليراعات."
            WallpaperMode.GESTURE_COMPANION -> "شخصية تفاعلية تستجيب لحركة إصبعك بالضبط: تلاحظك، ترفع يديها، تخجل، وتفتح القفل."
            WallpaperMode.AI_COMPANION -> "روبوت مساعد يعمل دون إنترنت بأوامر صوتية وتعابير عاطفية وتأثيرات طقس حية."
            WallpaperMode.WALL_WATCH -> "إضافات قابلة للسحب وتغيير الحجم بحرية مع دعم الوضع الأفقي والدوران بالجاذبية."
            WallpaperMode.AURORA_FLUX -> "موجات حريرية داكنة تنبض بالذهب والفيروز عند اللمس وعند فتح القفل."
        }
    },
    weatherName = { effect ->
        when (effect) {
            WeatherEffect.CLEAR_NIGHT -> "ليلة صافية"
            WeatherEffect.RAIN -> "مطر ليلي"
            WeatherEffect.STORM -> "عاصفة رعدية"
            WeatherEffect.MIST -> "ضباب هادئ"
            WeatherEffect.DESERT_WIND -> "نسيم صحراوي"
            WeatherEffect.SNOW -> "ثلوج ساكنة"
        }
    },
    aiName = "نور",
    aiOfflineNote = "محرك صوتي محلي • خصوصية وتوفير للطاقة",
    tapToSpeak = "اضغط للتحدث",
    listeningNow = "أستمع إليك الآن...",
    quickPromptsTitle = "أوامر صوتية سريعة",
    emotionLabel = { e ->
        when (e) {
            RobotEmotion.CALM -> "هادئ"
            RobotEmotion.HAPPY -> "سعيد"
            RobotEmotion.CURIOUS -> "متشوق"
            RobotEmotion.LISTENING -> "مستمع"
            RobotEmotion.THINKING -> "يفكر"
            RobotEmotion.PROTECTIVE -> "متأهب"
            RobotEmotion.SLEEPY -> "مسترخٍ"
            RobotEmotion.CELEBRATORY -> "مبتهج"
        }
    },
    promptTime = "كم الساعة؟",
    promptWeather = "حالة الطقس",
    promptCar = "حالة السيارة",
    promptBattery = "نسبة البطارية",
    promptWisdom = "أعطني حكمة",
    promptRain = "وضع المطر",
    promptSnow = "وضع الثلج",
    promptDesert = "نسيم الصحراء",
    promptUnlock = "افتح القفل",
    micPermissionNeeded = "يلزم إذن الميكروفون للتحدث مباشرة، ويمكنك استخدام الأوامر السريعة في أي وقت.",
    zonesTitle = "مناطق المركبات الموثوقة",
    zonesSubtitle = "احفظ سياراتك أو أجهزة البلوتوث أو مواقع الركن للفتح التلقائي السلس.",
    addZone = "إضافة مركبة",
    emptyZonesTitle = "لا توجد مركبات موثوقة بعد",
    emptyZonesBody = "أضف جهاز أندرويد أوتو أو البلوتوث أو نطاق GPS لسيارتك للفتح التلقائي دون لمس.",
    zoneNameLabel = "اسم المركبة أو المنطقة",
    vehicleIdLabel = "معرّف الشاشة / البلوتوث",
    connectionTypeLabel = "طريقة الاتصال",
    captureGps = "التقاط الموقع الحالي",
    gpsCaptured = "تم حفظ الإحداثيات",
    locationDenied = "يلزم إذن الموقع لالتقاط إحداثيات السيارة.",
    radiusLabel = "نطاق الأمان",
    saveZone = "حفظ المنطقة",
    cancel = "إلغاء",
    delete = "حذف",
    typeAndroidAuto = "أندرويد أوتو",
    typeBluetooth = "بلوتوث السيارة",
    typeGeofence = "نطاق GPS",
    settingsTitle = "التفضيلات",
    settingsSubtitle = "تخصيص الأمان واللغة العربية وخط أميري وحماية شاشات OLED.",
    sectionSecurity = "الأمان وخيارات البديل",
    sectionAppearance = "المظهر واللغة",
    sectionHorology = "ساعة الحائط والصوت",
    sectionBattery = "حماية الشاشة والطاقة",
    darkModeLabel = "الوضع الداكن الفاخر",
    languageLabel = "لغة التطبيق",
    autoUnlockToggle = "الفتح التلقائي عبر أندرويد أوتو",
    autoLockDisconnect = "إعادة القفل عند فصل السيارة",
    biometricToggle = "الفتح بالبصمة كخيار بديل",
    updatePattern = "تغيير نمط القفل البديل",
    oledShiftLabel = "إزاحة دقيقة لحماية شاشة OLED",
    batterySaverLabel = "تقليل الحركة تلقائياً عند انخفاض البطارية",
    voiceTtsLabel = "الردود الصوتية المحلية (TTS)",
    forceLandscapeLabel = "عرض ساعة الحائط بالوضع الأفقي",
    timeoutTitle = "مهلة قفل الشاشة",
    timeoutText = { option ->
        when (option) {
            TimeoutOption.INSTANT -> "فوري"
            TimeoutOption.SEC_15 -> "١٥ ثانية"
            TimeoutOption.SEC_30 -> "٣٠ ثانية"
            TimeoutOption.MIN_1 -> "دقيقة"
            TimeoutOption.MIN_5 -> "٥ دقائق"
            TimeoutOption.MIN_15 -> "١٥ دقيقة"
            TimeoutOption.NEVER_IN_CAR -> "مفتوح أثناء القيادة"
        }
    },
    defaultPatternHint = "النمط الافتراضي: حرف L (من الأعلى يسار إلى اليمين ثم للأسفل).",
    unlockWithAuto = "اضغط للفتح عبر أندرويد أوتو",
    useBiometric = "البصمة",
    usePattern = "النمط",
    drawPatternPrompt = "ارسم نمط القفل البديل",
    drawNewPatternPrompt = "ارسم نمطاً جديداً (٤ نقاط على الأقل)",
    confirmPatternPrompt = "أعد الرسم للتأكيد",
    patternSaved = "تم تحديث النمط بأمان",
    patternMismatch = "النمطان غير متطابقين، حاول مجدداً.",
    patternWrong = "نمط غير صحيح",
    patternTooShort = "صل بين ٤ نقاط على الأقل",
    biometricFailed = "تعذر التحقق بالبصمة. استخدم النمط البديل.",
    biometricUnavailable = "لا توجد بصمة مسجلة على الجهاز. تم التحويل للنمط.",
    backToStudio = "إنهاء المعاينة",
    editWidgets = "تعديل الإضافات",
    doneEditing = "تم",
    addWidget = "إضافة أداة",
    resetLayout = "إعادة الترتيب",
    rotateLandscape = "أفقي",
    exitLandscape = "عمودي",
    touchHintKoi = "المس الماء لجذب أسماك الكوي وإرسال التموجات",
    touchHintGrass = "مرّر إصبعك فوق العشب لتحريك المرج",
    touchHintAurora = "تتبّع موجات النور فوق الزجاج الداكن",
    touchHintGesture = "مرّر ببطء للتفاعل • ثبّت إصبعك للإيقاف • اتركها للعودة",
    gestureStageLabel = { p ->
        when {
            p < 0.14f -> "هادئة • في مكانها"
            p < 0.40f -> "لاحظت لمستك"
            p < 0.65f -> "ترفع يديها خجلاً"
            p < 0.90f -> "محرجة وخجولة"
            else -> "جارٍ فتح القفل..."
        }
    },
    companionFemaleName = "ليلى",
    companionMaleName = "زيد",
    companionStyleLabel = "شخصية الرفيق",
    companionSpeakingNow = "يتحدث الآن...",
    companionGenderLabel = { g -> if (g == CompanionGender.MALE) "شخصية شاب • زيد" else "شخصية فتاة • ليلى" },
    dragResizeHint = "اسحب الإضافة للتحريك • اسحب الزاوية لتغيير الحجم",
    chooseTimezone = "المنطقة الزمنية",
    widgetName = { type ->
        when (type) {
            WidgetType.ANALOG_WATCH -> "ساعة عقارب"
            WidgetType.DIGITAL_CLOCK -> "ساعة رقمية"
            WidgetType.WORLD_CLOCK -> "توقيت عالمي"
            WidgetType.WEATHER_PILL -> "الطقس الحي"
            WidgetType.BATTERY_RING -> "مؤشر الطاقة"
            WidgetType.AUTO_STATUS -> "رابط السيارة"
            WidgetType.DATE_HIJRI -> "التاريخ"
            WidgetType.FOCUS_QUOTE -> "إشراقة هادئة"
        }
    },
    unlockedToast = "تم الفتح بسلاسة",
    focusQuoteText = "السكون أعمق أشكال الوضوح."
)

fun stringsFor(language: AppLanguage): SukoonStrings =
    if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings

val LocalSukoonStrings = staticCompositionLocalOf { EnglishStrings }
