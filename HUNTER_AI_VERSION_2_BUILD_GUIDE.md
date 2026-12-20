# HUNTER AI — Version 2 implementation pack

## What is included in this update

- Android app version metadata changed to `versionCode 2` / `versionName 2.0`.
- `data/v2/HunterV2Models.kt`: setup, food, workout and five-stat progression models.
- `data/v2/HunterV2Engine.kt`: required-profile validation, offline workout templates and daily capped/duplicate-safe stat awards.
- `data/v2/TamilFoodCatalogV2.kt`: 30 Tamil Nadu food entries with Tamil/English names and estimated macros per stated serving.
- `HunterV2EngineTest.kt`: unit tests for setup validation, duplicate reward protection and Tamil food lookup.
- Existing Gradle/GitHub Actions build pipeline retained as the APK build route.

## Required profile before plan generation

Collect and validate age, height, weight, goal, experience, difficulty, available equipment, session duration, days/week, dietary preference, allergies, limitations/injuries and usual sleep hours. The engine currently validates the core required fields; allergies and limitations are captured for the planner/UI to use. Do not prefill example values as the user's real data. If the form is incomplete, show the missing fields and do not generate a plan.

## Five Hunter stats

- Strength: strength sessions and resistance exercises.
- Stamina: cardio minutes and aerobic sessions.
- Agility: footwork, balance and coordination work.
- Vitality: meal logging, protein-target check, sleep and recovery habits.
- Discipline: completed habits and consistent check-ins.

Points are game progression only, not measured strength, medical status or body composition. Points are capped per stat per day, and a workout ID is processed only once. Persist `HunterStatus.points` and `processedActivityIds` in Room/DataStore before exposing the award animation.

## Tamil Nadu food analyser: current scope and limitation

The included food catalog supports offline search by English or Tamil name and gives estimated nutrition for a named serving. The values are approximate; cooking oil, recipe, size and ingredients can change them. Always let the user correct food identity and portion before saving a meal.

**Image recognition is not implemented by this pack.** A catalogue lookup is not photo recognition. For actual offline photo classification, add a tested on-device TFLite model and its licensed model file under `app/src/main/assets/`, add preprocessing/inference code, and evaluate it on Tamil Nadu meal photos. Even then, image classification cannot reliably infer portion weight or exact recipe macros; ask the user to confirm both. Do not display a recognition result until a real model inference returns a confidence score.

## Workout visuals

Workout templates are text-based and offline. To add GIF/image demonstrations, package licensed, small WebP/MP4/GIF assets in `app/src/main/res/drawable-nodpi/` or `assets/`, map each exercise ID to an asset, and provide a text instruction and accessibility description. No demonstration media is falsely bundled in this update.

## Integration checklist for the app UI

1. Add a mandatory profile wizard and persist the completed `HunterSetup` locally.
2. Call `HunterV2Engine.validateSetup()` before enabling Generate.
3. Call `buildWorkout(setup, selectedFocus)` and show warm-up, exercises, sets/reps/rest and cooldown.
4. On workout completion, create a unique workout ID and pass the activity to `awardDaily()`; persist returned status and prevent duplicate submissions.
5. Add food search over `TamilFoodCatalogV2.search()`. Let user choose portion, scale macros proportionally, edit values, then save a meal log.
6. Add a daily status dashboard and missions; never award points merely for opening a screen.
7. Add Room entities/DAO migrations for setup, meal logs, activity logs, status totals and processed IDs. Keep all user data local by default.
8. Add UI/instrumentation tests on Android 10 (API 29) and a low-memory device profile.

## Build

Requirements: JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. From the project root:

```bash
chmod +x gradlew
./gradlew clean
./gradlew :app:testDebugUnitTest --no-daemon
./gradlew :app:assembleDebug --no-daemon --stacktrace
```

APK path: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions: push this project to GitHub, open **Actions**, select **Build HUNTER AI APK**, and run the workflow. Download the `HUNTER-AI-debug-APK` artifact only after the job passes. A debug APK is for testing, not Play Store release signing.

## Compatibility and security

- Minimum SDK remains 24 (Android 7+); Android 10/API 29 is supported by the declared minimum.
- Do not add API keys or credentials to source control.
- Keep Firebase optional; the V2 offline domain engine does not require Firebase.
- For production, pin/verify dependency versions and run the workflow's APK structure/signature checks.
