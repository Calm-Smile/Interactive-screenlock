# Sukoon — Flutter Companion App

This directory contains the cross-platform Flutter companion version of **Sukoon** featuring:
- **Obsidian Dark Luxury** theme with **Amiri** typography (`google_fonts`).
- Full **English & Arabic (RTL)** toggle.
- Interactive **Koi Pond** live canvas with expanding touch ripples.
- Interactive **Moonlit Grass Field** canvas with touch bending.
- **Noor Offline AI** animated robot orb with offline `flutter_tts` voice feedback.
- **Wall Watch** landscape toggle and `local_auth` biometric unlock.

## Building APKs via GitHub Actions

Two GitHub Actions workflows are pre-configured at the repository root:

1. **Native Android APK (`.github/workflows/build-android-apk.yml`)**
   - Runs automatically on push to `main`/`master` or manually via **Actions → Build Android APK → Run workflow**.
   - Supports both `debug` and `release` APK builds (add `ANDROID_KEYSTORE_BASE64`, `ANDROID_STORE_PASSWORD`, and `ANDROID_KEY_PASSWORD` secrets for signed release APKs).

2. **Flutter APK (`.github/workflows/build-flutter-apk.yml`)**
   - Runs automatically when `flutter_app/**` changes or manually via **Actions → Build Flutter APK → Run workflow**.
   - Automatically generates `flutter_app/android/` platform runner files if missing, runs `flutter pub get`, and uploads the built APK artifact.

## Local Flutter Run

```bash
cd flutter_app
flutter create --platforms=android --org com.aistudio.sukoonlock .
flutter pub get
flutter run
```
