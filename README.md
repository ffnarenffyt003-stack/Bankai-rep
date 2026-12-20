# HUNTER AI — Android fitness assistant

Kotlin + Jetpack Compose native Android app. Version metadata: **2.0 (versionCode 2)**.

## Version 2 source additions

- Offline profile validation, workout templates and progression engine: `app/src/main/java/com/example/data/v2/`
- Tamil Nadu food catalog (Tamil + English names and estimated nutrition): `TamilFoodCatalogV2.kt`
- Five RPG-style stats: Strength, Stamina, Agility, Vitality and Discipline.
- Unit tests: `app/src/test/java/com/example/data/v2/`

See [HUNTER_AI_VERSION_2_BUILD_GUIDE.md](HUNTER_AI_VERSION_2_BUILD_GUIDE.md) for setup fields, integration steps, food-data limitations and build instructions.

## Build

Requires JDK 17, Android SDK Platform 36 and Build Tools 36.0.0.

```bash
chmod +x gradlew
./gradlew clean
./gradlew :app:testDebugUnitTest --no-daemon
./gradlew :app:assembleDebug --no-daemon --stacktrace
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Food image recognition and bundled exercise GIFs are not included in this update; the guide documents the work needed rather than claiming those features exist.
