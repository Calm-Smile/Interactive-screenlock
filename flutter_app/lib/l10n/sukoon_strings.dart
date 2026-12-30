enum WallpaperMode { koiPond, grassField, gestureCompanion, aiCompanion, wallWatch, auroraFlux }

enum WeatherMode { clearNight, rain, storm, mist, desertWind, snow }

enum RobotEmotion { calm, happy, curious, listening, thinking, alert, celebratory }

class SukoonStrings {
  final bool isArabic;
  const SukoonStrings(this.isArabic);

  String get appName => isArabic ? 'سكون' : 'Sukoon';
  String get tagline => isArabic
      ? 'قفل شاشة هادئ وذكي للسيارة'
      : 'Serene Automotive Screen Lock';
  String get openLock => isArabic ? 'فتح شاشة القفل الحية' : 'Open Live Lock';
  String get autoLinked => isArabic ? 'متصل بأندرويد أوتو' : 'Android Auto Linked';
  String get autoStandby => isArabic ? 'في الانتظار' : 'Standby — Ready';
  String get unlockAuto => isArabic ? 'فتح عبر السيارة' : 'Unlock via Auto';
  String get simAuto => isArabic ? 'محاكاة اتصال السيارة' : 'Simulate Auto';
  String get darkMode => isArabic ? 'الوضع الداكن' : 'Dark Mode';
  String get arabicToggle => isArabic ? 'English' : 'العربية';
  String get biometric => isArabic ? 'البصمة' : 'Biometric';
  String get pattern => isArabic ? 'النمط' : 'Pattern';
  String get editWidgets => isArabic ? 'تعديل الإضافات' : 'Edit Widgets';
  String get landscape => isArabic ? 'أفقي' : 'Landscape';

  String wallpaperName(WallpaperMode mode) {
    switch (mode) {
      case WallpaperMode.koiPond:
        return isArabic ? 'بركة الكوي' : 'Koi Pond';
      case WallpaperMode.grassField:
        return isArabic ? 'حقل العشب' : 'Grass Field';
      case WallpaperMode.gestureCompanion:
        return isArabic ? 'الرفيقة التفاعلية' : 'Gesture Companion';
      case WallpaperMode.aiCompanion:
        return isArabic ? 'نور الذكي' : 'Noor AI';
      case WallpaperMode.wallWatch:
        return isArabic ? 'ساعة الحائط' : 'Wall Watch';
      case WallpaperMode.auroraFlux:
        return isArabic ? 'شفق الليل' : 'Aurora Flux';
    }
  }
}
